package io.github.xize122.shanhe.content.item;

import io.github.xize122.shanhe.api.ShanheConstants;
import io.github.xize122.shanhe.content.capability.CultivationProvider;
import io.github.xize122.shanhe.platform.network.ShanheNetwork;
import io.github.xize122.shanhe.platform.network.SyncCultivationPacket;
import io.github.xize122.shanhe.rules.qi.Realm;
import io.github.xize122.shanhe.rules.qi.SpiritStoneRule;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/**
 * Low Spirit Stone (下品灵石):
 * - Empty shell (qi == 0, no tag) or charged (1..80).
 * - Only full stones (qi == 80) qualify for high-tier pill recipes like Foundation Aux Pill.
 * - Cultivators (Qi Condensation+) may sneak-use to infuse up to 16 personal qi per click into a stone.
 */
public final class LowSpiritStoneItem extends Item {
    public static final String TAG_QI = "qi";

    public LowSpiritStoneItem(Properties properties) {
        super(properties);
    }

    public static int getQi(ItemStack stack) {
        if (!stack.hasTag()) {
            return 0;
        }
        return SpiritStoneRule.clampQi(stack.getTag().getInt(TAG_QI));
    }

    public static void setQi(ItemStack stack, int qi) {
        int clamped = SpiritStoneRule.clampQi(qi);
        if (clamped <= 0) {
            stack.removeTagKey(TAG_QI);
        } else {
            stack.getOrCreateTag().putInt(TAG_QI, clamped);
        }
    }

    public static ItemStack createWithQi(Item item, int qi) {
        ItemStack stack = new ItemStack(item, 1);
        setQi(stack, qi);
        return stack;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!player.isShiftKeyDown()) {
            return InteractionResultHolder.pass(stack);
        }
        if (!level.isClientSide && player instanceof ServerPlayer sp) {
            sp.getCapability(CultivationProvider.CAPABILITY).ifPresent(cap -> {
                if (cap.ledger().realm() == Realm.MORTAL) {
                    sp.displayClientMessage(Component.translatable("message.shanhe.low_spirit_stone.mortal"), true);
                    return;
                }
                int currentStoneQi = getQi(stack);
                if (SpiritStoneRule.isFull(currentStoneQi)) {
                    sp.displayClientMessage(Component.translatable("message.shanhe.low_spirit_stone.full"), true);
                    return;
                }
                int personalQi = cap.ledger().personalQi();
                int budget = Math.min(16, personalQi);
                SpiritStoneRule.TransferResult res = SpiritStoneRule.charge(currentStoneQi, budget);
                if (res.transferredQi() <= 0) {
                    sp.displayClientMessage(Component.translatable("message.shanhe.low_spirit_stone.no_qi"), true);
                    return;
                }
                cap.ledger().setPersonalQi(personalQi - res.transferredQi());
                if (stack.getCount() == 1) {
                    setQi(stack, res.newStoneQi());
                } else {
                    stack.shrink(1);
                    ItemStack infused = createWithQi(this, res.newStoneQi());
                    if (!sp.getInventory().add(infused)) {
                        sp.drop(infused, false);
                    }
                }
                ShanheNetwork.sendToPlayer(sp, new SyncCultivationPacket(cap.ledger().toSnapshot()));
                sp.displayClientMessage(
                        Component.translatable("message.shanhe.low_spirit_stone.infused",
                                res.newStoneQi(), ShanheConstants.SPIRIT_STONE_CAPACITY),
                        true
                );
            });
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        int qi = getQi(stack);
        return qi > 0 && qi < ShanheConstants.SPIRIT_STONE_CAPACITY;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(13.0f * getQi(stack) / ShanheConstants.SPIRIT_STONE_CAPACITY);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return 0x4FD9E8;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        int qi = getQi(stack);
        if (qi == 0) {
            tooltip.add(Component.translatable("tooltip.shanhe.low_spirit_stone.empty"));
        } else if (SpiritStoneRule.isFull(qi)) {
            tooltip.add(Component.translatable("tooltip.shanhe.low_spirit_stone.full", qi, ShanheConstants.SPIRIT_STONE_CAPACITY));
        } else {
            tooltip.add(Component.translatable("tooltip.shanhe.low_spirit_stone.partial", qi, ShanheConstants.SPIRIT_STONE_CAPACITY));
        }
    }
}
