package io.github.xize122.shanhe.content.blockentity;

import io.github.xize122.shanhe.platform.registry.ShanheBlockEntities;
import io.github.xize122.shanhe.rules.formation.FormationHubRule;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class FormationHubBlockEntity extends BlockEntity {
    private FormationHubRule rule = new FormationHubRule();

    public FormationHubBlockEntity(BlockPos pos, BlockState state) {
        super(ShanheBlockEntities.FORMATION_HUB.get(), pos, state);
    }

    public FormationHubRule rule() { return rule; }

    public void interact(ServerPlayer player) {
        FormationHubRule.Mode[] modes = FormationHubRule.Mode.values();
        FormationHubRule.Mode next = modes[(rule.mode().ordinal() + 1) % modes.length];
        rule.setMode(next);
        setChanged();
        player.displayClientMessage(Component.translatable("message.shanhe.formation_hub.mode", next.name()), true);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putString("mode", rule.toSnapshot().mode().name());
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        FormationHubRule.Mode m = FormationHubRule.Mode.NORMAL;
        if (tag.contains("mode")) {
            try { m = FormationHubRule.Mode.valueOf(tag.getString("mode")); } catch (IllegalArgumentException ignored) {}
        }
        rule = FormationHubRule.fromSnapshot(new FormationHubRule.Snapshot(m));
    }
}
