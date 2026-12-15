package io.github.xize122.shanhe.content.item;

import io.github.xize122.shanhe.rules.profession.TalismanDeskRule;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public final class PracticeTalismanItem extends Item {
    public PracticeTalismanItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide || !(player instanceof ServerPlayer sp)) {
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }
        sp.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 100, 0));
        sp.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 200, 0));
        if (!sp.getAbilities().instabuild) {
            stack.shrink(1);
        }
        level.playSound(null, sp.blockPosition(), SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 0.5f, 1.3f);
        sp.displayClientMessage(Component.translatable("message.shanhe.practice_talisman.used",
                TalismanDeskRule.burnToAshQiRefund()), true);
        return InteractionResultHolder.sidedSuccess(stack, false);
    }
}
