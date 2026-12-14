package io.github.xize122.shanhe.content.item;

import io.github.xize122.shanhe.api.ShanheIds;
import io.github.xize122.shanhe.content.capability.CultivationProvider;
import io.github.xize122.shanhe.platform.network.ShanheNetwork;
import io.github.xize122.shanhe.platform.network.SyncCultivationPacket;
import io.github.xize122.shanhe.rules.qi.Realm;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Consumable pill/powder item (Huiling Powder / Foundation Aux Pill).
 */
public final class SpiritPillItem extends Item {
    private final int qiGain;
    private final String langKey;

    public SpiritPillItem(Properties properties, int qiGain, String langKey) {
        super(properties);
        this.qiGain = qiGain;
        this.langKey = langKey;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && player instanceof ServerPlayer sp) {
            sp.getCapability(CultivationProvider.CAPABILITY).ifPresent(cap -> {
                if (cap.ledger().realm() == Realm.MORTAL) {
                    sp.displayClientMessage(Component.translatable("message.shanhe.pill.mortal"), true);
                    return;
                }
                int effectiveGain = (stack.hasTag() && stack.getTag().getBoolean("degraded") && ShanheIds.HUILING_POWDER.equals(langKey))
                        ? 8 : qiGain;
                int before = cap.ledger().personalQi();
                int gained = Math.min(effectiveGain, cap.ledger().realm().maxPersonalQi() - before);
                cap.ledger().setPersonalQi(before + gained);
                if (ShanheIds.FOUNDATION_AUX_PILL.equals(langKey)) {
                    cap.ledger().markFoundationPillConsumed();
                }
                if (!sp.getAbilities().instabuild) {
                    stack.shrink(1);
                }
                ShanheNetwork.sendToPlayer(sp, new SyncCultivationPacket(cap.ledger().toSnapshot()));
                sp.displayClientMessage(Component.translatable("message.shanhe." + langKey + ".used", gained), true);
            });
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
