package io.github.xize122.shanhe.content.blockentity;

import io.github.xize122.shanhe.content.block.StarlightLensBlock;
import io.github.xize122.shanhe.platform.registry.ShanheBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;

public final class StarlightLensBlockEntity extends BlockEntity {
    private int lastOutputStrength = 0;
    @Nullable
    private BlockPos nextTargetPos;

    public StarlightLensBlockEntity(BlockPos pos, BlockState state) {
        super(ShanheBlockEntities.STARLIGHT_LENS.get(), pos, state);
    }

    public int lastOutputStrength() { return lastOutputStrength; }
    @Nullable public BlockPos nextTargetPos() { return nextTargetPos; }

    public void setNextTargetPos(@Nullable BlockPos next) {
        this.nextTargetPos = next == null ? null : next.immutable();
        setChanged();
    }

    @Override
    public void onLoad() {
        super.onLoad();
        syncVisualState();
    }

    public void syncVisualState() {
        if (level == null || level.isClientSide) return;
        boolean lit = lastOutputStrength > 0;
        BlockState state = getBlockState();
        if (state.hasProperty(StarlightLensBlock.LIT) && state.getValue(StarlightLensBlock.LIT) != lit) {
            level.setBlock(worldPosition, state.setValue(StarlightLensBlock.LIT, lit), 3);
        }
    }

    public void setLastOutputStrength(int value) {
        this.lastOutputStrength = Math.max(0, value);
        setChanged();
        syncVisualState();
    }

    public void interact(ServerPlayer player) {
        player.displayClientMessage(
                Component.translatable("message.shanhe.starlight_lens.status", lastOutputStrength), true);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("lastOutputStrength", lastOutputStrength);
        if (nextTargetPos != null) {
            tag.putLong("next_target", nextTargetPos.asLong());
        }
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        lastOutputStrength = tag.getInt("lastOutputStrength");
        nextTargetPos = tag.contains("next_target") ? BlockPos.of(tag.getLong("next_target")) : null;
    }
}
