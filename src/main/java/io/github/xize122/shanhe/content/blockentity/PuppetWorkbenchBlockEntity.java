package io.github.xize122.shanhe.content.blockentity;

import io.github.xize122.shanhe.platform.registry.ShanheBlockEntities;
import io.github.xize122.shanhe.rules.profession.PuppetWorkbenchRule;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class PuppetWorkbenchBlockEntity extends BlockEntity {
    private final PuppetWorkbenchRule rule = new PuppetWorkbenchRule(0);

    public PuppetWorkbenchBlockEntity(BlockPos pos, BlockState state) {
        super(ShanheBlockEntities.PUPPET_WORKBENCH.get(), pos, state);
    }

    public PuppetWorkbenchRule rule() { return rule; }

    public void interact(ServerPlayer player) {
        player.displayClientMessage(Component.translatable("message.shanhe.puppet_workbench.status",
                rule.toolDurability(), rule.completedOps(), rule.isHalted() ? 1 : 0), true);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("toolDurability", rule.toolDurability());
        tag.putInt("completedOps", rule.completedOps());
        tag.putBoolean("halted", rule.isHalted());
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        rule.load(tag.getInt("toolDurability"), tag.getInt("completedOps"), tag.getBoolean("halted"));
    }
}
