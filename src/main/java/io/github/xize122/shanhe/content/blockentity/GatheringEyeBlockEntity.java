package io.github.xize122.shanhe.content.blockentity;

import io.github.xize122.shanhe.content.block.GatheringEyeBlock;
import io.github.xize122.shanhe.content.worlddata.EarthQiSavedData;
import io.github.xize122.shanhe.platform.registry.ShanheBlockEntities;
import io.github.xize122.shanhe.platform.registry.ShanheItems;
import io.github.xize122.shanhe.rules.formation.FormationNetworkRule;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public final class GatheringEyeBlockEntity extends BlockEntity {
    private boolean hasRune = false;
    private boolean active = false;
    private int statusCode = FormationNetworkRule.STATUS_OFF;
    @Nullable
    private BlockPos firstFlagPos;
    @Nullable
    private UUID expectedFirstFlagUid;
    private int chainThroughput = 0;
    private int hopCount = 0;
    @Nullable
    private BlockPos farEndPos;

    public GatheringEyeBlockEntity(BlockPos pos, BlockState state) {
        super(ShanheBlockEntities.GATHERING_EYE.get(), pos, state);
    }

    public boolean hasRune() { return hasRune; }
    public boolean active() { return active; }
    public int statusCode() { return statusCode; }
    public int chainThroughput() { return chainThroughput; }
    public int hopCount() { return hopCount; }
    @Nullable public BlockPos farEndPos() { return farEndPos; }
    public boolean isStableRelay() {
        return active && hasRune && statusCode == FormationNetworkRule.STATUS_STABLE && chainThroughput > 0 && farEndPos != null;
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (level instanceof ServerLevel sl) {
            EarthQiSavedData.get(sl).registerGatheringEye(worldPosition);
        }
    }

    @Override
    public void setRemoved() {
        if (level instanceof ServerLevel sl) {
            EarthQiSavedData.get(sl).unregisterGatheringEye(worldPosition);
        }
        super.setRemoved();
    }

    public void dropContentsOnBreak() {
        if (level != null && !level.isClientSide && hasRune) {
            Containers.dropItemStack(level, worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5,
                    new ItemStack(ShanheItems.BASIC_FORMATION_RUNE.get(), 1));
            hasRune = false;
        }
    }

    public void bindFirstFlag(BlockPos flagPos, UUID flagUid) {
        this.firstFlagPos = flagPos.immutable();
        this.expectedFirstFlagUid = flagUid;
        setChanged();
    }

    public void interact(ServerPlayer player, ItemStack held) {
        if (!hasRune && held.is(ShanheItems.BASIC_FORMATION_RUNE.get())) {
            hasRune = true;
            active = true;
            if (!player.getAbilities().instabuild) {
                held.shrink(1);
            }
            evaluateNetwork();
            setChanged();
            player.displayClientMessage(Component.translatable("message.shanhe.gathering_eye.rune_installed"), true);
            return;
        }
        if (!hasRune) {
            player.displayClientMessage(Component.translatable("message.shanhe.gathering_eye.need_rune"), true);
            return;
        }
        active = !active;
        evaluateNetwork();
        setChanged();
        player.displayClientMessage(Component.translatable("message.shanhe.gathering_eye.status", statusCode), true);
    }

    public void evaluateNetwork() {
        if (!(level instanceof ServerLevel sl)) return;
        chainThroughput = 0;
        hopCount = 0;
        farEndPos = null;
        if (!active || !hasRune) {
            setStatus(FormationNetworkRule.STATUS_OFF);
            return;
        }
        if (firstFlagPos == null || expectedFirstFlagUid == null) {
            setStatus(FormationNetworkRule.STATUS_READY);
            return;
        }
        if (!sl.shouldTickBlocksAt(firstFlagPos)) {
            setStatus(FormationNetworkRule.STATUS_SLEEPING);
            return;
        }
        if (!(sl.getBlockEntity(firstFlagPos) instanceof SmallFlagBlockEntity firstFlag)
                || !expectedFirstFlagUid.equals(firstFlag.instanceUid())
                || Math.sqrt(worldPosition.distSqr(firstFlagPos)) > firstFlag.tier().maxDistance() + 1e-6) {
            setStatus(FormationNetworkRule.STATUS_LINK_BROKEN);
            return;
        }

        List<FormationNetworkRule.FlagTier> tiers = new ArrayList<>();
        Set<BlockPos> visited = new HashSet<>();
        SmallFlagBlockEntity current = firstFlag;
        tiers.add(current.tier());
        visited.add(current.getBlockPos());
        int hops = 1;
        BlockPos endPos = current.getBlockPos();

        while (current.linkedTargetPos() != null && current.expectedTargetUid() != null && hops < 8) {
            BlockPos nextPos = current.linkedTargetPos();
            if (visited.contains(nextPos)) {
                break;
            }
            boolean ticking = sl.shouldTickBlocksAt(nextPos);
            SmallFlagBlockEntity nextFlag = ticking && sl.getBlockEntity(nextPos) instanceof SmallFlagBlockEntity nf ? nf : null;
            int hopThroughput = nextFlag == null
                    ? current.tier().netThroughput()
                    : Math.min(current.tier().netThroughput(), nextFlag.tier().netThroughput());
            FormationNetworkRule.LinkEvaluation eval = FormationNetworkRule.evaluateSingleHop(
                    current.toNode(),
                    nextFlag == null ? null : nextFlag.toNode(),
                    Math.sqrt(current.getBlockPos().distSqr(nextPos)),
                    ticking,
                    hopThroughput
            );
            current.updateStatus(eval.statusCode());
            if (eval.statusCode() != FormationNetworkRule.STATUS_STABLE || nextFlag == null) {
                setStatus(eval.statusCode());
                return;
            }
            visited.add(nextPos);
            tiers.add(nextFlag.tier());
            endPos = nextPos;
            current = nextFlag;
            hops++;
        }

        firstFlag.updateStatus(FormationNetworkRule.STATUS_STABLE);
        FormationNetworkRule.ChainBottleneck bottleneck = FormationNetworkRule.evaluateChainThroughput(tiers);
        this.chainThroughput = bottleneck.minThroughput();
        this.hopCount = hops;
        this.farEndPos = endPos;
        setStatus(FormationNetworkRule.STATUS_STABLE);
    }

    private void setStatus(int code) {
        if (this.statusCode != code) {
            this.statusCode = code;
            if (level != null && !level.isClientSide) {
                BlockState state = getBlockState();
                if (state.getBlock() instanceof GatheringEyeBlock) {
                    boolean activeState = code == FormationNetworkRule.STATUS_STABLE || code == FormationNetworkRule.STATUS_READY;
                    if (state.getValue(GatheringEyeBlock.ACTIVE) != activeState) {
                        level.setBlock(worldPosition, state.setValue(GatheringEyeBlock.ACTIVE, activeState), 3);
                    } else {
                        level.updateNeighbourForOutputSignal(worldPosition, state.getBlock());
                    }
                }
            }
            setChanged();
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putBoolean("has_rune", hasRune);
        tag.putBoolean("active", active);
        tag.putInt("status_code", statusCode);
        if (firstFlagPos != null) tag.putLong("first_flag_pos", firstFlagPos.asLong());
        if (expectedFirstFlagUid != null) tag.putUUID("first_flag_uid", expectedFirstFlagUid);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        hasRune = tag.getBoolean("has_rune");
        active = tag.getBoolean("active");
        statusCode = tag.getInt("status_code");
        firstFlagPos = tag.contains("first_flag_pos") ? BlockPos.of(tag.getLong("first_flag_pos")) : null;
        expectedFirstFlagUid = tag.hasUUID("first_flag_uid") ? tag.getUUID("first_flag_uid") : null;
    }
}
