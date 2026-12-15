package io.github.xize122.shanhe.platform.registry;

import io.github.xize122.shanhe.api.ShanheConstants;
import io.github.xize122.shanhe.api.ShanheIds;
import io.github.xize122.shanhe.content.blockentity.AlchemyFurnaceBlockEntity;
import io.github.xize122.shanhe.content.blockentity.ArtificialCrystallizerBlockEntity;
import io.github.xize122.shanhe.content.blockentity.DualReleasePedestalBlockEntity;
import io.github.xize122.shanhe.content.blockentity.FlowValveBlockEntity;
import io.github.xize122.shanhe.content.blockentity.ForgingFurnaceBlockEntity;
import io.github.xize122.shanhe.content.blockentity.FormationHubBlockEntity;
import io.github.xize122.shanhe.content.blockentity.GatheringEyeBlockEntity;
import io.github.xize122.shanhe.content.blockentity.GuardianEyeBlockEntity;
import io.github.xize122.shanhe.content.blockentity.HerbDryingRackBlockEntity;
import io.github.xize122.shanhe.content.blockentity.LightningPillarBlockEntity;
import io.github.xize122.shanhe.content.blockentity.ObservatoryArmillaryBlockEntity;
import io.github.xize122.shanhe.content.blockentity.PuppetWorkbenchBlockEntity;
import io.github.xize122.shanhe.content.blockentity.QiLampBlockEntity;
import io.github.xize122.shanhe.content.blockentity.QiPillarBlockEntity;
import io.github.xize122.shanhe.content.blockentity.ReleasePedestalBlockEntity;
import io.github.xize122.shanhe.content.blockentity.ScriptureShelfBlockEntity;
import io.github.xize122.shanhe.content.blockentity.SeedlingBasinBlockEntity;
import io.github.xize122.shanhe.content.blockentity.SmallFlagBlockEntity;
import io.github.xize122.shanhe.content.blockentity.SpiritBeastNestBlockEntity;
import io.github.xize122.shanhe.content.blockentity.StarlightLensBlockEntity;
import io.github.xize122.shanhe.content.blockentity.SwordRackBlockEntity;
import io.github.xize122.shanhe.content.blockentity.TalismanDeskBlockEntity;
import io.github.xize122.shanhe.content.blockentity.TeleportPadBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ShanheBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, ShanheConstants.MOD_ID);

    public static final RegistryObject<BlockEntityType<QiLampBlockEntity>> QI_LAMP =
            BLOCK_ENTITIES.register(
                    ShanheIds.QI_LAMP,
                    () -> BlockEntityType.Builder.of(QiLampBlockEntity::new, ShanheBlocks.QI_LAMP.get()).build(null)
            );

    public static final RegistryObject<BlockEntityType<SeedlingBasinBlockEntity>> SEEDLING_BASIN =
            BLOCK_ENTITIES.register(
                    ShanheIds.SEEDLING_BASIN,
                    () -> BlockEntityType.Builder.of(SeedlingBasinBlockEntity::new, ShanheBlocks.SEEDLING_BASIN.get()).build(null)
            );

    public static final RegistryObject<BlockEntityType<HerbDryingRackBlockEntity>> HERB_DRYING_RACK =
            BLOCK_ENTITIES.register(
                    ShanheIds.HERB_DRYING_RACK,
                    () -> BlockEntityType.Builder.of(HerbDryingRackBlockEntity::new, ShanheBlocks.HERB_DRYING_RACK.get()).build(null)
            );

    public static final RegistryObject<BlockEntityType<AlchemyFurnaceBlockEntity>> ALCHEMY_FURNACE =
            BLOCK_ENTITIES.register(
                    ShanheIds.ALCHEMY_FURNACE,
                    () -> BlockEntityType.Builder.of(AlchemyFurnaceBlockEntity::new, ShanheBlocks.ALCHEMY_FURNACE.get()).build(null)
            );

    public static final RegistryObject<BlockEntityType<SmallFlagBlockEntity>> SMALL_FLAG =
            BLOCK_ENTITIES.register(
                    ShanheIds.SMALL_FLAG,
                    () -> BlockEntityType.Builder.of(
                            SmallFlagBlockEntity::new,
                            ShanheBlocks.SMALL_FLAG.get(),
                            ShanheBlocks.SPIRIT_FLAG.get(),
                            ShanheBlocks.TREASURE_FLAG.get()
                    ).build(null)
            );

    public static final RegistryObject<BlockEntityType<GatheringEyeBlockEntity>> GATHERING_EYE =
            BLOCK_ENTITIES.register(
                    ShanheIds.GATHERING_EYE,
                    () -> BlockEntityType.Builder.of(GatheringEyeBlockEntity::new, ShanheBlocks.GATHERING_EYE.get()).build(null)
            );

    public static final RegistryObject<BlockEntityType<ForgingFurnaceBlockEntity>> FORGING_FURNACE =
            BLOCK_ENTITIES.register(
                    ShanheIds.FORGING_FURNACE,
                    () -> BlockEntityType.Builder.of(ForgingFurnaceBlockEntity::new, ShanheBlocks.FORGING_FURNACE.get()).build(null)
            );

    public static final RegistryObject<BlockEntityType<ReleasePedestalBlockEntity>> RELEASE_PEDESTAL_SINGLE =
            BLOCK_ENTITIES.register(
                    ShanheIds.RELEASE_PEDESTAL_SINGLE,
                    () -> BlockEntityType.Builder.of(ReleasePedestalBlockEntity::new, ShanheBlocks.RELEASE_PEDESTAL_SINGLE.get()).build(null)
            );

    public static final RegistryObject<BlockEntityType<SwordRackBlockEntity>> SWORD_RACK =
            BLOCK_ENTITIES.register(
                    ShanheIds.SWORD_RACK,
                    () -> BlockEntityType.Builder.of(SwordRackBlockEntity::new, ShanheBlocks.SWORD_RACK.get()).build(null)
            );

    public static final RegistryObject<BlockEntityType<QiPillarBlockEntity>> QI_PILLAR =
            BLOCK_ENTITIES.register(
                    ShanheIds.QI_PILLAR,
                    () -> BlockEntityType.Builder.of(QiPillarBlockEntity::new, ShanheBlocks.QI_PILLAR.get()).build(null)
            );

    public static final RegistryObject<BlockEntityType<DualReleasePedestalBlockEntity>> RELEASE_PEDESTAL_DOUBLE =
            BLOCK_ENTITIES.register(
                    ShanheIds.RELEASE_PEDESTAL_DOUBLE,
                    () -> BlockEntityType.Builder.of(DualReleasePedestalBlockEntity::new, ShanheBlocks.RELEASE_PEDESTAL_DOUBLE.get()).build(null)
            );

    public static final RegistryObject<BlockEntityType<FlowValveBlockEntity>> FLOW_VALVE =
            BLOCK_ENTITIES.register(
                    ShanheIds.FLOW_VALVE,
                    () -> BlockEntityType.Builder.of(FlowValveBlockEntity::new, ShanheBlocks.FLOW_VALVE.get()).build(null)
            );

    public static final RegistryObject<BlockEntityType<ArtificialCrystallizerBlockEntity>> ARTIFICIAL_CRYSTALLIZER =
            BLOCK_ENTITIES.register(
                    ShanheIds.ARTIFICIAL_CRYSTALLIZER,
                    () -> BlockEntityType.Builder.of(ArtificialCrystallizerBlockEntity::new, ShanheBlocks.ARTIFICIAL_CRYSTALLIZER.get()).build(null)
            );

    public static final RegistryObject<BlockEntityType<GuardianEyeBlockEntity>> GUARDIAN_EYE =
            BLOCK_ENTITIES.register(
                    ShanheIds.GUARDIAN_EYE,
                    () -> BlockEntityType.Builder.of(GuardianEyeBlockEntity::new, ShanheBlocks.GUARDIAN_EYE.get()).build(null)
            );

    public static final RegistryObject<BlockEntityType<FormationHubBlockEntity>> FORMATION_HUB =
            BLOCK_ENTITIES.register(
                    ShanheIds.FORMATION_HUB,
                    () -> BlockEntityType.Builder.of(FormationHubBlockEntity::new, ShanheBlocks.FORMATION_HUB.get()).build(null)
            );

    public static final RegistryObject<BlockEntityType<StarlightLensBlockEntity>> STARLIGHT_LENS =
            BLOCK_ENTITIES.register(
                    ShanheIds.STARLIGHT_LENS,
                    () -> BlockEntityType.Builder.of(StarlightLensBlockEntity::new, ShanheBlocks.STARLIGHT_LENS.get()).build(null)
            );

    public static final RegistryObject<BlockEntityType<ObservatoryArmillaryBlockEntity>> OBSERVATORY_ARMILLARY =
            BLOCK_ENTITIES.register(
                    ShanheIds.OBSERVATORY_ARMILLARY,
                    () -> BlockEntityType.Builder.of(ObservatoryArmillaryBlockEntity::new, ShanheBlocks.OBSERVATORY_ARMILLARY.get()).build(null)
            );

    public static final RegistryObject<BlockEntityType<TalismanDeskBlockEntity>> TALISMAN_DESK =
            BLOCK_ENTITIES.register(
                    ShanheIds.TALISMAN_DESK,
                    () -> BlockEntityType.Builder.of(TalismanDeskBlockEntity::new, ShanheBlocks.TALISMAN_DESK.get()).build(null)
            );

    public static final RegistryObject<BlockEntityType<PuppetWorkbenchBlockEntity>> PUPPET_WORKBENCH =
            BLOCK_ENTITIES.register(
                    ShanheIds.PUPPET_WORKBENCH,
                    () -> BlockEntityType.Builder.of(PuppetWorkbenchBlockEntity::new, ShanheBlocks.PUPPET_WORKBENCH.get()).build(null)
            );

    public static final RegistryObject<BlockEntityType<SpiritBeastNestBlockEntity>> SPIRIT_BEAST_NEST =
            BLOCK_ENTITIES.register(
                    ShanheIds.SPIRIT_BEAST_NEST,
                    () -> BlockEntityType.Builder.of(SpiritBeastNestBlockEntity::new, ShanheBlocks.SPIRIT_BEAST_NEST.get()).build(null)
            );

    public static final RegistryObject<BlockEntityType<ScriptureShelfBlockEntity>> SCRIPTURE_SHELF =
            BLOCK_ENTITIES.register(
                    ShanheIds.SCRIPTURE_SHELF,
                    () -> BlockEntityType.Builder.of(ScriptureShelfBlockEntity::new, ShanheBlocks.SCRIPTURE_SHELF.get()).build(null)
            );

    public static final RegistryObject<BlockEntityType<LightningPillarBlockEntity>> LIGHTNING_PILLAR =
            BLOCK_ENTITIES.register(
                    ShanheIds.LIGHTNING_PILLAR,
                    () -> BlockEntityType.Builder.of(LightningPillarBlockEntity::new, ShanheBlocks.LIGHTNING_PILLAR.get()).build(null)
            );

    public static final RegistryObject<BlockEntityType<TeleportPadBlockEntity>> TELEPORT_PAD =
            BLOCK_ENTITIES.register(
                    ShanheIds.TELEPORT_PAD,
                    () -> BlockEntityType.Builder.of(TeleportPadBlockEntity::new, ShanheBlocks.TELEPORT_PAD.get()).build(null)
            );

    private ShanheBlockEntities() {}

    public static void register(IEventBus modBus) {
        BLOCK_ENTITIES.register(modBus);
    }
}
