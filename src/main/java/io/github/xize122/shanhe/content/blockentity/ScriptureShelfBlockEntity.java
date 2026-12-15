package io.github.xize122.shanhe.content.blockentity;

import io.github.xize122.shanhe.platform.registry.ShanheBlockEntities;
import io.github.xize122.shanhe.rules.profession.ScriptureShelfRule;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class ScriptureShelfBlockEntity extends BlockEntity {
    private final ScriptureShelfRule rule = new ScriptureShelfRule();

    public ScriptureShelfBlockEntity(BlockPos pos, BlockState state) {
        super(ShanheBlockEntities.SCRIPTURE_SHELF.get(), pos, state);
    }

    public ScriptureShelfRule rule() { return rule; }

    public void interact(ServerPlayer player) {
        if (rule.ownerId().isEmpty()) {
            rule.setOwnerId(player.getUUID().toString());
            setChanged();
        }
        player.displayClientMessage(Component.translatable("message.shanhe.scripture_shelf.status",
                rule.occupiedCount(), ScriptureShelfRule.MAX_SLOTS), true);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putString("ownerId", rule.ownerId());
        String[] slots = rule.snapshotSlots();
        for (int i = 0; i < slots.length; i++) {
            if (slots[i] != null) tag.putString("slot_" + i, slots[i]);
        }
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        String[] loaded = new String[ScriptureShelfRule.MAX_SLOTS];
        for (int i = 0; i < loaded.length; i++) {
            if (tag.contains("slot_" + i)) loaded[i] = tag.getString("slot_" + i);
        }
        rule.load(tag.getString("ownerId"), loaded);
    }
}
