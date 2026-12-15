package io.github.xize122.shanhe.client;

import io.github.xize122.shanhe.api.ShanheConstants;
import io.github.xize122.shanhe.content.item.FreshHerbItem;
import io.github.xize122.shanhe.content.item.LowSpiritStoneItem;
import io.github.xize122.shanhe.content.item.PlainIronSwordItem;
import io.github.xize122.shanhe.platform.registry.ShanheItems;
import io.github.xize122.shanhe.rules.herb.FreshnessRule;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

public final class ShanheClientSetup {
    private ShanheClientSetup() {}

    public static void register(IEventBus modBus) {
        modBus.addListener(ShanheClientSetup::onClientSetup);
        modBus.addListener(ShanheClientSetup::onRegisterOverlays);
    }

    private static void onRegisterOverlays(RegisterGuiOverlaysEvent event) {
        event.registerAboveAll("cultivation_hud", ShanheHudOverlay::render);
    }

    private static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            ResourceLocation freshnessKey = new ResourceLocation(ShanheConstants.MOD_ID, "freshness_tier");
            ItemProperties.register(ShanheItems.FRESH_XISUI_HERB.get(), freshnessKey, (stack, level, entity, seed) ->
                    FreshnessRule.tierOf(FreshHerbItem.getFreshness(stack)).barCount() / 3.0f);
            ItemProperties.register(ShanheItems.FRESH_NINGLU_FLOWER.get(), freshnessKey, (stack, level, entity, seed) ->
                    FreshnessRule.tierOf(FreshHerbItem.getFreshness(stack)).barCount() / 3.0f);

            ItemProperties.register(ShanheItems.LOW_SPIRIT_STONE.get(),
                    new ResourceLocation(ShanheConstants.MOD_ID, "qi_fill"),
                    (stack, level, entity, seed) -> LowSpiritStoneItem.getQi(stack) / (float) ShanheConstants.SPIRIT_STONE_CAPACITY);

            var sword = ShanheItems.PLAIN_IRON_SWORD.get();
            ItemProperties.register(sword, new ResourceLocation(ShanheConstants.MOD_ID, "grade"), (stack, level, entity, seed) ->
                    stack.hasTag() ? stack.getTag().getInt(PlainIronSwordItem.TAG_GRADE) / 7.0f : 0.0f);
            ItemProperties.register(sword, new ResourceLocation(ShanheConstants.MOD_ID, "qi_level"), (stack, level, entity, seed) ->
                    stack.hasTag() ? stack.getTag().getInt(PlainIronSwordItem.TAG_QI_LEVEL) / 3.0f : 0.0f);
            ItemProperties.register(sword, new ResourceLocation(ShanheConstants.MOD_ID, "damaged"), (stack, level, entity, seed) ->
                    PlainIronSwordItem.isDamagedEmbryo(stack) ? 1.0f : 0.0f);
            ItemProperties.register(sword, new ResourceLocation(ShanheConstants.MOD_ID, "state"), (stack, level, entity, seed) ->
                    stack.hasTag() ? stack.getTag().getInt(PlainIronSwordItem.TAG_STATE) / 4.0f : 0.0f);
        });
    }
}
