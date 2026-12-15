package io.github.xize122.shanhe.content.blockentity;

import io.github.xize122.shanhe.platform.registry.ShanheBlockEntities;
import io.github.xize122.shanhe.platform.registry.ShanheItems;
import io.github.xize122.shanhe.rules.profession.SpiritBeastNestRule;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class SpiritBeastNestBlockEntity extends BlockEntity {
    private final SpiritBeastNestRule rule = new SpiritBeastNestRule();
    private int tickAccum = 0;

    public SpiritBeastNestBlockEntity(BlockPos pos, BlockState state) {
        super(ShanheBlockEntities.SPIRIT_BEAST_NEST.get(), pos, state);
    }

    public SpiritBeastNestRule rule() { return rule; }

    public static void serverTick(Level level, BlockPos pos, BlockState state, SpiritBeastNestBlockEntity be) {
        if (!be.rule.isFeeding()) return;
        be.tickAccum++;
        if (be.tickAccum >= 20) {
            be.tickAccum = 0;
            be.rule.tickRound();
            be.setChanged();
        }
    }

    public void interact(ServerPlayer player, ItemStack held) {
        if (held.is(ShanheItems.GRAIN_CAKE.get()) && rule.feedGrainCake(true)) {
            if (!player.getAbilities().instabuild) held.shrink(1);
            setChanged();
        }
        player.displayClientMessage(Component.translatable("message.shanhe.spirit_beast_nest.status",
                rule.stamina(), rule.maxStamina(), rule.feedProgress()), true);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("stamina", rule.stamina());
        tag.putInt("maxStamina", rule.maxStamina());
        tag.putBoolean("feeding", rule.isFeeding());
        tag.putInt("feedProgress", rule.feedProgress());
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        int maxS = tag.contains("maxStamina") ? tag.getInt("maxStamina") : SpiritBeastNestRule.DEFAULT_MAX_STAMINA;
        rule.load(tag.getInt("stamina"), maxS, tag.getBoolean("feeding"), tag.getInt("feedProgress"));
    }
}
