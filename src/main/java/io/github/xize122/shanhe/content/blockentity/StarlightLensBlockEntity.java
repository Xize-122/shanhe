package io.github.xize122.shanhe.content.blockentity;

import io.github.xize122.shanhe.platform.registry.ShanheBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class StarlightLensBlockEntity extends BlockEntity {
    private int lastOutputStrength = 0;

    public StarlightLensBlockEntity(BlockPos pos, BlockState state) {
        super(ShanheBlockEntities.STARLIGHT_LENS.get(), pos, state);
    }

    public int lastOutputStrength() { return lastOutputStrength; }

    public void setLastOutputStrength(int value) {
        this.lastOutputStrength = Math.max(0, value);
        setChanged();
    }

    public void interact(ServerPlayer player) {
        player.displayClientMessage(
                Component.translatable("message.shanhe.starlight_lens.status", lastOutputStrength), true);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("lastOutputStrength", lastOutputStrength);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        lastOutputStrength = tag.getInt("lastOutputStrength");
    }
}
