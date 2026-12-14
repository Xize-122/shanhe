package io.github.xize122.shanhe.platform.registry;

import io.github.xize122.shanhe.api.ShanheConstants;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class ShanheCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ShanheConstants.MOD_ID);

    public static final RegistryObject<CreativeModeTab> MAIN_TAB = TABS.register("main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.shanhe"))
            .icon(() -> new ItemStack(ShanheItems.QI_LAMP.get()))
            .displayItems((params, output) -> {
                output.accept(ShanheItems.MEDITATION_MAT.get());
                output.accept(ShanheItems.QI_LAMP.get());
            })
            .build());

    private ShanheCreativeTabs() {}

    public static void register(IEventBus modBus) {
        TABS.register(modBus);
    }
}
