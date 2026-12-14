package io.github.xize122.shanhe.rules.qi;

import io.github.xize122.shanhe.rules.sword.SwordPathRule;
import io.github.xize122.shanhe.rules.sword.SwordRackRule;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class Step7BreakthroughAndSwordRackTest {
    @Test
    void failedBreakthroughConsumesPillAndQiKeepsBottleneckAndAppliesCooldown() {
        CultivationLedger ledger = new CultivationLedger();
        ledger.completeFirstInduction(8);
        // Reach Qi Condensation bottleneck (90 trueYuan)
        for (int i = 0; i < 45; i++) {
            for (int tick = 0; tick < 60; tick++) {
                ledger.advanceRound(2, true, true);
            }
        }
        assertTrue(ledger.isAtSegmentBottleneck());

        ledger.markFoundationPillConsumed();
        ledger.setPersonalQi(60);

        // Broken return flow consumes pill & 60 qi, keeps peak bottleneck, sets cooldown
        FoundationBreakthroughRule.Outcome fail = FoundationBreakthroughRule.attempt(ledger, false, true);
        assertEquals(FoundationBreakthroughRule.Status.FAILED_BROKEN_RETURN_FLOW, fail.status());
        assertEquals(60, fail.qiSpent());
        assertTrue(fail.pillConsumed());
        assertEquals(Realm.QI_CONDENSATION, ledger.realm());
        assertFalse(ledger.foundationPillConsumed());
        assertEquals(0, ledger.personalQi());
        assertEquals(30, ledger.breakthroughCooldownRounds());

        // Immediate retry blocked by cooldown
        ledger.setPersonalQi(60);
        FoundationBreakthroughRule.Outcome blocked = FoundationBreakthroughRule.attempt(ledger, true, true);
        assertEquals(FoundationBreakthroughRule.Status.FAILED_COOLDOWN_ACTIVE, blocked.status());

        // After 30 rounds cooldown, self-build attempt succeeds cleanly even without pill
        for (int i = 0; i < 30; i++) {
            ledger.tickBreakthroughCooldown();
        }
        FoundationBreakthroughRule.Outcome success = FoundationBreakthroughRule.attempt(ledger, true, true);
        assertEquals(FoundationBreakthroughRule.Status.SUCCEEDED, success.status());
        assertEquals(Realm.FOUNDATION, ledger.realm());
        assertEquals(0, ledger.trueYuan());
    }

    @Test
    void jadeSlipRecordingSpends21Or42AndPreservesOldRouteOnObstacle() {
        List<SwordPathRule.Waypoint> initialRoute = List.of(
                new SwordPathRule.Waypoint(1, 0, 0),
                new SwordPathRule.Waypoint(2, 0, 0)
        );
        List<SwordPathRule.Waypoint> newRoute = List.of(
                new SwordPathRule.Waypoint(1, 0, 0),
                new SwordPathRule.Waypoint(2, 0, 0),
                new SwordPathRule.Waypoint(2, 0, 1)
        );

        SwordPathRule.RecordOutcome okFoundation = SwordPathRule.tryRecord(Realm.FOUNDATION, 60, initialRoute, true, List.of());
        assertTrue(okFoundation.succeeded());
        assertEquals(21, okFoundation.qiSpent());
        assertEquals(2, okFoundation.activeRoute().size());

        // Blocked attempt keeps previous route intact while spending 21
        SwordPathRule.RecordOutcome blocked = SwordPathRule.tryRecord(Realm.FOUNDATION, 39, newRoute, false, okFoundation.activeRoute());
        assertFalse(blocked.succeeded());
        assertEquals(21, blocked.qiSpent());
        assertEquals(2, blocked.activeRoute().size());

        // Golden Core late-stage recording costs 42
        SwordPathRule.RecordOutcome golden = SwordPathRule.tryRecord(Realm.GOLDEN_CORE, 100, newRoute, true, okFoundation.activeRoute());
        assertTrue(golden.succeeded());
        assertEquals(42, golden.qiSpent());
        assertEquals(3, golden.activeRoute().size());
    }

    @Test
    void swordRackEnforcesSingleSlotBottomBlockAndComparatorCodes() {
        SwordRackRule rack = new SwordRackRule();
        assertFalse(rack.bottomHopperExtractAllowed());
        assertEquals(0, rack.comparatorOutput());

        assertTrue(rack.placeSword("uid-1", 1, "player-a"));
        assertFalse(rack.placeSword("uid-2", 1, "player-a")); // single slot
        assertEquals(15, rack.comparatorOutput());

        assertTrue(rack.markOutOnPatrol());
        assertEquals(8, rack.comparatorOutput());

        // Cannot remove from empty slot while out on patrol, rejects stale gen
        assertFalse(rack.removeSword());
        assertFalse(rack.returnFromPatrol("uid-1", 1));
        assertTrue(rack.returnFromPatrol("uid-1", 2));
        assertEquals(15, rack.comparatorOutput());
    }

    @Test
    void step7AssetsExist() throws Exception {
        Path res = Path.of("src", "main", "resources");
        assertTrue(Files.exists(res.resolve("assets/shanhe/blockstates/sword_rack.json")));
        assertTrue(Files.exists(res.resolve("assets/shanhe/models/block/sword_rack_occupied.json")));
        assertTrue(Files.exists(res.resolve("assets/shanhe/textures/block/sword_rack.png")));
        assertTrue(Files.exists(res.resolve("assets/shanhe/textures/item/blank_jade_slip.png")));
        assertTrue(Files.exists(res.resolve("data/shanhe/recipes/sword_rack.json")));
        assertTrue(Files.exists(res.resolve("data/shanhe/recipes/blank_jade_slip.json")));
        String slipRecipe = Files.readString(res.resolve("data/shanhe/recipes/blank_jade_slip.json"), StandardCharsets.UTF_8)
                .replaceAll("\\s+", " ");
        assertTrue(slipRecipe.contains("\"count\": 2"));
        String loot = Files.readString(res.resolve("data/shanhe/loot_tables/blocks/sword_rack.json"), StandardCharsets.UTF_8);
        assertFalse(loot.contains("copy_nbt"));
    }
}
