package io.github.xize122.shanhe.content.blockentity;

import io.github.xize122.shanhe.content.capability.CultivationProvider;
import io.github.xize122.shanhe.platform.network.ShanheNetwork;
import io.github.xize122.shanhe.platform.network.SyncCultivationPacket;
import io.github.xize122.shanhe.platform.registry.ShanheBlockEntities;
import io.github.xize122.shanhe.rules.profession.TeleportPadRule;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class TeleportPadBlockEntity extends BlockEntity {
    private boolean hasTarget = false;
    private BlockPos targetPos = BlockPos.ZERO;

    public TeleportPadBlockEntity(BlockPos pos, BlockState state) {
        super(ShanheBlockEntities.TELEPORT_PAD.get(), pos, state);
    }

    public void setTarget(BlockPos target) {
        this.targetPos = target == null ? BlockPos.ZERO : target.immutable();
        this.hasTarget = target != null;
        setChanged();
        if (level != null && !level.isClientSide) {
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        }
    }

    public int comparatorOutput() {
        if (!hasTarget) return 0;
        if (level instanceof ServerLevel sl && sl.shouldTickBlocksAt(targetPos)) {
            return 15;
        }
        return 8;
    }

    public void interact(ServerPlayer player) {
        if (!hasTarget || !(level instanceof ServerLevel sl)) {
            player.displayClientMessage(Component.translatable("message.shanhe.teleport_pad.no_target"), true);
            return;
        }
        boolean originLoaded = sl.shouldTickBlocksAt(worldPosition);
        boolean targetLoaded = sl.shouldTickBlocksAt(targetPos);
        boolean landingClear = targetLoaded
                && sl.getBlockState(targetPos.above()).isAir()
                && sl.getBlockState(targetPos.above(2)).isAir();
        player.getCapability(CultivationProvider.CAPABILITY).ifPresent(cap -> {
            TeleportPadRule.TeleportOutcome outcome = TeleportPadRule.evaluateTeleport(
                    originLoaded, targetLoaded, landingClear, true,
                    cap.ledger().personalQi(), TeleportPadRule.DEFAULT_QI_COST);
            if (outcome == TeleportPadRule.TeleportOutcome.SUCCESS) {
                cap.ledger().setPersonalQi(cap.ledger().personalQi() - TeleportPadRule.DEFAULT_QI_COST);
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
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        hasTarget = tag.getBoolean("hasTarget");
        if (hasTarget) {
            targetPos = BlockPos.of(tag.getLong("targetPos"));
        }
    }
}
