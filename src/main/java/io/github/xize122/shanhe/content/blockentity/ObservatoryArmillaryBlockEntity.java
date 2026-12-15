package io.github.xize122.shanhe.content.blockentity;

import io.github.xize122.shanhe.platform.registry.ShanheBlockEntities;
import io.github.xize122.shanhe.rules.profession.StarlightObservatoryRule;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class ObservatoryArmillaryBlockEntity extends BlockEntity {
    private int starlightCharge = 0;

    public ObservatoryArmillaryBlockEntity(BlockPos pos, BlockState state) {
        super(ShanheBlockEntities.OBSERVATORY_ARMILLARY.get(), pos, state);
    }

    public int starlightCharge() { return starlightCharge; }

    public void interact(ServerPlayer player) {
        if (level instanceof ServerLevel sl) {
            int sky = sl.getBrightness(LightLayer.SKY, worldPosition.above());
            boolean night = sl.isNight();
            boolean valid = StarlightObservatoryRule.isValidCondition(sky, night);
            if (valid) {
                starlightCharge = Math.min(100, starlightCharge + 10);
                setChanged();
            }
            player.displayClientMessage(
                    Component.translatable("message.shanhe.observatory_armillary.status",
                            valid ? 1 : 0, sky, starlightCharge),
                    true);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("starlightCharge", starlightCharge);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        starlightCharge = tag.getInt("starlightCharge");
    }
}
