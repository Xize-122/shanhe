package io.github.xize122.shanhe.rules.qi;

import io.github.xize122.shanhe.rules.furnace.FuelHeatValues;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

final class P0BugFixesAndSurvivalClosureTest {
    @Test
    void columnReturnQiAndQiPillarCumulativePerRoundCapHold() {
        EarthQiColumnRule col = new EarthQiColumnRule(110, 0, 1L);
        assertEquals(4, col.returnQiToWorld(4));
        assertEquals(114, col.storage());
        assertEquals(6, col.returnQiToWorld(20));
        assertEquals(120, col.storage());

        QiPillarRule pillar = new QiPillarRule(100);
        // Multiple discharges in the same round MUST stay capped at 8 total
        assertEquals(5, pillar.discharge(5, 10L));
        assertEquals(3, pillar.discharge(5, 10L));
        assertEquals(0, pillar.discharge(5, 10L));
        assertEquals(92, pillar.storage());
        // Cannot charge in the same round after discharge
        assertEquals(0, pillar.charge(4, 10L));
        // Next round can charge up to 8 cumulative
        assertEquals(6, pillar.charge(6, 11L));
        assertEquals(2, pillar.charge(6, 11L));
        assertEquals(0, pillar.charge(6, 11L));
        assertEquals(100, pillar.storage());
    }

    @Test
    void initializedSpiritRootsScalePersonalRefinementAndFuelTempLimitsMatch() {
        CultivationLedger root1 = new CultivationLedger();
        root1.completeFirstInduction(0);
        root1.setMeditating(true);
        root1.setSpiritRootCount(1); // 130%
        root1.advanceRound(8, true, true);
        assertEquals(10, root1.progressRemainder());
        // Still respects maxUsefulProgressTotal cycle cap (2 * 6 = 12)
        root1.advanceRound(8, true, true);
        assertEquals(12, root1.progressRemainder());

        CultivationLedger root5 = new CultivationLedger();
        root5.completeFirstInduction(0);
        root5.setMeditating(true);
        root5.setSpiritRootCount(5); // 85%
        root5.advanceRound(8, true, true);
        assertEquals(6, root5.progressRemainder());

        assertTrue(FuelHeatValues.lookup("minecraft:stick").maxTempSupported() < 9);
        assertTrue(FuelHeatValues.lookup("minecraft:charcoal").maxTempSupported() >= 9);
        assertTrue(FuelHeatValues.lookup("minecraft:blaze_rod").maxTempSupported() >= 13);
    }

    @Test
    void p0Tier3OresLootTagsItemOverridesAndLangExist() throws Exception {
        String[] ores = { "spirit_gold_ore", "star_iron_ore" };
        for (String id : ores) {
            assertTrue(Files.exists(Path.of("src/main/resources/assets/shanhe/textures/block/" + id + ".png")), id);
            assertTrue(Files.exists(Path.of("src/main/resources/assets/shanhe/blockstates/" + id + ".json")), id);
            assertTrue(Files.exists(Path.of("src/main/resources/assets/shanhe/models/block/" + id + ".json")), id);
            assertTrue(Files.exists(Path.of("src/main/resources/assets/shanhe/models/item/" + id + ".json")), id);
            assertTrue(Files.exists(Path.of("src/main/resources/data/shanhe/loot_tables/blocks/" + id + ".json")), id);
            assertTrue(Files.exists(Path.of("src/main/resources/data/shanhe/worldgen/configured_feature/" + id + ".json")), id);
            assertTrue(Files.exists(Path.of("src/main/resources/data/shanhe/worldgen/placed_feature/" + id + ".json")), id);
        }
        assertTrue(Files.exists(Path.of("src/main/resources/data/shanhe/forge/biome_modifier/add_spirit_gold_ore.json")));
        assertTrue(Files.exists(Path.of("src/main/resources/data/shanhe/forge/biome_modifier/add_star_iron_ore_overworld.json")));
        assertTrue(Files.exists(Path.of("src/main/resources/data/shanhe/forge/biome_modifier/add_star_iron_ore_end.json")));
        assertTrue(Files.exists(Path.of("src/main/resources/data/minecraft/tags/blocks/mineable/shovel.json")));

        assertTrue(Files.readString(Path.of("src/main/resources/assets/shanhe/models/item/plain_iron_sword.json")).contains("\"overrides\""));
        assertTrue(Files.readString(Path.of("src/main/resources/assets/shanhe/models/item/low_spirit_stone.json")).contains("\"overrides\""));
        assertTrue(Files.readString(Path.of("src/main/resources/assets/shanhe/models/item/fresh_xisui_herb.json")).contains("\"overrides\""));

        String en = Files.readString(Path.of("src/main/resources/assets/shanhe/lang/en_us.json"));
        String zh = Files.readString(Path.of("src/main/resources/assets/shanhe/lang/zh_cn.json"));
        assertTrue(en.contains("message.shanhe.ningying_dew.used"));
        assertTrue(en.contains("message.shanhe.quench_body_elixir.used"));
        assertTrue(zh.contains("message.shanhe.ningying_dew.used"));
        assertTrue(zh.contains("message.shanhe.quench_body_elixir.used"));
    }
}
