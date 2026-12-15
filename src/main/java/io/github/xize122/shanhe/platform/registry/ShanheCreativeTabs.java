package io.github.xize122.shanhe.platform.registry;

import io.github.xize122.shanhe.api.ShanheConstants;
import io.github.xize122.shanhe.content.item.LowSpiritStoneItem;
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
                output.accept(ShanheItems.SEEDLING_BASIN.get());
                output.accept(ShanheItems.HERB_DRYING_RACK.get());
                output.accept(ShanheItems.SPIRIT_FARMLAND.get());
                output.accept(ShanheItems.XISUI_HERB_SEEDS.get());
                output.accept(ShanheItems.NINGLU_FLOWER_SEEDS.get());
                output.accept(ShanheItems.SPIRIT_GRAIN_SEEDS.get());
                output.accept(ShanheItems.FRESH_XISUI_HERB.get());
                output.accept(ShanheItems.FRESH_NINGLU_FLOWER.get());
                output.accept(ShanheItems.DRIED_XISUI_HERB.get());
                output.accept(ShanheItems.DRIED_NINGLU_FLOWER.get());
                output.accept(ShanheItems.SPIRIT_GRAIN.get());
                output.accept(ShanheItems.WITHERED_HERB_DREGS.get());
                output.accept(ShanheItems.COPPER_SHEET.get());
                output.accept(ShanheItems.ALCHEMY_FURNACE.get());
                output.accept(ShanheItems.NUANXI_POWDER.get());
                output.accept(ShanheItems.WASTE_PILL_DREGS.get());
                output.accept(ShanheItems.INTERRUPTED_EMBRYO.get());
                output.accept(ShanheItems.NATURAL_CRYSTAL_SHARD.get());
                output.accept(ShanheItems.INERT_CRYSTAL_CORE.get());
                output.accept(ShanheItems.BASIC_SPIRIT_INK.get());
                output.accept(ShanheItems.ENGRAVED_STONE_SLAB.get());
                output.accept(ShanheItems.SPIRIT_PAPER.get());
                output.accept(ShanheItems.BASIC_FORMATION_RUNE.get());
                output.accept(ShanheItems.FORMATION_DISK.get());
                output.accept(ShanheItems.RAW_SPIRIT_COPPER_BILLET.get());
                output.accept(ShanheItems.SPIRIT_COPPER_INGOT.get());
                output.accept(ShanheItems.SMALL_FLAG.get());
                output.accept(ShanheItems.GATHERING_EYE.get());
                output.accept(ShanheItems.FORGING_FURNACE.get());
                output.accept(ShanheItems.SPIRIT_ORE.get());
                output.accept(ShanheItems.DEEPSLATE_SPIRIT_ORE.get());
                output.accept(ShanheItems.HOT_IRON_SWORD_BLANK.get());
                output.accept(ShanheItems.PLAIN_IRON_SWORD.get());
                output.accept(ShanheItems.REFRACTORY_BRICK.get());
                output.accept(ShanheItems.SPIRIT_FLUE.get());
                output.accept(ShanheItems.STONE_PEDESTAL_BASE.get());
                output.accept(ShanheItems.COPPER_HEAT_BOOT.get());
                output.accept(ShanheItems.RELEASE_PEDESTAL_SINGLE.get());
                output.accept(ShanheItems.SPIRIT_SPRING_STONE.get());
                output.accept(new ItemStack(ShanheItems.LOW_SPIRIT_STONE.get()));
                output.accept(LowSpiritStoneItem.createWithQi(ShanheItems.LOW_SPIRIT_STONE.get(), ShanheConstants.SPIRIT_STONE_CAPACITY));
                output.accept(ShanheItems.SPIRIT_SPRING_WATER_BOTTLE.get());
                output.accept(ShanheItems.HUILING_POWDER.get());
                output.accept(ShanheItems.FOUNDATION_AUX_PILL.get());
                output.accept(ShanheItems.SWORD_RACK.get());
                output.accept(ShanheItems.BLANK_JADE_SLIP.get());
                output.accept(ShanheItems.CRUDE_CORE_EMBRYO.get());
                output.accept(ShanheItems.QI_PILLAR.get());
                output.accept(ShanheItems.RELEASE_PEDESTAL_DOUBLE.get());
                output.accept(ShanheItems.FLOW_VALVE.get());
                output.accept(ShanheItems.VEIN_TAP_STONE.get());
                output.accept(ShanheItems.QI_PROBE_NEEDLE.get());
                output.accept(ShanheItems.ARTIFICIAL_CRYSTALLIZER.get());
                output.accept(ShanheItems.SPIRIT_GOLD_INGOT.get());
                output.accept(ShanheItems.STAR_IRON_INGOT.get());
                output.accept(ShanheItems.SPIRIT_GOLD_BASE.get());
                output.accept(ShanheItems.SPIRIT_COPPER_WIRE.get());
                output.accept(ShanheItems.FORGING_ANVIL.get());
                output.accept(ShanheItems.SPRING_QUENCH_TROUGH.get());
                output.accept(ShanheItems.NINGYING_DEW.get());
                output.accept(ShanheItems.QUENCH_BODY_ELIXIR.get());
                output.accept(ShanheItems.RAW_SPIRIT_GOLD_ORE.get());
                output.accept(ShanheItems.RAW_STAR_IRON_ORE.get());
                output.accept(ShanheItems.SPIRIT_FLAG.get());
                output.accept(ShanheItems.TREASURE_FLAG.get());
                output.accept(ShanheItems.GUARDIAN_EYE.get());
                output.accept(ShanheItems.FORMATION_HUB.get());
                output.accept(ShanheItems.SPIRIT_ROOT_STONE.get());
                output.accept(ShanheItems.SPIRIT_CHARCOAL.get());
                output.accept(ShanheItems.STARLIGHT_LENS.get());
                output.accept(ShanheItems.OBSERVATORY_ARMILLARY.get());
                output.accept(ShanheItems.TALISMAN_DESK.get());
                output.accept(ShanheItems.PUPPET_WORKBENCH.get());
                output.accept(ShanheItems.SPIRIT_BEAST_NEST.get());
                output.accept(ShanheItems.SCRIPTURE_SHELF.get());
                output.accept(ShanheItems.LIGHTNING_PILLAR.get());
                output.accept(ShanheItems.TELEPORT_PAD.get());
                output.accept(ShanheItems.BUDDING_SPIRIT_ROCK.get());
                output.accept(ShanheItems.VEIN_CORE.get());
                output.accept(ShanheItems.SPIRIT_CLUSTER.get());
                output.accept(ShanheItems.COARSE_SPIRIT_INK.get());
                output.accept(ShanheItems.PRACTICE_TALISMAN.get());
                output.accept(ShanheItems.COPPER_LAMP_CUP.get());
                output.accept(ShanheItems.FROST_JADE_CHIP.get());
                output.accept(ShanheItems.TWIN_TONE_BELL.get());
                output.accept(ShanheItems.GRAIN_CAKE.get());
                output.accept(ShanheItems.BEAST_REPELLENT_INCENSE.get());
                output.accept(ShanheItems.PLAIN_WOOD_POUCH.get());
                output.accept(ShanheItems.SPIRIT_GOLD_ORE.get());
                output.accept(ShanheItems.STAR_IRON_ORE.get());
            })
            .build());

    private ShanheCreativeTabs() {}

    public static void register(IEventBus modBus) {
        TABS.register(modBus);
    }
}
