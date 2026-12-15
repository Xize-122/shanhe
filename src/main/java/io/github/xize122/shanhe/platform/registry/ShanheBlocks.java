package io.github.xize122.shanhe.platform.registry;

import io.github.xize122.shanhe.api.ShanheConstants;
import io.github.xize122.shanhe.api.ShanheIds;
import io.github.xize122.shanhe.content.block.AlchemyFurnaceBlock;
import io.github.xize122.shanhe.content.block.ArtificialCrystallizerBlock;
import io.github.xize122.shanhe.content.block.BuddingSpiritRockBlock;
import io.github.xize122.shanhe.content.block.CopperHeatBootBlock;
import io.github.xize122.shanhe.content.block.DualReleasePedestalBlock;
import io.github.xize122.shanhe.content.block.FlowValveBlock;
import io.github.xize122.shanhe.content.block.ForgingAnvilBlock;
import io.github.xize122.shanhe.content.block.ForgingFurnaceBlock;
import io.github.xize122.shanhe.content.block.FormationHubBlock;
import io.github.xize122.shanhe.content.block.GatheringEyeBlock;
import io.github.xize122.shanhe.content.block.GuardianEyeBlock;
import io.github.xize122.shanhe.content.block.HerbDryingRackBlock;
import io.github.xize122.shanhe.content.block.LightningPillarBlock;
import io.github.xize122.shanhe.content.block.MeditationMatBlock;
import io.github.xize122.shanhe.content.block.ObservatoryArmillaryBlock;
import io.github.xize122.shanhe.content.block.PuppetWorkbenchBlock;
import io.github.xize122.shanhe.content.block.QiLampBlock;
import io.github.xize122.shanhe.content.block.QiPillarBlock;
import io.github.xize122.shanhe.content.block.ReleasePedestalBlock;
import io.github.xize122.shanhe.content.block.ScriptureShelfBlock;
import io.github.xize122.shanhe.content.block.SeedlingBasinBlock;
import io.github.xize122.shanhe.content.block.SmallFlagBlock;
import io.github.xize122.shanhe.content.block.SpiritBeastNestBlock;
import io.github.xize122.shanhe.content.block.SpiritClusterBlock;
import io.github.xize122.shanhe.content.block.SpiritCropBlock;
import io.github.xize122.shanhe.content.block.SpiritFarmlandBlock;
import io.github.xize122.shanhe.content.block.SpiritFlueBlock;
import io.github.xize122.shanhe.content.block.SpiritRootStoneBlock;
import io.github.xize122.shanhe.content.block.SpiritSpringStoneBlock;
import io.github.xize122.shanhe.content.block.SpringQuenchTroughBlock;
import io.github.xize122.shanhe.content.block.StarlightLensBlock;
import io.github.xize122.shanhe.content.block.SwordRackBlock;
import io.github.xize122.shanhe.content.block.TalismanDeskBlock;
import io.github.xize122.shanhe.content.block.TeleportPadBlock;
import io.github.xize122.shanhe.content.block.VeinCoreBlock;
import io.github.xize122.shanhe.rules.formation.FormationNetworkRule;
import io.github.xize122.shanhe.rules.herb.HerbType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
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

    public static final RegistryObject<SmallFlagBlock> SMALL_FLAG =
            BLOCKS.register(ShanheIds.SMALL_FLAG, SmallFlagBlock::new);

    public static final RegistryObject<GatheringEyeBlock> GATHERING_EYE =
            BLOCKS.register(ShanheIds.GATHERING_EYE, GatheringEyeBlock::new);

    public static final RegistryObject<ForgingFurnaceBlock> FORGING_FURNACE =
            BLOCKS.register(ShanheIds.FORGING_FURNACE, ForgingFurnaceBlock::new);

    public static final RegistryObject<Block> SPIRIT_ORE = BLOCKS.register(
            ShanheIds.SPIRIT_ORE,
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .requiresCorrectToolForDrops()
                    .strength(3.0f, 3.0f)
                    .sound(SoundType.STONE))
    );

    public static final RegistryObject<Block> DEEPSLATE_SPIRIT_ORE = BLOCKS.register(
            ShanheIds.DEEPSLATE_SPIRIT_ORE,
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.DEEPSLATE)
                    .requiresCorrectToolForDrops()
                    .strength(4.5f, 3.0f)
                    .sound(SoundType.DEEPSLATE))
    );

    public static final RegistryObject<Block> REFRACTORY_BRICK = BLOCKS.register(
            ShanheIds.REFRACTORY_BRICK,
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_RED)
                    .requiresCorrectToolForDrops()
                    .strength(2.5f, 6.0f)
                    .sound(SoundType.STONE))
    );

    public static final RegistryObject<SpiritFlueBlock> SPIRIT_FLUE =
            BLOCKS.register(ShanheIds.SPIRIT_FLUE, SpiritFlueBlock::new);

    public static final RegistryObject<Block> STONE_PEDESTAL_BASE = BLOCKS.register(
            ShanheIds.STONE_PEDESTAL_BASE,
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .requiresCorrectToolForDrops()
                    .strength(2.0f, 4.0f)
                    .sound(SoundType.STONE))
    );

    public static final RegistryObject<CopperHeatBootBlock> COPPER_HEAT_BOOT =
            BLOCKS.register(ShanheIds.COPPER_HEAT_BOOT, CopperHeatBootBlock::new);

    public static final RegistryObject<ReleasePedestalBlock> RELEASE_PEDESTAL_SINGLE =
            BLOCKS.register(ShanheIds.RELEASE_PEDESTAL_SINGLE, ReleasePedestalBlock::new);

    public static final RegistryObject<SpiritSpringStoneBlock> SPIRIT_SPRING_STONE =
            BLOCKS.register(ShanheIds.SPIRIT_SPRING_STONE, SpiritSpringStoneBlock::new);

    public static final RegistryObject<SwordRackBlock> SWORD_RACK =
            BLOCKS.register(ShanheIds.SWORD_RACK, SwordRackBlock::new);

    public static final RegistryObject<QiPillarBlock> QI_PILLAR =
            BLOCKS.register(ShanheIds.QI_PILLAR, QiPillarBlock::new);

    public static final RegistryObject<DualReleasePedestalBlock> RELEASE_PEDESTAL_DOUBLE =
            BLOCKS.register(ShanheIds.RELEASE_PEDESTAL_DOUBLE, DualReleasePedestalBlock::new);

    public static final RegistryObject<FlowValveBlock> FLOW_VALVE =
            BLOCKS.register(ShanheIds.FLOW_VALVE, FlowValveBlock::new);

    public static final RegistryObject<Block> VEIN_TAP_STONE = BLOCKS.register(
            ShanheIds.VEIN_TAP_STONE,
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.DEEPSLATE)
                    .requiresCorrectToolForDrops()
                    .strength(3.0f, 4.0f)
                    .sound(SoundType.STONE))
    );

    public static final RegistryObject<ArtificialCrystallizerBlock> ARTIFICIAL_CRYSTALLIZER =
            BLOCKS.register(ShanheIds.ARTIFICIAL_CRYSTALLIZER, ArtificialCrystallizerBlock::new);

    public static final RegistryObject<Block> SPIRIT_GOLD_BASE = BLOCKS.register(
            ShanheIds.SPIRIT_GOLD_BASE,
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.GOLD)
                    .requiresCorrectToolForDrops()
                    .strength(3.0f, 6.0f)
                    .sound(SoundType.METAL))
    );

    public static final RegistryObject<Block> SPIRIT_COPPER_WIRE = BLOCKS.register(
            ShanheIds.SPIRIT_COPPER_WIRE,
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_ORANGE)
                    .strength(1.0f, 2.0f)
                    .sound(SoundType.COPPER)
                    .noOcclusion())
    );

    public static final RegistryObject<ForgingAnvilBlock> FORGING_ANVIL =
            BLOCKS.register(ShanheIds.FORGING_ANVIL, ForgingAnvilBlock::new);

    public static final RegistryObject<SpringQuenchTroughBlock> SPRING_QUENCH_TROUGH =
            BLOCKS.register(ShanheIds.SPRING_QUENCH_TROUGH, SpringQuenchTroughBlock::new);

    public static final RegistryObject<SmallFlagBlock> SPIRIT_FLAG =
            BLOCKS.register(ShanheIds.SPIRIT_FLAG, () -> new SmallFlagBlock(FormationNetworkRule.FlagTier.SPIRIT));

    public static final RegistryObject<SmallFlagBlock> TREASURE_FLAG =
            BLOCKS.register(ShanheIds.TREASURE_FLAG, () -> new SmallFlagBlock(FormationNetworkRule.FlagTier.TREASURE));

    public static final RegistryObject<GuardianEyeBlock> GUARDIAN_EYE =
            BLOCKS.register(ShanheIds.GUARDIAN_EYE, GuardianEyeBlock::new);

    public static final RegistryObject<FormationHubBlock> FORMATION_HUB =
            BLOCKS.register(ShanheIds.FORMATION_HUB, FormationHubBlock::new);

    public static final RegistryObject<SpiritRootStoneBlock> SPIRIT_ROOT_STONE =
            BLOCKS.register(ShanheIds.SPIRIT_ROOT_STONE, SpiritRootStoneBlock::new);

    public static final RegistryObject<StarlightLensBlock> STARLIGHT_LENS =
            BLOCKS.register(ShanheIds.STARLIGHT_LENS, StarlightLensBlock::new);

    public static final RegistryObject<ObservatoryArmillaryBlock> OBSERVATORY_ARMILLARY =
            BLOCKS.register(ShanheIds.OBSERVATORY_ARMILLARY, ObservatoryArmillaryBlock::new);

    public static final RegistryObject<TalismanDeskBlock> TALISMAN_DESK =
            BLOCKS.register(ShanheIds.TALISMAN_DESK, TalismanDeskBlock::new);

    public static final RegistryObject<PuppetWorkbenchBlock> PUPPET_WORKBENCH =
            BLOCKS.register(ShanheIds.PUPPET_WORKBENCH, PuppetWorkbenchBlock::new);

    public static final RegistryObject<SpiritBeastNestBlock> SPIRIT_BEAST_NEST =
            BLOCKS.register(ShanheIds.SPIRIT_BEAST_NEST, SpiritBeastNestBlock::new);

    public static final RegistryObject<ScriptureShelfBlock> SCRIPTURE_SHELF =
            BLOCKS.register(ShanheIds.SCRIPTURE_SHELF, ScriptureShelfBlock::new);

    public static final RegistryObject<LightningPillarBlock> LIGHTNING_PILLAR =
            BLOCKS.register(ShanheIds.LIGHTNING_PILLAR, LightningPillarBlock::new);

    public static final RegistryObject<TeleportPadBlock> TELEPORT_PAD =
            BLOCKS.register(ShanheIds.TELEPORT_PAD, TeleportPadBlock::new);

    public static final RegistryObject<BuddingSpiritRockBlock> BUDDING_SPIRIT_ROCK =
            BLOCKS.register(ShanheIds.BUDDING_SPIRIT_ROCK, BuddingSpiritRockBlock::new);

    public static final RegistryObject<VeinCoreBlock> VEIN_CORE =
            BLOCKS.register(ShanheIds.VEIN_CORE, VeinCoreBlock::new);

    public static final RegistryObject<SpiritClusterBlock> SPIRIT_CLUSTER =
            BLOCKS.register(ShanheIds.SPIRIT_CLUSTER, SpiritClusterBlock::new);

    public static final RegistryObject<Block> SPIRIT_GOLD_ORE = BLOCKS.register(
            ShanheIds.SPIRIT_GOLD_ORE,
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.NETHER)
                    .requiresCorrectToolForDrops()
                    .strength(4.0f, 6.0f)
                    .sound(SoundType.NETHER_ORE))
    );

    public static final RegistryObject<Block> STAR_IRON_ORE = BLOCKS.register(
            ShanheIds.STAR_IRON_ORE,
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.DEEPSLATE)
                    .requiresCorrectToolForDrops()
                    .strength(4.5f, 6.0f)
                    .sound(SoundType.DEEPSLATE))
    );

    private ShanheBlocks() {}

    public static void register(IEventBus modBus) {
        BLOCKS.register(modBus);
    }
}
