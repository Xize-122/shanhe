package io.github.xize122.shanhe.content.item;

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
                int before = cap.ledger().personalQi();
                int restored = Math.min(12, cap.ledger().realm().maxPersonalQi() - before);
                cap.ledger().setPersonalQi(before + restored);
                if (!sp.getAbilities().instabuild) {
                    stack.shrink(1);
                }
                ShanheNetwork.sendToPlayer(sp, new SyncCultivationPacket(cap.ledger().toSnapshot()));
                sp.displayClientMessage(Component.translatable("message.shanhe.nuanxi_powder.used", restored), true);
            });
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
