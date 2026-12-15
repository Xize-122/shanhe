package io.github.xize122.shanhe.rules.world;

import io.github.xize122.shanhe.rules.formation.FormationHubRule;
import io.github.xize122.shanhe.rules.formation.FormationNetworkRule;
import io.github.xize122.shanhe.rules.formation.GuardianBarrierRule;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

final class P1LiveFacilitiesAndWorldgenTest {
    @Test
    void multiHopRelayGuardianBarrierHubAndBuddingQuotaWorkTogether() {
        FormationNetworkRule.ChainBottleneck mixedChain = FormationNetworkRule.evaluateChainThroughput(
                List.of(FormationNetworkRule.FlagTier.TREASURE, FormationNetworkRule.FlagTier.SPIRIT, FormationNetworkRule.FlagTier.SMALL));
        assertEquals(4, mixedChain.minThroughput());
        assertEquals(2, mixedChain.bottleneckIndex());

        GuardianBarrierRule guardian = new GuardianBarrierRule();
        assertFalse(guardian.activate(0));
        assertEquals(48, guardian.chargeEmergencyPool(60));
        assertTrue(guardian.activate(0));
        assertTrue(guardian.stepRound(0));
        assertEquals(44, guardian.emergencyPool());

        FormationHubRule hub = new FormationHubRule();
        hub.setMode(FormationHubRule.Mode.WARTIME);
        assertEquals(0, hub.storedQi());
        assertEquals(FormationHubRule.Mode.WARTIME, hub.effectiveLocalStrategy(true));
        assertEquals(FormationHubRule.Mode.ECONOMY, hub.effectiveLocalStrategy(false));

        WorldSourceLedger ledger = new WorldSourceLedger();
        assertTrue(ledger.registerSource("budding:42", "minecraft:overworld", 10));
        for (int i = 0; i < 10; i++) {
            assertEquals(1, ledger.draw("budding:42", 1));
        }
        assertEquals(0, ledger.draw("budding:42", 1));
        assertEquals(WorldSourceLedger.SourceState.DEPLETED, ledger.get("budding:42").state());
    }

    @Test
    void p1GeodeQingxiStructureNbtAndNonCubeModelsExist() throws Exception {
        Path nbt = Path.of("src/main/resources/data/shanhe/structures/qingxi_herb_cottage.nbt");
        assertTrue(Files.exists(nbt));
        byte[] bytes = Files.readAllBytes(nbt);
        assertTrue(bytes.length > 100);
        assertEquals((byte) 0x1F, bytes[0], "Must be GZIP NBT");
        assertEquals((byte) 0x8B, bytes[1], "Must be GZIP NBT");

        assertTrue(Files.readString(Path.of("src/main/resources/data/shanhe/worldgen/template_pool/qingxi_herb_cottage.json"))
                .contains("shanhe:qingxi_herb_cottage"));
        assertTrue(Files.readString(Path.of("src/main/resources/data/shanhe/worldgen/structure/qingxi_herb_cottage.json"))
                .contains("minecraft:jigsaw"));
        assertTrue(Files.readString(Path.of("src/main/resources/data/shanhe/worldgen/structure_set/qingxi_herb_cottage.json"))
                .contains("minecraft:random_spread"));

        assertTrue(Files.readString(Path.of("src/main/resources/data/shanhe/worldgen/configured_feature/spirit_vein_geode.json"))
                .contains("shanhe:budding_spirit_rock"));
        assertTrue(Files.readString(Path.of("src/main/resources/data/shanhe/worldgen/placed_feature/spirit_vein_geode.json"))
                .contains("shanhe:spirit_vein_geode"));
        assertTrue(Files.readString(Path.of("src/main/resources/data/shanhe/forge/biome_modifier/add_spirit_vein_geode.json"))
                .contains("shanhe:spirit_vein_geode"));

        String[] nonCubeModels = {
                "qi_pillar", "forging_anvil", "spring_quench_trough", "guardian_eye", "formation_hub",
                "lightning_pillar", "observatory_armillary", "puppet_workbench", "spirit_beast_nest",
                "talisman_desk", "teleport_pad", "starlight_lens", "release_pedestal_double",
                "flow_valve", "artificial_crystallizer", "spirit_root_stone", "scripture_shelf",
                "spirit_cluster_0", "spirit_cluster_1", "spirit_cluster_2", "spirit_cluster_3"
        };
        for (String id : nonCubeModels) {
            String json = Files.readString(Path.of("src/main/resources/assets/shanhe/models/block/" + id + ".json"));
            assertTrue(json.contains("\"elements\""), id + " must use 3D elements instead of cube_all");
        }
    }
}
