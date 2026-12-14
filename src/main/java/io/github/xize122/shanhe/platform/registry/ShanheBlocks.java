package io.github.xize122.shanhe.platform.registry;

import io.github.xize122.shanhe.api.ShanheConstants;
import io.github.xize122.shanhe.api.ShanheIds;
import io.github.xize122.shanhe.content.block.AlchemyFurnaceBlock;
import io.github.xize122.shanhe.content.block.HerbDryingRackBlock;
import io.github.xize122.shanhe.content.block.MeditationMatBlock;
import io.github.xize122.shanhe.content.block.QiLampBlock;
import io.github.xize122.shanhe.content.block.SeedlingBasinBlock;
import io.github.xize122.shanhe.content.block.SpiritCropBlock;
import io.github.xize122.shanhe.content.block.SpiritFarmlandBlock;
import io.github.xize122.shanhe.rules.herb.HerbType;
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

    public static final RegistryObject<SeedlingBasinBlock> SEEDLING_BASIN =
            BLOCKS.register(ShanheIds.SEEDLING_BASIN, SeedlingBasinBlock::new);

    public static final RegistryObject<HerbDryingRackBlock> HERB_DRYING_RACK =
            BLOCKS.register(ShanheIds.HERB_DRYING_RACK, HerbDryingRackBlock::new);

    public static final RegistryObject<SpiritFarmlandBlock> SPIRIT_FARMLAND =
            BLOCKS.register(ShanheIds.SPIRIT_FARMLAND, SpiritFarmlandBlock::new);

    public static final RegistryObject<SpiritCropBlock> XISUI_HERB_CROP =
            BLOCKS.register(ShanheIds.XISUI_HERB_CROP, () -> new SpiritCropBlock(HerbType.XISUI_HERB));

    public static final RegistryObject<SpiritCropBlock> NINGLU_FLOWER_CROP =
            BLOCKS.register(ShanheIds.NINGLU_FLOWER_CROP, () -> new SpiritCropBlock(HerbType.NINGLU_FLOWER));

    public static final RegistryObject<SpiritCropBlock> SPIRIT_GRAIN_CROP =
            BLOCKS.register(ShanheIds.SPIRIT_GRAIN_CROP, () -> new SpiritCropBlock(HerbType.SPIRIT_GRAIN));

    public static final RegistryObject<AlchemyFurnaceBlock> ALCHEMY_FURNACE =
            BLOCKS.register(ShanheIds.ALCHEMY_FURNACE, AlchemyFurnaceBlock::new);

    private ShanheBlocks() {}

    public static void register(IEventBus modBus) {
        BLOCKS.register(modBus);
    }
}
