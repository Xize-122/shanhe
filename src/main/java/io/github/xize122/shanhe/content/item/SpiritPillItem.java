package io.github.xize122.shanhe.content.item;

import io.github.xize122.shanhe.api.ShanheIds;
import io.github.xize122.shanhe.content.capability.CultivationProvider;
import io.github.xize122.shanhe.platform.network.ShanheNetwork;
import io.github.xize122.shanhe.platform.network.SyncCultivationPacket;
import io.github.xize122.shanhe.rules.qi.CultivationLedger;
import io.github.xize122.shanhe.rules.qi.GoldenCoreBreakthroughRule;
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
 * Consumable pill/powder item (Huiling Powder / Foundation Aux Pill / Ningying Dew / Quench Body Elixir).
 */
public final class SpiritPillItem extends Item {
    private static final int HUILING_COOLDOWN_TICKS = 100;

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
            if (ShanheIds.HUILING_POWDER.equals(langKey) && sp.getCooldowns().isOnCooldown(this)) {
                return InteractionResultHolder.pass(stack);
            }
            sp.getCapability(CultivationProvider.CAPABILITY).ifPresent(cap -> {
                if (cap.ledger().realm() == Realm.MORTAL) {
                    sp.displayClientMessage(Component.translatable("message.shanhe.pill.mortal"), true);
                    return;
                }
                if (cap.goldenCoreChallenge().status() == GoldenCoreBreakthroughRule.Status.IN_PROGRESS) {
                    sp.displayClientMessage(Component.translatable("message.shanhe.pill.blocked_breakthrough"), true);
                    return;
                }
                boolean needsAuxMark = ShanheIds.FOUNDATION_AUX_PILL.equals(langKey)
                        && !cap.ledger().foundationPillConsumed();
                if (!cap.ledger().needsPersonalRecovery() && !needsAuxMark) {
                    sp.displayClientMessage(Component.translatable("message.shanhe.pill.full_and_no_debt"), true);
                    return;
                }

                int effectiveGain = (stack.hasTag() && stack.getTag().getBoolean("degraded") && ShanheIds.HUILING_POWDER.equals(langKey))
                        ? 8 : qiGain;
                CultivationLedger.DirectRecoveryResult res = cap.ledger().applyDirectQiRecovery(effectiveGain);
                if (ShanheIds.FOUNDATION_AUX_PILL.equals(langKey)) {
                    cap.ledger().markFoundationPillConsumed();
                }
                if (ShanheIds.HUILING_POWDER.equals(langKey)) {
                    sp.getCooldowns().addCooldown(this, HUILING_COOLDOWN_TICKS);
                }
                if (!sp.getAbilities().instabuild) {
                    stack.shrink(1);
                }
                ShanheNetwork.sendToPlayer(sp, new SyncCultivationPacket(cap.ledger().toSnapshot()));
                if (res.debtRepaid() > 0) {
                    sp.displayClientMessage(Component.translatable("message.shanhe.pill.repaid_and_used",
                            res.debtRepaid(), res.personalQiGained()), true);
                } else {
                    sp.displayClientMessage(Component.translatable("message.shanhe." + langKey + ".used",
                            res.personalQiGained()), true);
                }
            });
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
