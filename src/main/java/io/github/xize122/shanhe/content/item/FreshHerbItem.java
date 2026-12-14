package io.github.xize122.shanhe.content.item;

import io.github.xize122.shanhe.api.ShanheConstants;
import io.github.xize122.shanhe.rules.herb.FreshnessRule;
import io.github.xize122.shanhe.rules.herb.HerbType;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

public final class FreshHerbItem extends Item {
    public static final String TAG_FRESHNESS = "freshness_rounds";

    private final HerbType herbType;

    public FreshHerbItem(HerbType herbType, Properties properties) {
        super(properties);
        this.herbType = herbType;
    }

    public HerbType herbType() {
        return herbType;
    }

    public static ItemStack createFresh(Item item) {
        ItemStack stack = new ItemStack(item);
        stack.getOrCreateTag().putInt(TAG_FRESHNESS, ShanheConstants.FRESH_HERB_MAX_ROUNDS);
        return stack;
    }

    public static int getFreshness(ItemStack stack) {
        if (!stack.hasTag() || !stack.getTag().contains(TAG_FRESHNESS)) {
            return ShanheConstants.FRESH_HERB_MAX_ROUNDS;
        }
        return FreshnessRule.clampRounds(stack.getTag().getInt(TAG_FRESHNESS));
    }

    public static void setFreshness(ItemStack stack, int rounds) {
        stack.getOrCreateTag().putInt(TAG_FRESHNESS, FreshnessRule.clampRounds(rounds));
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || !ItemStack.isSameItem(oldStack, newStack);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        int rounds = getFreshness(stack);
        FreshnessRule.Tier tier = FreshnessRule.tierOf(rounds);
        tooltip.add(Component.translatable("tooltip.shanhe.freshness." + tier.id(), rounds, ShanheConstants.FRESH_HERB_MAX_ROUNDS));
    }
}
