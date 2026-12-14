package io.github.xize122.shanhe.platform.registry;

import io.github.xize122.shanhe.api.ShanheConstants;
import io.github.xize122.shanhe.api.ShanheIds;
import io.github.xize122.shanhe.content.item.QiLampBlockItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ShanheItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, ShanheConstants.MOD_ID);

    public static final RegistryObject<Item> MEDITATION_MAT = ITEMS.register(
            ShanheIds.MEDITATION_MAT,
            () -> new BlockItem(ShanheBlocks.MEDITATION_MAT.get(), new Item.Properties().stacksTo(16))
    );

    public static final RegistryObject<Item> QI_LAMP = ITEMS.register(
            ShanheIds.QI_LAMP,
            () -> new QiLampBlockItem(ShanheBlocks.QI_LAMP.get(), new Item.Properties().stacksTo(16))
    );

    private ShanheItems() {}

    public static void register(IEventBus modBus) {
        ITEMS.register(modBus);
    }
}
