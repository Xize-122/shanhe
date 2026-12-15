package io.github.xize122.shanhe;

import com.mojang.logging.LogUtils;
import io.github.xize122.shanhe.api.ShanheConstants;
import io.github.xize122.shanhe.client.ShanheClientSetup;
import io.github.xize122.shanhe.platform.event.ShanheWorldEvents;
import io.github.xize122.shanhe.platform.network.ShanheNetwork;
import io.github.xize122.shanhe.platform.registry.ShanheBlockEntities;
import io.github.xize122.shanhe.platform.registry.ShanheBlocks;
import io.github.xize122.shanhe.platform.registry.ShanheCreativeTabs;
import io.github.xize122.shanhe.platform.registry.ShanheItems;
import io.github.xize122.shanhe.platform.registry.ShanheSounds;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import org.slf4j.Logger;

@Mod(ShanheConstants.MOD_ID)
public final class ShanheMod {
    public static final Logger LOGGER = LogUtils.getLogger();

    public ShanheMod() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();

        ShanheBlocks.register(modBus);
        ShanheItems.register(modBus);
        ShanheBlockEntities.register(modBus);
        ShanheSounds.register(modBus);
        ShanheCreativeTabs.register(modBus);

        modBus.addListener(this::onCommonSetup);
        modBus.addListener(ShanheWorldEvents::onRegisterCapabilities);
        MinecraftForge.EVENT_BUS.register(ShanheWorldEvents.class);

        if (FMLEnvironment.dist == Dist.CLIENT) {
            ShanheClientSetup.register(modBus);
        }
        LOGGER.info("Shanhe mod initialized (1.20.1 / NeoForge)");
    }

    private void onCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(ShanheNetwork::register);
    }
}
