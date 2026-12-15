package io.github.xize122.shanhe.content.blockentity;

import io.github.xize122.shanhe.content.worlddata.EarthQiSavedData;
import io.github.xize122.shanhe.platform.registry.ShanheBlockEntities;
import io.github.xize122.shanhe.platform.registry.ShanheBlocks;
import io.github.xize122.shanhe.rules.qi.VeinAndValveRule;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;

public final class FlowValveBlockEntity extends BlockEntity {
    private VeinAndValveRule rule = new VeinAndValveRule();
    private boolean forcedAuthorized = false;

    public FlowValveBlockEntity(BlockPos pos, BlockState state) {
        super(ShanheBlockEntities.FLOW_VALVE.get(), pos, state);
    }

    public VeinAndValveRule rule() { return resolveRule(); }
    public boolean forcedAuthorized() { return forcedAuthorized; }

    @Nullable
    public BlockPos findAttachedVeinSourcePos() {
        if (level == null) return null;
        for (Direction d : Direction.values()) {
            BlockPos adj = worldPosition.relative(d);
            if (level.getBlockState(adj).is(ShanheBlocks.VEIN_CORE.get())) {
                return adj.immutable();
            }
        }
        for (Direction d : Direction.values()) {
            BlockPos adj = worldPosition.relative(d);
            if (level.getBlockState(adj).is(ShanheBlocks.VEIN_TAP_STONE.get())) {
                for (Direction d2 : Direction.values()) {
                    BlockPos core = adj.relative(d2);
                    if (level.getBlockState(core).is(ShanheBlocks.VEIN_CORE.get())) {
                        return core.immutable();
                    }
                }
                return adj.immutable();
            }
        }
        return null;
    }

    public VeinAndValveRule resolveRule() {
        if (level instanceof ServerLevel sl) {
            BlockPos src = findAttachedVeinSourcePos();
            if (src != null) {
                return EarthQiSavedData.get(sl).getOrCreateVeinPool(src);
            }
        }
        return rule;
    }

    public boolean isAttachedToVeinSource() {
        return findAttachedVeinSourcePos() != null;
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (level instanceof ServerLevel sl) {
            EarthQiSavedData.get(sl).registerFlowValve(worldPosition);
        }
    }

    @Override
    public void setRemoved() {
        if (level instanceof ServerLevel sl) {
            EarthQiSavedData.get(sl).unregisterFlowValve(worldPosition);
        }
        super.setRemoved();
    }

    public void interact(ServerPlayer player) {
        if (!isAttachedToVeinSource()) {
            player.displayClientMessage(Component.translatable("message.shanhe.flow_valve.need_vein"), true);
            return;
        }
        forcedAuthorized = !forcedAuthorized;
        setChanged();
        if (level != null) {
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        }
        player.displayClientMessage(Component.translatable(
                forcedAuthorized ? "message.shanhe.flow_valve.forced_on" : "message.shanhe.flow_valve.forced_off",
                resolveRule().storage()), true);
    }

    public int comparatorOutput() {
        VeinAndValveRule active = resolveRule();
        if (active.isForcedLockout()) return 15;
        return Math.max(0, Math.min(14, active.storage() * 14 / 360));
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        VeinAndValveRule.Snapshot s = rule.toSnapshot();
        tag.putInt("storage", s.storage());
        tag.putBoolean("lockout", s.forcedLockout());
        tag.putBoolean("forced_auth", forcedAuthorized);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        int st = tag.contains("storage") ? tag.getInt("storage") : 180;
        rule = VeinAndValveRule.fromSnapshot(new VeinAndValveRule.Snapshot(st, tag.getBoolean("lockout")));
        forcedAuthorized = tag.getBoolean("forced_auth");
    }
}
