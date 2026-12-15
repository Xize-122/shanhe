package io.github.xize122.shanhe.rules.formation;

import io.github.xize122.shanhe.rules.furnace.FuelHeatValues;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class M13FormationsAndBarrierTest {
    @Test
    void singleEndUpgradeFlagsStayCappedAtMinUntilBothEndsMatch() {
        var halfUpgraded = FormationNetworkRule.evaluateChainThroughput(
                List.of(FormationNetworkRule.FlagTier.SPIRIT, FormationNetworkRule.FlagTier.SMALL)
        );
        assertEquals(4, halfUpgraded.minThroughput());
        assertEquals(1, halfUpgraded.bottleneckIndex());

        var bothUpgraded = FormationNetworkRule.evaluateChainThroughput(
                List.of(FormationNetworkRule.FlagTier.SPIRIT, FormationNetworkRule.FlagTier.SPIRIT)
        );
        assertEquals(8, bothUpgraded.minThroughput());

        var treasureChain = FormationNetworkRule.evaluateChainThroughput(
                List.of(FormationNetworkRule.FlagTier.TREASURE, FormationNetworkRule.FlagTier.TREASURE)
        );
        assertEquals(16, treasureChain.minThroughput());
    }

    @Test
    void guardianBarrierUpkeepEmergencyPoolHubZeroStorageAndSpiritCharcoalNoArbitrage() {
        // 4x4 courtyard, height 5, open top -> 4 walls = 80 surface -> 1 + ceil(16/16) + ceil(80/48) = 4/round
        GuardianBarrierRule eye = new GuardianBarrierRule(0, false, 16, 80);
        assertEquals(4, eye.maintenanceCost());

        eye.chargeEmergencyPool(10);
        assertTrue(eye.activate(0));
        assertTrue(eye.stepRound(2)); // draws 2 from pool -> 8 left
        assertEquals(8, eye.emergencyPool());
        assertTrue(eye.stepRound(0)); // -> 4 left
        assertTrue(eye.stepRound(0)); // -> 0 left
        assertFalse(eye.stepRound(0)); // empty -> shuts down safely

        // Hub never stores qi and falls back to ECONOMY when sleeping
        FormationHubRule hub = new FormationHubRule();
        assertEquals(0, hub.storedQi());
        hub.setMode(FormationHubRule.Mode.WARTIME);
        assertEquals(FormationHubRule.Mode.WARTIME, hub.effectiveLocalStrategy(true));
        assertEquals(FormationHubRule.Mode.ECONOMY, hub.effectiveLocalStrategy(false));

        // Spirit Charcoal: 28 heat (< 2 * 18 = 36), max temp 11 (zero heat arbitrage!)
        var spec = FuelHeatValues.lookup("shanhe:spirit_charcoal");
        assertNotNull(spec);
        assertEquals(28, spec.heatUnits());
        assertTrue(spec.heatUnits() < FuelHeatValues.lookup("minecraft:charcoal").heatUnits() * 2);
        assertEquals(11, spec.maxTempSupported());
    }

    @Test
    void m13AssetsRecipesAndLootExist() throws Exception {
        Path res = Path.of("src", "main", "resources");
        for (String b : List.of("spirit_flag", "treasure_flag", "guardian_eye", "formation_hub", "spirit_root_stone")) {
            assertTrue(Files.exists(res.resolve("assets/shanhe/blockstates/" + b + ".json")), b);
            assertTrue(Files.exists(res.resolve("data/shanhe/recipes/" + b + ".json")), b);
            String loot = Files.readString(res.resolve("data/shanhe/loot_tables/blocks/" + b + ".json"), StandardCharsets.UTF_8);
            assertFalse(loot.contains("copy_nbt"), b);
        }
        assertTrue(Files.exists(res.resolve("assets/shanhe/models/item/spirit_charcoal.json")));
        assertTrue(Files.exists(res.resolve("assets/shanhe/textures/item/spirit_charcoal.png")));
        assertTrue(Files.exists(res.resolve("data/shanhe/recipes/spirit_charcoal.json")));
    }
}
