package io.github.xize122.shanhe.platform.registry;

import io.github.xize122.shanhe.api.ShanheConstants;
import io.github.xize122.shanhe.api.ShanheIds;
import io.github.xize122.shanhe.content.block.MeditationMatBlock;
import io.github.xize122.shanhe.content.block.QiLampBlock;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ShanheBlocks {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, ShanheConstants.MOD_ID);

    public static final RegistryObject<MeditationMatBlock> MEDITATION_MAT =
            BLOCKS.register(ShanheIds.MEDITATION_MAT, MeditationMatBlock::new);

    public static final RegistryObject<QiLampBlock> QI_LAMP =
            BLOCKS.register(ShanheIds.QI_LAMP, QiLampBlock::new);

    private ShanheBlocks() {}

    public static void register(IEventBus modBus) {
        BLOCKS.register(modBus);
    }
}
