package io.github.xize122.shanhe.platform.registry;

import io.github.xize122.shanhe.api.ShanheConstants;
import io.github.xize122.shanhe.api.ShanheIds;
import io.github.xize122.shanhe.content.item.BlankJadeSlipItem;
import io.github.xize122.shanhe.content.item.CrudeCoreEmbryoItem;
import io.github.xize122.shanhe.content.item.FormationDiskItem;
import io.github.xize122.shanhe.content.item.FreshHerbItem;
import io.github.xize122.shanhe.content.item.HotIronSwordBlankItem;
import io.github.xize122.shanhe.content.item.LowSpiritStoneItem;
import io.github.xize122.shanhe.content.item.NuanxiPowderItem;
import io.github.xize122.shanhe.content.item.PlainIronSwordItem;
import io.github.xize122.shanhe.content.item.PracticeTalismanItem;
import io.github.xize122.shanhe.content.item.QiLampBlockItem;
import io.github.xize122.shanhe.content.item.QiProbeNeedleItem;
import io.github.xize122.shanhe.content.item.SpiritPillItem;
import io.github.xize122.shanhe.rules.herb.HerbType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemNameBlockItem;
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

    public static final RegistryObject<Item> SEEDLING_BASIN = ITEMS.register(
            ShanheIds.SEEDLING_BASIN,
            () -> new BlockItem(ShanheBlocks.SEEDLING_BASIN.get(), new Item.Properties().stacksTo(16))
    );

    public static final RegistryObject<Item> HERB_DRYING_RACK = ITEMS.register(
            ShanheIds.HERB_DRYING_RACK,
            () -> new BlockItem(ShanheBlocks.HERB_DRYING_RACK.get(), new Item.Properties().stacksTo(16))
    );

    public static final RegistryObject<Item> SPIRIT_FARMLAND = ITEMS.register(
            ShanheIds.SPIRIT_FARMLAND,
            () -> new BlockItem(ShanheBlocks.SPIRIT_FARMLAND.get(), new Item.Properties().stacksTo(64))
    );

    public static final RegistryObject<Item> XISUI_HERB_SEEDS = ITEMS.register(
            ShanheIds.XISUI_HERB_SEEDS,
            () -> new ItemNameBlockItem(ShanheBlocks.XISUI_HERB_CROP.get(), new Item.Properties())
    );

    public static final RegistryObject<Item> NINGLU_FLOWER_SEEDS = ITEMS.register(
            ShanheIds.NINGLU_FLOWER_SEEDS,
            () -> new ItemNameBlockItem(ShanheBlocks.NINGLU_FLOWER_CROP.get(), new Item.Properties())
    );

    public static final RegistryObject<Item> SPIRIT_GRAIN_SEEDS = ITEMS.register(
            ShanheIds.SPIRIT_GRAIN_SEEDS,
            () -> new ItemNameBlockItem(ShanheBlocks.SPIRIT_GRAIN_CROP.get(), new Item.Properties())
    );

    public static final RegistryObject<Item> FRESH_XISUI_HERB = ITEMS.register(
            ShanheIds.FRESH_XISUI_HERB,
            () -> new FreshHerbItem(HerbType.XISUI_HERB, new Item.Properties().stacksTo(16))
    );

    public static final RegistryObject<Item> FRESH_NINGLU_FLOWER = ITEMS.register(
            ShanheIds.FRESH_NINGLU_FLOWER,
            () -> new FreshHerbItem(HerbType.NINGLU_FLOWER, new Item.Properties().stacksTo(16))
    );

    public static final RegistryObject<Item> DRIED_XISUI_HERB = ITEMS.register(
            ShanheIds.DRIED_XISUI_HERB,
            () -> new Item(new Item.Properties())
    );

    public static final RegistryObject<Item> DRIED_NINGLU_FLOWER = ITEMS.register(
            ShanheIds.DRIED_NINGLU_FLOWER,
            () -> new Item(new Item.Properties())
    );

    public static final RegistryObject<Item> SPIRIT_GRAIN = ITEMS.register(
            ShanheIds.SPIRIT_GRAIN,
            () -> new Item(new Item.Properties())
    );

    public static final RegistryObject<Item> WITHERED_HERB_DREGS = ITEMS.register(
            ShanheIds.WITHERED_HERB_DREGS,
            () -> new Item(new Item.Properties())
    );

    public static final RegistryObject<Item> COPPER_SHEET = ITEMS.register(
            ShanheIds.COPPER_SHEET,
            () -> new Item(new Item.Properties())
    );

    public static final RegistryObject<Item> ALCHEMY_FURNACE = ITEMS.register(
            ShanheIds.ALCHEMY_FURNACE,
            () -> new BlockItem(ShanheBlocks.ALCHEMY_FURNACE.get(), new Item.Properties().stacksTo(1))
    );

    public static final RegistryObject<Item> NUANXI_POWDER = ITEMS.register(
            ShanheIds.NUANXI_POWDER,
            () -> new NuanxiPowderItem(new Item.Properties().stacksTo(16))
    );

    public static final RegistryObject<Item> WASTE_PILL_DREGS = ITEMS.register(
            ShanheIds.WASTE_PILL_DREGS,
            () -> new Item(new Item.Properties())
    );

    public static final RegistryObject<Item> INTERRUPTED_EMBRYO = ITEMS.register(
            ShanheIds.INTERRUPTED_EMBRYO,
            () -> new Item(new Item.Properties())
    );

    public static final RegistryObject<Item> NATURAL_CRYSTAL_SHARD = ITEMS.register(
            ShanheIds.NATURAL_CRYSTAL_SHARD,
            () -> new Item(new Item.Properties())
    );

    public static final RegistryObject<Item> INERT_CRYSTAL_CORE = ITEMS.register(
            ShanheIds.INERT_CRYSTAL_CORE,
            () -> new Item(new Item.Properties())
    );

    public static final RegistryObject<Item> BASIC_SPIRIT_INK = ITEMS.register(
            ShanheIds.BASIC_SPIRIT_INK,
            () -> new Item(new Item.Properties())
    );

    public static final RegistryObject<Item> ENGRAVED_STONE_SLAB = ITEMS.register(
            ShanheIds.ENGRAVED_STONE_SLAB,
            () -> new Item(new Item.Properties())
    );

    public static final RegistryObject<Item> SPIRIT_PAPER = ITEMS.register(
            ShanheIds.SPIRIT_PAPER,
            () -> new Item(new Item.Properties())
    );

    public static final RegistryObject<Item> BASIC_FORMATION_RUNE = ITEMS.register(
            ShanheIds.BASIC_FORMATION_RUNE,
            () -> new Item(new Item.Properties().stacksTo(16))
    );

    public static final RegistryObject<Item> FORMATION_DISK = ITEMS.register(
            ShanheIds.FORMATION_DISK,
            () -> new FormationDiskItem(new Item.Properties().stacksTo(1))
    );

    public static final RegistryObject<Item> RAW_SPIRIT_COPPER_BILLET = ITEMS.register(
            ShanheIds.RAW_SPIRIT_COPPER_BILLET,
            () -> new Item(new Item.Properties())
    );

    public static final RegistryObject<Item> SPIRIT_COPPER_INGOT = ITEMS.register(
            ShanheIds.SPIRIT_COPPER_INGOT,
            () -> new Item(new Item.Properties())
    );

    public static final RegistryObject<Item> SMALL_FLAG = ITEMS.register(
            ShanheIds.SMALL_FLAG,
            () -> new BlockItem(ShanheBlocks.SMALL_FLAG.get(), new Item.Properties().stacksTo(16))
    );

    public static final RegistryObject<Item> GATHERING_EYE = ITEMS.register(
            ShanheIds.GATHERING_EYE,
            () -> new BlockItem(ShanheBlocks.GATHERING_EYE.get(), new Item.Properties().stacksTo(16))
    );

    public static final RegistryObject<Item> FORGING_FURNACE = ITEMS.register(
            ShanheIds.FORGING_FURNACE,
            () -> new BlockItem(ShanheBlocks.FORGING_FURNACE.get(), new Item.Properties().stacksTo(1))
    );

    public static final RegistryObject<Item> SPIRIT_ORE = ITEMS.register(
            ShanheIds.SPIRIT_ORE,
            () -> new BlockItem(ShanheBlocks.SPIRIT_ORE.get(), new Item.Properties())
    );

    public static final RegistryObject<Item> DEEPSLATE_SPIRIT_ORE = ITEMS.register(
            ShanheIds.DEEPSLATE_SPIRIT_ORE,
            () -> new BlockItem(ShanheBlocks.DEEPSLATE_SPIRIT_ORE.get(), new Item.Properties())
    );

    public static final RegistryObject<Item> HOT_IRON_SWORD_BLANK = ITEMS.register(
            ShanheIds.HOT_IRON_SWORD_BLANK,
            () -> new HotIronSwordBlankItem(new Item.Properties().stacksTo(1))
    );

    public static final RegistryObject<Item> PLAIN_IRON_SWORD = ITEMS.register(
            ShanheIds.PLAIN_IRON_SWORD,
            () -> new PlainIronSwordItem(new Item.Properties().stacksTo(1))
    );

    public static final RegistryObject<Item> REFRACTORY_BRICK = ITEMS.register(
            ShanheIds.REFRACTORY_BRICK,
            () -> new BlockItem(ShanheBlocks.REFRACTORY_BRICK.get(), new Item.Properties())
    );

    public static final RegistryObject<Item> SPIRIT_FLUE = ITEMS.register(
            ShanheIds.SPIRIT_FLUE,
            () -> new BlockItem(ShanheBlocks.SPIRIT_FLUE.get(), new Item.Properties())
    );

    public static final RegistryObject<Item> STONE_PEDESTAL_BASE = ITEMS.register(
            ShanheIds.STONE_PEDESTAL_BASE,
            () -> new BlockItem(ShanheBlocks.STONE_PEDESTAL_BASE.get(), new Item.Properties())
    );

    public static final RegistryObject<Item> COPPER_HEAT_BOOT = ITEMS.register(
            ShanheIds.COPPER_HEAT_BOOT,
            () -> new BlockItem(ShanheBlocks.COPPER_HEAT_BOOT.get(), new Item.Properties().stacksTo(16))
    );

    public static final RegistryObject<Item> RELEASE_PEDESTAL_SINGLE = ITEMS.register(
            ShanheIds.RELEASE_PEDESTAL_SINGLE,
            () -> new BlockItem(ShanheBlocks.RELEASE_PEDESTAL_SINGLE.get(), new Item.Properties().stacksTo(16))
    );

    public static final RegistryObject<Item> SPIRIT_SPRING_STONE = ITEMS.register(
            ShanheIds.SPIRIT_SPRING_STONE,
            () -> new BlockItem(ShanheBlocks.SPIRIT_SPRING_STONE.get(), new Item.Properties().stacksTo(16))
    );

    public static final RegistryObject<Item> LOW_SPIRIT_STONE = ITEMS.register(
            ShanheIds.LOW_SPIRIT_STONE,
            () -> new LowSpiritStoneItem(new Item.Properties().stacksTo(64))
    );

    public static final RegistryObject<Item> SPIRIT_SPRING_WATER_BOTTLE = ITEMS.register(
            ShanheIds.SPIRIT_SPRING_WATER_BOTTLE,
            () -> new Item(new Item.Properties().stacksTo(16))
    );

    public static final RegistryObject<Item> HUILING_POWDER = ITEMS.register(
            ShanheIds.HUILING_POWDER,
            () -> new SpiritPillItem(new Item.Properties().stacksTo(16), ShanheConstants.HUILING_POWDER_QI_GAIN, ShanheIds.HUILING_POWDER)
    );

    public static final RegistryObject<Item> FOUNDATION_AUX_PILL = ITEMS.register(
            ShanheIds.FOUNDATION_AUX_PILL,
            () -> new SpiritPillItem(new Item.Properties().stacksTo(16), ShanheConstants.FOUNDATION_AUX_PILL_QI_GAIN, ShanheIds.FOUNDATION_AUX_PILL)
    );

    public static final RegistryObject<Item> SWORD_RACK = ITEMS.register(
            ShanheIds.SWORD_RACK,
            () -> new BlockItem(ShanheBlocks.SWORD_RACK.get(), new Item.Properties().stacksTo(16))
    );

    public static final RegistryObject<Item> BLANK_JADE_SLIP = ITEMS.register(
            ShanheIds.BLANK_JADE_SLIP,
            () -> new BlankJadeSlipItem(new Item.Properties().stacksTo(16))
    );

    public static final RegistryObject<Item> CRUDE_CORE_EMBRYO = ITEMS.register(
            ShanheIds.CRUDE_CORE_EMBRYO,
            () -> new CrudeCoreEmbryoItem(new Item.Properties().stacksTo(1))
    );

    public static final RegistryObject<Item> QI_PILLAR = ITEMS.register(
            ShanheIds.QI_PILLAR,
            () -> new BlockItem(ShanheBlocks.QI_PILLAR.get(), new Item.Properties().stacksTo(16))
    );

    public static final RegistryObject<Item> RELEASE_PEDESTAL_DOUBLE = ITEMS.register(
            ShanheIds.RELEASE_PEDESTAL_DOUBLE,
            () -> new BlockItem(ShanheBlocks.RELEASE_PEDESTAL_DOUBLE.get(), new Item.Properties().stacksTo(16))
    );

    public static final RegistryObject<Item> FLOW_VALVE = ITEMS.register(
            ShanheIds.FLOW_VALVE,
            () -> new BlockItem(ShanheBlocks.FLOW_VALVE.get(), new Item.Properties().stacksTo(16))
    );

    public static final RegistryObject<Item> VEIN_TAP_STONE = ITEMS.register(
            ShanheIds.VEIN_TAP_STONE,
            () -> new BlockItem(ShanheBlocks.VEIN_TAP_STONE.get(), new Item.Properties().stacksTo(16))
    );

    public static final RegistryObject<Item> QI_PROBE_NEEDLE = ITEMS.register(
            ShanheIds.QI_PROBE_NEEDLE,
            () -> new QiProbeNeedleItem(new Item.Properties().stacksTo(1))
    );

    public static final RegistryObject<Item> ARTIFICIAL_CRYSTALLIZER = ITEMS.register(
            ShanheIds.ARTIFICIAL_CRYSTALLIZER,
            () -> new BlockItem(ShanheBlocks.ARTIFICIAL_CRYSTALLIZER.get(), new Item.Properties().stacksTo(16))
    );

    public static final RegistryObject<Item> SPIRIT_GOLD_INGOT = ITEMS.register(
            ShanheIds.SPIRIT_GOLD_INGOT,
            () -> new Item(new Item.Properties())
    );

    public static final RegistryObject<Item> STAR_IRON_INGOT = ITEMS.register(
            ShanheIds.STAR_IRON_INGOT,
            () -> new Item(new Item.Properties())
    );

    public static final RegistryObject<Item> SPIRIT_GOLD_BASE = ITEMS.register(
            ShanheIds.SPIRIT_GOLD_BASE,
            () -> new BlockItem(ShanheBlocks.SPIRIT_GOLD_BASE.get(), new Item.Properties())
    );

    public static final RegistryObject<Item> SPIRIT_COPPER_WIRE = ITEMS.register(
            ShanheIds.SPIRIT_COPPER_WIRE,
            () -> new BlockItem(ShanheBlocks.SPIRIT_COPPER_WIRE.get(), new Item.Properties())
    );

    public static final RegistryObject<Item> FORGING_ANVIL = ITEMS.register(
            ShanheIds.FORGING_ANVIL,
            () -> new BlockItem(ShanheBlocks.FORGING_ANVIL.get(), new Item.Properties().stacksTo(16))
    );

    public static final RegistryObject<Item> SPRING_QUENCH_TROUGH = ITEMS.register(
            ShanheIds.SPRING_QUENCH_TROUGH,
            () -> new BlockItem(ShanheBlocks.SPRING_QUENCH_TROUGH.get(), new Item.Properties().stacksTo(16))
    );

    public static final RegistryObject<Item> NINGYING_DEW = ITEMS.register(
            ShanheIds.NINGYING_DEW,
            () -> new SpiritPillItem(new Item.Properties().stacksTo(16), 48, ShanheIds.NINGYING_DEW)
    );

    public static final RegistryObject<Item> QUENCH_BODY_ELIXIR = ITEMS.register(
            ShanheIds.QUENCH_BODY_ELIXIR,
            () -> new SpiritPillItem(new Item.Properties().stacksTo(16), 40, ShanheIds.QUENCH_BODY_ELIXIR)
    );

    public static final RegistryObject<Item> RAW_SPIRIT_GOLD_ORE = ITEMS.register(
            ShanheIds.RAW_SPIRIT_GOLD_ORE,
            () -> new Item(new Item.Properties())
    );

    public static final RegistryObject<Item> RAW_STAR_IRON_ORE = ITEMS.register(
            ShanheIds.RAW_STAR_IRON_ORE,
            () -> new Item(new Item.Properties())
    );

    public static final RegistryObject<Item> SPIRIT_FLAG = ITEMS.register(
            ShanheIds.SPIRIT_FLAG,
            () -> new BlockItem(ShanheBlocks.SPIRIT_FLAG.get(), new Item.Properties().stacksTo(16))
    );

    public static final RegistryObject<Item> TREASURE_FLAG = ITEMS.register(
            ShanheIds.TREASURE_FLAG,
            () -> new BlockItem(ShanheBlocks.TREASURE_FLAG.get(), new Item.Properties().stacksTo(16))
    );

    public static final RegistryObject<Item> GUARDIAN_EYE = ITEMS.register(
            ShanheIds.GUARDIAN_EYE,
            () -> new BlockItem(ShanheBlocks.GUARDIAN_EYE.get(), new Item.Properties().stacksTo(1))
    );

    public static final RegistryObject<Item> FORMATION_HUB = ITEMS.register(
            ShanheIds.FORMATION_HUB,
            () -> new BlockItem(ShanheBlocks.FORMATION_HUB.get(), new Item.Properties().stacksTo(1))
    );

    public static final RegistryObject<Item> SPIRIT_ROOT_STONE = ITEMS.register(
            ShanheIds.SPIRIT_ROOT_STONE,
            () -> new BlockItem(ShanheBlocks.SPIRIT_ROOT_STONE.get(), new Item.Properties().stacksTo(16))
    );

    public static final RegistryObject<Item> SPIRIT_CHARCOAL = ITEMS.register(
            ShanheIds.SPIRIT_CHARCOAL,
            () -> new Item(new Item.Properties())
    );

    public static final RegistryObject<Item> STARLIGHT_LENS = ITEMS.register(
            ShanheIds.STARLIGHT_LENS,
            () -> new BlockItem(ShanheBlocks.STARLIGHT_LENS.get(), new Item.Properties().stacksTo(16))
    );

    public static final RegistryObject<Item> OBSERVATORY_ARMILLARY = ITEMS.register(
            ShanheIds.OBSERVATORY_ARMILLARY,
            () -> new BlockItem(ShanheBlocks.OBSERVATORY_ARMILLARY.get(), new Item.Properties().stacksTo(16))
    );

    public static final RegistryObject<Item> TALISMAN_DESK = ITEMS.register(
            ShanheIds.TALISMAN_DESK,
            () -> new BlockItem(ShanheBlocks.TALISMAN_DESK.get(), new Item.Properties().stacksTo(16))
    );

    public static final RegistryObject<Item> PUPPET_WORKBENCH = ITEMS.register(
            ShanheIds.PUPPET_WORKBENCH,
            () -> new BlockItem(ShanheBlocks.PUPPET_WORKBENCH.get(), new Item.Properties().stacksTo(16))
    );

    public static final RegistryObject<Item> SPIRIT_BEAST_NEST = ITEMS.register(
            ShanheIds.SPIRIT_BEAST_NEST,
            () -> new BlockItem(ShanheBlocks.SPIRIT_BEAST_NEST.get(), new Item.Properties().stacksTo(16))
    );

    public static final RegistryObject<Item> SCRIPTURE_SHELF = ITEMS.register(
            ShanheIds.SCRIPTURE_SHELF,
            () -> new BlockItem(ShanheBlocks.SCRIPTURE_SHELF.get(), new Item.Properties().stacksTo(16))
    );

    public static final RegistryObject<Item> LIGHTNING_PILLAR = ITEMS.register(
            ShanheIds.LIGHTNING_PILLAR,
            () -> new BlockItem(ShanheBlocks.LIGHTNING_PILLAR.get(), new Item.Properties().stacksTo(16))
    );

    public static final RegistryObject<Item> TELEPORT_PAD = ITEMS.register(
            ShanheIds.TELEPORT_PAD,
            () -> new BlockItem(ShanheBlocks.TELEPORT_PAD.get(), new Item.Properties().stacksTo(16))
    );

    public static final RegistryObject<Item> BUDDING_SPIRIT_ROCK = ITEMS.register(
            ShanheIds.BUDDING_SPIRIT_ROCK,
            () -> new BlockItem(ShanheBlocks.BUDDING_SPIRIT_ROCK.get(), new Item.Properties())
    );

    public static final RegistryObject<Item> VEIN_CORE = ITEMS.register(
            ShanheIds.VEIN_CORE,
            () -> new BlockItem(ShanheBlocks.VEIN_CORE.get(), new Item.Properties())
    );

    public static final RegistryObject<Item> SPIRIT_CLUSTER = ITEMS.register(
            ShanheIds.SPIRIT_CLUSTER,
            () -> new BlockItem(ShanheBlocks.SPIRIT_CLUSTER.get(), new Item.Properties())
    );

    public static final RegistryObject<Item> COARSE_SPIRIT_INK = ITEMS.register(
            ShanheIds.COARSE_SPIRIT_INK,
            () -> new Item(new Item.Properties())
    );

    public static final RegistryObject<Item> PRACTICE_TALISMAN = ITEMS.register(
            ShanheIds.PRACTICE_TALISMAN,
            () -> new PracticeTalismanItem(new Item.Properties().stacksTo(16))
    );

    public static final RegistryObject<Item> COPPER_LAMP_CUP = ITEMS.register(
            ShanheIds.COPPER_LAMP_CUP,
            () -> new Item(new Item.Properties())
    );

    public static final RegistryObject<Item> FROST_JADE_CHIP = ITEMS.register(
            ShanheIds.FROST_JADE_CHIP,
            () -> new Item(new Item.Properties())
    );

    public static final RegistryObject<Item> TWIN_TONE_BELL = ITEMS.register(
            ShanheIds.TWIN_TONE_BELL,
            () -> new Item(new Item.Properties().stacksTo(16))
    );

    public static final RegistryObject<Item> GRAIN_CAKE = ITEMS.register(
            ShanheIds.GRAIN_CAKE,
            () -> new Item(new Item.Properties())
    );

    public static final RegistryObject<Item> BEAST_REPELLENT_INCENSE = ITEMS.register(
            ShanheIds.BEAST_REPELLENT_INCENSE,
            () -> new Item(new Item.Properties().stacksTo(16))
    );

    public static final RegistryObject<Item> PLAIN_WOOD_POUCH = ITEMS.register(
            ShanheIds.PLAIN_WOOD_POUCH,
            () -> new Item(new Item.Properties().stacksTo(1))
    );

    public static final RegistryObject<Item> SPIRIT_GOLD_ORE = ITEMS.register(
            ShanheIds.SPIRIT_GOLD_ORE,
            () -> new BlockItem(ShanheBlocks.SPIRIT_GOLD_ORE.get(), new Item.Properties())
    );

    public static final RegistryObject<Item> STAR_IRON_ORE = ITEMS.register(
            ShanheIds.STAR_IRON_ORE,
            () -> new BlockItem(ShanheBlocks.STAR_IRON_ORE.get(), new Item.Properties())
    );

    private ShanheItems() {}

    public static void register(IEventBus modBus) {
        ITEMS.register(modBus);
    }
}
