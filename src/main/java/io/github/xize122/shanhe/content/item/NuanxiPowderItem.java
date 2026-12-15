package io.github.xize122.shanhe.content.item;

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

public final class NuanxiPowderItem extends Item {
    public NuanxiPowderItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && player instanceof ServerPlayer sp) {
            sp.getCapability(CultivationProvider.CAPABILITY).ifPresent(cap -> {
                if (cap.ledger().realm() == Realm.MORTAL) {
                    sp.displayClientMessage(Component.translatable("message.shanhe.nuanxi_powder.mortal"), true);
                    return;
                }
                if (cap.goldenCoreChallenge().status() == GoldenCoreBreakthroughRule.Status.IN_PROGRESS) {
                    sp.displayClientMessage(Component.translatable("message.shanhe.pill.blocked_breakthrough"), true);
                    return;
                }
                if (!cap.ledger().needsPersonalRecovery()) {
                    sp.displayClientMessage(Component.translatable("message.shanhe.pill.full_and_no_debt"), true);
                    return;
                }
                CultivationLedger.DirectRecoveryResult res = cap.ledger().applyDirectQiRecovery(12);
                if (!sp.getAbilities().instabuild) {
                    stack.shrink(1);
                }
                ShanheNetwork.sendToPlayer(sp, new SyncCultivationPacket(cap.ledger().toSnapshot()));
                if (res.debtRepaid() > 0) {
                    sp.displayClientMessage(Component.translatable("message.shanhe.pill.repaid_and_used",
                            res.debtRepaid(), res.personalQiGained()), true);
                } else {
                    sp.displayClientMessage(Component.translatable("message.shanhe.nuanxi_powder.used",
                            res.personalQiGained()), true);
                }
            });
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
