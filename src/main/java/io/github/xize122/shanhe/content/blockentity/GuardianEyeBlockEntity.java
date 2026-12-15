package io.github.xize122.shanhe.content.blockentity;

import io.github.xize122.shanhe.platform.registry.ShanheBlockEntities;
import io.github.xize122.shanhe.rules.formation.GuardianBarrierRule;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class GuardianEyeBlockEntity extends BlockEntity {
    private GuardianBarrierRule rule = new GuardianBarrierRule();

    public GuardianEyeBlockEntity(BlockPos pos, BlockState state) {
        super(ShanheBlockEntities.GUARDIAN_EYE.get(), pos, state);
    }

    public GuardianBarrierRule rule() { return rule; }

    public void interact(ServerPlayer player) {
        if (player.isShiftKeyDown()) {
            boolean on = !rule.active() ? rule.activate(0) : false;
            if (!on && rule.active()) {
                rule = GuardianBarrierRule.fromSnapshot(new GuardianBarrierRule.Snapshot(
                        rule.emergencyPool(), false, rule.area(), rule.surface()));
            }
            setChanged();
        }
        player.displayClientMessage(Component.translatable("message.shanhe.guardian_eye.status",
                rule.active() ? 1 : 0, rule.maintenanceCost(), rule.emergencyPool()), true);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        GuardianBarrierRule.Snapshot s = rule.toSnapshot();
        tag.putInt("pool", s.emergencyPool());
        tag.putBoolean("active", s.active());
        tag.putInt("area", s.area());
        tag.putInt("surface", s.surface());
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        int a = tag.contains("area") ? tag.getInt("area") : 16;
        int surf = tag.contains("surface") ? tag.getInt("surface") : 80;
        rule = GuardianBarrierRule.fromSnapshot(new GuardianBarrierRule.Snapshot(
                tag.getInt("pool"), tag.getBoolean("active"), a, surf));
    }
}
