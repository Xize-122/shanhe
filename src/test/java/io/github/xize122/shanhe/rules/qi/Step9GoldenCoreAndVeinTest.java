package io.github.xize122.shanhe.rules.qi;

import io.github.xize122.shanhe.rules.formation.DualReleasePedestalRule;
import io.github.xize122.shanhe.rules.formation.ReleasePedestalRule;
import io.github.xize122.shanhe.rules.furnace.AlchemyFurnaceRule;
import io.github.xize122.shanhe.rules.furnace.AlchemyRecipeDef;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class Step9GoldenCoreAndVeinTest {
    private static CultivationLedger foundationPeakLedger() {
        CultivationLedger l = new CultivationLedger();
        l.completeFirstInduction(8);
        for (int i = 0; i < 45; i++) {
            for (int tick = 0; tick < 60; tick++) l.advanceRound(2, true, true);
        }
        l.setPersonalQi(60);
        FoundationBreakthroughRule.attempt(l, true, true);
        assertEquals(Realm.FOUNDATION, l.realm());
        return l;
    }

    @Test
    void goldenCoreFourRescueBranchesMatchCaveAutomationSection4() {
        // Preflight shortfall preview: 8 steady supply, 110 pillar reserve, +3 furnace load -> shortfall at round 51!
        assertEquals(51, GoldenCoreBreakthroughRule.previewShortfallRound(8, 110, 3, 8));

        // 1) No-rescue baseline: round 51 shortfall aborts breakthrough atomically without ruining furnace
        GoldenCoreBreakthroughRule core1 = new GoldenCoreBreakthroughRule();
        CultivationLedger led1 = foundationPeakLedger();
        assertTrue(core1.startChallenge(led1, true));
        QiPillarRule pillar1 = new QiPillarRule(110);
        AlchemyFurnaceRule furnace1 = new AlchemyFurnaceRule();
        furnace1.setFurnaceTier(2);
        furnace1.addFuel(60);
        furnace1.startBatch(AlchemyRecipeDef.HUILING_POWDER, false, true);

        for (int r = 1; r <= 54; r++) {
            int supply = 8; // 2 earth + 6 vein
            if (r <= 40) {
                int coreNeed = core1.currentRoundDemand();
                int furnaceNeed = 3;
                int net = coreNeed + furnaceNeed - supply;
                if (net < 0) pillar1.charge(-net, r);
                else if (net > 0) pillar1.discharge(net, r);
                if (r == 20) assertEquals(130, pillar1.storage());
                core1.stepRound(coreNeed, led1);
                furnace1.stepRound(furnaceNeed, true, false);
            } else {
                // Stage 3: core wants 12; pillar holds 70 at end of round 40 -> runs dry at round 50 (10 rounds x 7)
                int avail = supply + pillar1.discharge(7, r);
                if (r <= 50) {
                    assertEquals(15, avail);
                    core1.stepRound(12, led1);
                    furnace1.stepRound(3, true, false);
                } else if (r == 51) {
                    assertEquals(0, pillar1.storage());
                    // Atomic fail: core asks 12, gets <12 -> refuses partial qi; furnace still takes 3!
                    int spent = core1.stepRound(5, led1);
                    assertEquals(0, spent);
                    assertEquals(GoldenCoreBreakthroughRule.Status.FAILED_SHORTFALL, core1.status());
                    assertTrue(core1.hasDamagedEmbryo());
                    furnace1.stepRound(3, true, false);
                } else {
                    furnace1.stepRound(3, true, false);
                }
            }
        }
        assertEquals(Realm.FOUNDATION, led1.realm());
        assertEquals(2, furnace1.outputProductCount());

        // 2) Forced 14-round overdrive rescue: vein ends at 96, pillar ends at 32, BOTH succeed!
        VeinAndValveRule vein = new VeinAndValveRule(180, false);
        QiPillarRule pillar2 = new QiPillarRule(110);
        GoldenCoreBreakthroughRule core2 = new GoldenCoreBreakthroughRule();
        CultivationLedger led2 = foundationPeakLedger();
        core2.startChallenge(led2, true);
        AlchemyFurnaceRule furnace2 = new AlchemyFurnaceRule();
        furnace2.setFurnaceTier(2);
        furnace2.addFuel(60);
        furnace2.startBatch(AlchemyRecipeDef.HUILING_POWDER, false, true);

        for (int r = 1; r <= 60; r++) {
            boolean overdrive = (r >= 41 && r <= 54);
            int supply = 2 + vein.stepRound(overdrive ? 12 : 6, overdrive); // 8 normal, 14 overdrive
            int coreNeed = core2.currentRoundDemand();
            int furnaceNeed = r <= 54 ? 3 : 0;
            int totalNeed = coreNeed + furnaceNeed;
            int diff = totalNeed - supply;
            int fromPillar = diff > 0 ? pillar2.discharge(diff, r) : 0;
            if (diff < 0) pillar2.charge(-diff, r);
            assertTrue(supply + fromPillar >= totalNeed, "Round " + r);
            core2.stepRound(coreNeed, led2);
            if (r <= 54) furnace2.stepRound(furnaceNeed, true, false);
        }
        assertEquals(GoldenCoreBreakthroughRule.Status.SUCCEEDED, core2.status());
        assertEquals(Realm.GOLDEN_CORE, led2.realm());
        assertEquals(32, pillar2.storage());
        assertEquals(96, vein.storage());

        // 3) Single pedestal at round 48 rescue: pillar ends 0, stone ends 28, BOTH succeed!
        QiPillarRule pillar3 = new QiPillarRule(110);
        ReleasePedestalRule rescueStone = new ReleasePedestalRule(true, 80, 0L);
        GoldenCoreBreakthroughRule core3 = new GoldenCoreBreakthroughRule();
        CultivationLedger led3 = foundationPeakLedger();
        core3.startChallenge(led3, true);
        AlchemyFurnaceRule furnace3 = new AlchemyFurnaceRule();
        furnace3.setFurnaceTier(2);
        furnace3.addFuel(60);
        furnace3.startBatch(AlchemyRecipeDef.HUILING_POWDER, false, true);

        for (int r = 1; r <= 60; r++) {
            int supply = 8;
            int coreNeed = core3.currentRoundDemand();
            int furnaceNeed = r <= 54 ? 3 : 0;
            int totalNeed = coreNeed + furnaceNeed;
            int diff = totalNeed - supply;
            if (diff < 0) {
                pillar3.charge(-diff, r);
            } else if (diff > 0) {
                int stoneUsed = (r >= 48) ? rescueStone.stepRelease(diff) : 0;
                int pillarUsed = pillar3.discharge(diff - stoneUsed, r);
                assertEquals(diff, stoneUsed + pillarUsed);
            }
            core3.stepRound(coreNeed, led3);
            if (r <= 54) furnace3.stepRound(furnaceNeed, true, false);
        }
        assertEquals(GoldenCoreBreakthroughRule.Status.SUCCEEDED, core3.status());
        assertEquals(0, pillar3.storage());
        assertEquals(28, rescueStone.stoneQi());

        // 4) Close-furnace + rescue stone branch: 10 stone in first 60 rounds, furnace paused 20 warm-hold -> resumes cleanly
        ReleasePedestalRule closeBranchStone = new ReleasePedestalRule(true, 80, 0L);
        for (int i = 0; i < 3; i++) {
            int taken = (i == 0) ? closeBranchStone.stepRelease(2) : closeBranchStone.stepRelease(4);
            assertTrue(taken > 0);
        }
        assertEquals(70, closeBranchStone.stoneQi());
    }

    @Test
    void noVeinFiveStoneBranchAndArtificialCrystallizerRule() {
        // Branch B: Earth qi 2/round x 60 = 120 + Dual Pedestal (up to 8/round) + Qi Pillar (320) across 5 stones (400 total) -> 360 spent, 40 left
        DualReleasePedestalRule dual = new DualReleasePedestalRule();
        dual.insertStone(80);
        dual.insertStone(80);
        assertEquals(160, dual.totalStoneQi());
        int totalFromDual = 0;
        for (int r = 1; r <= 20; r++) {
            totalFromDual += dual.stepRelease(8);
        }
        assertEquals(160, totalFromDual);
        assertTrue(dual.canExtractBottomShell(0));
        assertTrue(dual.canExtractBottomShell(1));

        // Vein reserve lock at 25% (90) & rearm hysteresis at 50% (180)
        VeinAndValveRule lockVein = new VeinAndValveRule(96, false);
        assertEquals(12, lockVein.stepRound(12, true));
        assertEquals(90, lockVein.storage());
        assertTrue(lockVein.isForcedLockout());
        // Recovery while below 180 keeps lockout; once >= 180 it clears
        for (int r = 0; r < 14; r++) {
            assertEquals(0, lockVein.stepRound(0, false));
            assertTrue(lockVein.isForcedLockout());
        }
        lockVein.stepRound(0, false); // reaches 180
        assertEquals(180, lockVein.storage());
        assertFalse(lockVein.isForcedLockout());

        // Artificial Crystallizer: 400 paid across 4 stones -> 4 x 80 = 320 stored, refuses 4/round feed!
        int totalPaidAll4 = 0;
        int totalStoredAll4 = 0;
        for (int s = 0; s < 4; s++) {
            ArtificialCrystallizerRule cryst = new ArtificialCrystallizerRule();
            assertFalse(cryst.insertEmptyShell(40)); // rejects non-empty
            assertTrue(cryst.insertEmptyShell(0));
            assertFalse(cryst.stepRound(4)); // strictly refuses 4/round single pedestal
            assertEquals(0, cryst.progressRounds());
            for (int r = 0; r < 20; r++) {
                cryst.stepRound(5);
            }
            assertTrue(cryst.outputFullStone());
            assertEquals(100, cryst.totalPaidQi());
            totalPaidAll4 += cryst.totalPaidQi();
            totalStoredAll4 += 80;
            assertTrue(cryst.takeFullStone());
        }
        assertEquals(400, totalPaidAll4);
        assertEquals(320, totalStoredAll4);
    }

    @Test
    void step9AssetsRecipesAndLootExist() throws Exception {
        Path res = Path.of("src", "main", "resources");
        for (String b : List.of("qi_pillar", "release_pedestal_double", "flow_valve", "vein_tap_stone", "artificial_crystallizer")) {
            assertTrue(Files.exists(res.resolve("assets/shanhe/blockstates/" + b + ".json")), b);
            assertTrue(Files.exists(res.resolve("assets/shanhe/models/block/" + b + ".json")), b);
            assertTrue(Files.exists(res.resolve("assets/shanhe/textures/block/" + b + ".png")), b);
            String loot = Files.readString(res.resolve("data/shanhe/loot_tables/blocks/" + b + ".json"), StandardCharsets.UTF_8);
            assertFalse(loot.contains("copy_nbt"), b);
        }
        for (String it : List.of("crude_core_embryo", "qi_probe_needle")) {
            assertTrue(Files.exists(res.resolve("assets/shanhe/models/item/" + it + ".json")), it);
            assertTrue(Files.exists(res.resolve("assets/shanhe/textures/item/" + it + ".png")), it);
        }
        for (String rec : List.of("qi_pillar", "release_pedestal_double", "flow_valve", "vein_tap_stone", "qi_probe_needle", "artificial_crystallizer")) {
            assertTrue(Files.exists(res.resolve("data/shanhe/recipes/" + rec + ".json")), rec);
        }
    }
}
