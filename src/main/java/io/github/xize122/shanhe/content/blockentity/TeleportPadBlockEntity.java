package io.github.xize122.shanhe.content.blockentity;

import io.github.xize122.shanhe.content.block.TeleportPadBlock;
import io.github.xize122.shanhe.content.capability.CultivationProvider;
import io.github.xize122.shanhe.platform.network.ShanheNetwork;
import io.github.xize122.shanhe.platform.network.SyncCultivationPacket;
import io.github.xize122.shanhe.platform.registry.ShanheBlockEntities;
import io.github.xize122.shanhe.rules.profession.FacilityAccessRule;
import io.github.xize122.shanhe.rules.profession.TeleportPadRule;
import io.github.xize122.shanhe.rules.qi.GoldenCoreBreakthroughRule;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.LinkedHashSet;
import java.util.Set;

public final class TeleportPadBlockEntity extends BlockEntity {
    private boolean hasTarget = false;
    private BlockPos targetPos = BlockPos.ZERO;
    private FacilityAccessRule access = new FacilityAccessRule();

    public TeleportPadBlockEntity(BlockPos pos, BlockState state) {
        super(ShanheBlockEntities.TELEPORT_PAD.get(), pos, state);
    }

    public FacilityAccessRule access() { return access; }

    @Override
    public void onLoad() {
        super.onLoad();
        syncVisualState();
    }

    public void syncVisualState() {
        if (level == null || level.isClientSide) return;
        BlockState state = getBlockState();
        if (state.hasProperty(TeleportPadBlock.LINKED) && state.getValue(TeleportPadBlock.LINKED) != hasTarget) {
            level.setBlock(worldPosition, state.setValue(TeleportPadBlock.LINKED, hasTarget), 3);
        }
    }

    public void setTarget(BlockPos target) {
        this.targetPos = target == null ? BlockPos.ZERO : target.immutable();
        this.hasTarget = target != null;
        setChanged();
        syncVisualState();
        if (level != null && !level.isClientSide) {
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        }
    }

    public int comparatorOutput() {
        if (!hasTarget) return 0;
        if (level instanceof ServerLevel sl && sl.shouldTickBlocksAt(targetPos)
                && sl.getBlockEntity(targetPos) instanceof TeleportPadBlockEntity) {
            return 15;
        }
        return 8;
    }

    public void interact(ServerPlayer player) {
        String actorId = player.getUUID().toString();
        if (player.isShiftKeyDown() && player.getMainHandItem().isEmpty()) {
            if (!access.canManage(actorId)) {
                player.displayClientMessage(Component.translatable("message.shanhe.teleport_pad.no_permission"), true);
                return;
            }
            boolean nextPublic = !access.publicAccess();
            access.setPublicAccess(actorId, nextPublic);
            setChanged();
            player.displayClientMessage(Component.translatable(
                    nextPublic ? "message.shanhe.teleport_pad.public_on" : "message.shanhe.teleport_pad.public_off"), true);
            return;
        }
        if (!hasTarget || !(level instanceof ServerLevel sl)) {
            player.displayClientMessage(Component.translatable("message.shanhe.teleport_pad.no_target"), true);
            return;
        }
        boolean originLoaded = sl.shouldTickBlocksAt(worldPosition);
        boolean targetLoaded = sl.shouldTickBlocksAt(targetPos);
        TeleportPadBlockEntity targetPad = targetLoaded && sl.getBlockEntity(targetPos) instanceof TeleportPadBlockEntity tp
                ? tp : null;
        boolean landingClear = targetLoaded
                && targetPad != null
                && sl.getBlockState(targetPos.above()).isAir()
                && sl.getBlockState(targetPos.above(2)).isAir();
        boolean permitted = access.canUse(actorId) && (targetPad != null && targetPad.access().canUse(actorId));
        player.getCapability(CultivationProvider.CAPABILITY).ifPresent(cap -> {
            if (cap.goldenCoreChallenge().status() == GoldenCoreBreakthroughRule.Status.IN_PROGRESS) {
                player.displayClientMessage(Component.translatable("message.shanhe.spell.blocked_breakthrough"), true);
                return;
            }
            TeleportPadRule.TeleportOutcome outcome = TeleportPadRule.evaluateTeleport(
                    originLoaded, targetLoaded, landingClear, permitted,
                    cap.ledger().personalQi(), TeleportPadRule.DEFAULT_QI_COST);
            if (outcome == TeleportPadRule.TeleportOutcome.SUCCESS) {
                cap.ledger().setPersonalQi(cap.ledger().personalQi() - TeleportPadRule.DEFAULT_QI_COST);
                cap.ledger().interruptQiRecovery();
                ShanheNetwork.sendToPlayer(player, new SyncCultivationPacket(cap.ledger().toSnapshot()));
                player.teleportTo(targetPos.getX() + 0.5, targetPos.getY() + 1.0, targetPos.getZ() + 0.5);
                sl.playSound(null, targetPos, net.minecraft.sounds.SoundEvents.ENDERMAN_TELEPORT, net.minecraft.sounds.SoundSource.PLAYERS, 0.8f, 1.0f);
            } else {
                player.displayClientMessage(Component.translatable("message.shanhe.teleport_pad.refused", outcome.name()), true);
            }
        });
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putBoolean("hasTarget", hasTarget);
        tag.putLong("targetPos", targetPos.asLong());

        FacilityAccessRule.Snapshot s = access.toSnapshot();
        tag.putString("owner_id", s.ownerId());
        tag.putBoolean("public_access", s.publicAccess());
        tag.putBoolean("authority_enabled", s.authorityEnabled());
        ListTag allowed = new ListTag();
        for (String p : s.allowedPlayers()) {
            allowed.add(StringTag.valueOf(p));
        }
        tag.put("allowed_players", allowed);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        hasTarget = tag.getBoolean("hasTarget");
        if (hasTarget) {
            targetPos = BlockPos.of(tag.getLong("targetPos"));
        }
        Set<String> allowed = new LinkedHashSet<>();
        ListTag list = tag.getList("allowed_players", Tag.TAG_STRING);
        for (int i = 0; i < list.size(); i++) {
            allowed.add(list.getString(i));
        }
        boolean auth = !tag.contains("authority_enabled") || tag.getBoolean("authority_enabled");
        access = FacilityAccessRule.fromSnapshot(new FacilityAccessRule.Snapshot(
                tag.getString("owner_id"),
                tag.getBoolean("public_access"),
                auth,
                allowed
        ));
    }
}
