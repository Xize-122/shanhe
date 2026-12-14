package io.github.xize122.shanhe.client;

import io.github.xize122.shanhe.api.ShanheConstants;
import io.github.xize122.shanhe.content.item.FreshHerbItem;
import io.github.xize122.shanhe.platform.registry.ShanheItems;
import io.github.xize122.shanhe.rules.herb.FreshnessRule;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

public final class ShanheClientSetup {
    private ShanheClientSetup() {}

    public static void register(IEventBus modBus) {
        modBus.addListener(ShanheClientSetup::onClientSetup);
    }

    private static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            ResourceLocation freshnessKey = new ResourceLocation(ShanheConstants.MOD_ID, "freshness_tier");
            ItemProperties.register(ShanheItems.FRESH_XISUI_HERB.get(), freshnessKey, (stack, level, entity, seed) ->
                    FreshnessRule.tierOf(FreshHerbItem.getFreshness(stack)).barCount() / 3.0f);
            ItemProperties.register(ShanheItems.FRESH_NINGLU_FLOWER.get(), freshnessKey, (stack, level, entity, seed) ->
                    FreshnessRule.tierOf(FreshHerbItem.getFreshness(stack)).barCount() / 3.0f);
        });
    }
}
