package io.github.xize122.shanhe.content.blockentity;

import io.github.xize122.shanhe.platform.registry.ShanheBlockEntities;
import io.github.xize122.shanhe.rules.profession.LightningPillarRule;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class LightningPillarBlockEntity extends BlockEntity {
    private final LightningPillarRule rule = new LightningPillarRule();

    public LightningPillarBlockEntity(BlockPos pos, BlockState state) {
        super(ShanheBlockEntities.LIGHTNING_PILLAR.get(), pos, state);
    }

    public LightningPillarRule rule() { return rule; }

    public void interact(ServerPlayer player) {
        player.displayClientMessage(Component.translatable("message.shanhe.lightning_pillar.status",
                rule.storedCharge(), LightningPillarRule.MAX_CHARGE), true);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("storedCharge", rule.storedCharge());
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        rule.load(tag.getInt("storedCharge"));
    }
}
