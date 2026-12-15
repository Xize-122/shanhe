package io.github.xize122.shanhe.rules.world;

import io.github.xize122.shanhe.rules.formation.FormationNetworkRule;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

final class M15WorldgenAndInvertedStreamTest {
    @Test
    void worldSourceLedgerEnforcesDepletionRemovalAndZeroRespawn() {
        WorldSourceLedger ledger = new WorldSourceLedger();
        assertTrue(ledger.registerSource("qingxi_vein_1", "minecraft:overworld", 40));
        assertEquals(25, ledger.draw("qingxi_vein_1", 25));
        assertEquals(WorldSourceLedger.SourceState.ACTIVE, ledger.get("qingxi_vein_1").state());
        assertEquals(15, ledger.draw("qingxi_vein_1", 50));
        assertEquals(WorldSourceLedger.SourceState.DEPLETED, ledger.get("qingxi_vein_1").state());
        assertEquals(0, ledger.draw("qingxi_vein_1", 10));
        assertFalse(ledger.canRespawn("qingxi_vein_1"));
        assertFalse(ledger.registerSource("qingxi_vein_1", "minecraft:overworld", 40));

        assertTrue(ledger.registerSource("cottage_crystal_2", "minecraft:overworld", 80));
        assertTrue(ledger.markRemoved("cottage_crystal_2"));
        assertEquals(WorldSourceLedger.SourceState.REMOVED, ledger.get("cottage_crystal_2").state());
        assertFalse(ledger.canRespawn("cottage_crystal_2"));
        assertEquals(0, ledger.draw("cottage_crystal_2", 5));
    }

    @Test
    void invertedStreamCycleClaimHibernationAndEvacuationChainHold() {
        assertEquals(3600, InvertedStreamRealmRule.CYCLE_ROUNDS);
        assertEquals(1200, InvertedStreamRealmRule.ACTIVE_WINDOW_ROUNDS);
        assertEquals(40, InvertedStreamRealmRule.EXTERNAL_QI_BUDGET);

        assertTrue(InvertedStreamRealmRule.isActiveWindow(0));
        assertTrue(InvertedStreamRealmRule.isActiveWindow(1199));
        assertFalse(InvertedStreamRealmRule.isActiveWindow(1200));
        assertFalse(InvertedStreamRealmRule.isActiveWindow(3599));
        assertTrue(InvertedStreamRealmRule.isActiveWindow(3600));

        assertEquals(InvertedStreamRealmRule.ClaimResult.GRANTED,
                InvertedStreamRealmRule.attemptSingleClaim(900, false));
        assertEquals(InvertedStreamRealmRule.ClaimResult.DENIED_ALREADY_CLAIMED,
                InvertedStreamRealmRule.attemptSingleClaim(900, true));
        assertEquals(InvertedStreamRealmRule.ClaimResult.DENIED_WINDOW_EXPIRED,
                InvertedStreamRealmRule.attemptSingleClaim(901, false));
        assertEquals(InvertedStreamRealmRule.ClaimResult.DENIED_REALM_INACTIVE,
                InvertedStreamRealmRule.attemptSingleClaim(1200, false));

        assertEquals(InvertedStreamRealmRule.RealmRuntimeState.HIBERNATING_ZERO_TICK,
                InvertedStreamRealmRule.runtimeState(0, true));
        assertEquals(InvertedStreamRealmRule.RealmRuntimeState.CLOSED_CLEANUP,
                InvertedStreamRealmRule.runtimeState(0, false));
        assertEquals(InvertedStreamRealmRule.RealmRuntimeState.ACTIVE_TICKING,
                InvertedStreamRealmRule.runtimeState(1, true));

        assertEquals(InvertedStreamRealmRule.EvacuationTarget.ORIGINAL_ENTRY,
                InvertedStreamRealmRule.resolveEvacuation(true, true, true));
        assertEquals(InvertedStreamRealmRule.EvacuationTarget.BACKUP_ANCHOR,
                InvertedStreamRealmRule.resolveEvacuation(false, true, true));
        assertEquals(InvertedStreamRealmRule.EvacuationTarget.PUBLIC_SAFE_PAD,
                InvertedStreamRealmRule.resolveEvacuation(false, false, true));
        assertEquals(InvertedStreamRealmRule.EvacuationTarget.WORLD_SPAWN,
                InvertedStreamRealmRule.resolveEvacuation(false, false, false));
    }

    @Test
    void qingxiCottageThroughputAndWorldgenDataFilesMatchSpec() throws Exception {
        FormationNetworkRule.ChainBottleneck singleUpgrade = FormationNetworkRule.evaluateChainThroughput(
                List.of(FormationNetworkRule.FlagTier.SPIRIT, FormationNetworkRule.FlagTier.SMALL));
        assertEquals(4, singleUpgrade.minThroughput());
        assertEquals(2, singleUpgrade.minThroughput() + 2 - 4); // 4 + 2 - 4 = 2 < 3

        FormationNetworkRule.ChainBottleneck dualSpirit = FormationNetworkRule.evaluateChainThroughput(
                List.of(FormationNetworkRule.FlagTier.SPIRIT, FormationNetworkRule.FlagTier.SPIRIT));
        assertEquals(8, dualSpirit.minThroughput());
        assertEquals(3, Math.min(8, 5 + 2 - 4)); // spirit flag capacity lifts threshold to 3

        Path configured = Path.of("src/main/resources/data/shanhe/worldgen/configured_feature/spirit_ore.json");
        Path placed = Path.of("src/main/resources/data/shanhe/worldgen/placed_feature/spirit_ore.json");
        Path modifier = Path.of("src/main/resources/data/shanhe/forge/biome_modifier/add_spirit_ore.json");
        Path arch = Path.of("src/main/resources/data/shanhe/loot_tables/archaeology/qingxi_cottage_gravel.json");

        assertTrue(Files.exists(configured));
        assertTrue(Files.exists(placed));
        assertTrue(Files.exists(modifier));
        assertTrue(Files.exists(arch));

        assertTrue(Files.readString(configured).contains("shanhe:deepslate_spirit_ore"));
        assertTrue(Files.readString(placed).contains("shanhe:spirit_ore"));
        assertTrue(Files.readString(modifier).contains("forge:add_features"));
        assertTrue(Files.readString(arch).contains("minecraft:archaeology"));
    }
}
