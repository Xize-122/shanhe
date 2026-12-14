package io.github.xize122.shanhe;

import com.mojang.logging.LogUtils;
import io.github.xize122.shanhe.api.ShanheConstants;
import io.github.xize122.shanhe.client.ShanheClientSetup;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import org.slf4j.Logger;

@Mod(ShanheConstants.MOD_ID)
public final class ShanheMod {
    public static final Logger LOGGER = LogUtils.getLogger();

    public ShanheMod() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        if (FMLEnvironment.dist.isClient()) {
            ShanheClientSetup.register(modBus);
        }
        LOGGER.info("Shanhe mod initialized (1.20.1 / NeoForge)");
    }
}
