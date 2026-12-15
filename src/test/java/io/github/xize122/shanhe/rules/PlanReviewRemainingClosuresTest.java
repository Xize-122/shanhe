package io.github.xize122.shanhe.rules;

import io.github.xize122.shanhe.rules.furnace.AlchemyFurnaceRule;
import io.github.xize122.shanhe.rules.furnace.AlchemyRecipeDef;
import io.github.xize122.shanhe.rules.profession.FacilityAccessRule;
import io.github.xize122.shanhe.rules.profession.TeleportPadRule;
import io.github.xize122.shanhe.rules.qi.CultivationLedger;
import io.github.xize122.shanhe.rules.qi.FoundationBreakthroughRule;
import io.github.xize122.shanhe.rules.qi.Realm;
import io.github.xize122.shanhe.rules.spell.RobeUpkeepRule;
import io.github.xize122.shanhe.rules.spell.SpellCastRule;
import io.github.xize122.shanhe.rules.spell.SpellCostRule;
import io.github.xize122.shanhe.rules.sword.JianqiuCutRule;
import io.github.xize122.shanhe.rules.sword.SwordPathRule;
import io.github.xize122.shanhe.rules.sword.SwordPatrolSessionRule;
import io.github.xize122.shanhe.rules.sword.SwordRackRule;
import io.github.xize122.shanhe.rules.sword.UniqueArtifactLedger;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;

final class PlanReviewRemainingClosuresTest {
    private static CultivationLedger goldenCoreLedger() {
        CultivationLedger ledger = new CultivationLedger();
        ledger.completeFirstInduction(8);
        ledger.setMeditating(true);
        for (int i = 0; i < 45; i++) {
            for (int r = 0; r < 60; r++) {
                ledger.advanceRound(2, true, true);
            }
        }
        ledger.setPersonalQi(60);
        FoundationBreakthroughRule.attempt(ledger, true, true);
        assertEquals(Realm.FOUNDATION, ledger.realm());
        assertTrue(ledger.promoteToGoldenCore());
        assertEquals(Realm.GOLDEN_CORE, ledger.realm());
        return ledger;
    }

    @Test
    void swordRackPatrolSessionAuthorityLifecycleAndZeroCloningOnBreak() {
        UniqueArtifactLedger ledger = new UniqueArtifactLedger();
        var created = ledger.registerNew("sword-uid-live", "owner-a");
        var onRack = ledger.transition("sword-uid-live", created.generation(), UniqueArtifactLedger.State.ON_RACK, "rack:1");

        SwordRackRule rack = new SwordRackRule();
        rack.placeSword("sword-uid-live", onRack.generation(), "owner-a");
        rack.chargeExternalQi(24);

        SwordPatrolSessionRule session = new SwordPatrolSessionRule();
        session.bindOwner("owner-a", Realm.GOLDEN_CORE);
        assertFalse(session.canTakeSword("delegate-b"));
        assertFalse(session.canDispatch("delegate-b"));

        assertTrue(session.grantDelegate("owner-a", "delegate-b"));
        assertTrue(session.canDispatch("delegate-b"));
        assertFalse(session.canTakeSword("delegate-b")); // delegate STILL cannot steal/take the sword!

        List<SwordPathRule.Waypoint> route = List.of(
                new SwordPathRule.Waypoint(1, 0, 0),
                new SwordPathRule.Waypoint(2, 0, 0),
                new SwordPathRule.Waypoint(2, 0, 1)
        );
        assertFalse(session.bindRoute("delegate-b", route)); // only owner binds route
        assertTrue(session.bindRoute("owner-a", route));

        var dispatch = session.startPatrol("delegate-b", Realm.FOUNDATION, rack, ledger, 5);
        assertTrue(dispatch.started());
        assertEquals(20, dispatch.remainingBufferQi());
        assertEquals(8, rack.comparatorOutput());

        // Step 2 valid rounds, then revoke delegate -> halts cleanly at round 3
        assertTrue(session.stepRound(rack, ledger, true, false).harvestAllowed());
        assertTrue(session.stepRound(rack, ledger, true, false).harvestAllowed());
        assertTrue(session.revokeDelegate("owner-a", "delegate-b"));
        var halted = session.stepRound(rack, ledger, true, false);
        assertTrue(halted.haltedNow());
        assertEquals(SwordPatrolSessionRule.SessionState.HALTED_IN_FIELD, halted.state());
        assertEquals(8, rack.comparatorOutput());

        // Owner recovers cleanly onto rack (comparator returns to 15)
        var recovered = session.recoverToRack("owner-a", rack, ledger);
        assertTrue(recovered.recovered());
        assertEquals(15, rack.comparatorOutput());
        assertFalse(rack.outOnPatrol());

        // Break while out & unloaded -> FROZEN_AUDIT with zero rack drop (single copy guarantee)
        var d2 = session.startPatrol("owner-a", Realm.GOLDEN_CORE, rack, ledger, 5);
        assertTrue(d2.started());
        var br = session.resolveBreakWhileOut(rack, ledger, false);
        assertEquals(SwordPatrolSessionRule.BreakResolution.FROZEN_NO_DROP, br.resolution());
        assertEquals(UniqueArtifactLedger.State.FROZEN_AUDIT, ledger.get("sword-uid-live").state());
    }

    @Test
    void jianqiuGoldenCoreFourCropMultiSweepSkipsImmatureAndStolenAndHaltsAtWall() {
        List<JianqiuCutRule.StepCell> fourCells = List.of(
                new JianqiuCutRule.StepCell(false, true, false),  // 0: mature -> harvest
                new JianqiuCutRule.StepCell(false, false, false), // 1: immature -> skip
                new JianqiuCutRule.StepCell(false, true, true),   // 2: already stolen -> empty pass
                new JianqiuCutRule.StepCell(false, true, false)   // 3: mature -> harvest
        );
        JianqiuCutRule.MultiCutOutcome gcSweep = JianqiuCutRule.evaluateMulti(Realm.GOLDEN_CORE, 20, fourCells);
        assertTrue(gcSweep.executed());
        assertEquals(6, gcSweep.qiSpent());
        assertEquals(4, gcSweep.visitedCells());
        assertFalse(gcSweep.stoppedByObstacle());
        assertEquals(List.of(0, 3), gcSweep.harvestedIndices());
        assertEquals(List.of(1), gcSweep.skippedImmatureIndices());
        assertEquals(List.of(2), gcSweep.emptyAlreadyHarvestedIndices());

        // Wall at index 2 halts sweep before cell 3
        List<JianqiuCutRule.StepCell> walled = List.of(
                new JianqiuCutRule.StepCell(false, true, false),
                new JianqiuCutRule.StepCell(false, false, false),
                new JianqiuCutRule.StepCell(true, true, false),
                new JianqiuCutRule.StepCell(false, true, false)
        );
        JianqiuCutRule.MultiCutOutcome stopped = JianqiuCutRule.evaluateMulti(Realm.GOLDEN_CORE, 20, walled);
        assertTrue(stopped.stoppedByObstacle());
        assertEquals(List.of(0), stopped.harvestedIndices());
    }

    @Test
    void facilityAccessRuleCoversTeleportPadAndPuppetWorkbenchPermissions() {
        FacilityAccessRule origin = new FacilityAccessRule();
        FacilityAccessRule dest = new FacilityAccessRule();
        origin.bindOwner("owner-a");
        dest.bindOwner("owner-a");

        // Outsider denied when neither whitelist nor public is granted on both endpoints
        assertFalse(origin.canUse("outsider-c") && dest.canUse("outsider-c"));
        assertEquals(TeleportPadRule.TeleportOutcome.REFUSED_NO_PERMISSION,
                TeleportPadRule.evaluateTeleport(true, true, true, origin.canUse("outsider-c"), 40, 16));

        // Grant on origin only is still insufficient until destination grants too
        assertTrue(origin.grant("owner-a", "friend-b"));
        assertFalse(origin.canUse("friend-b") && dest.canUse("friend-b"));
        assertTrue(dest.grant("owner-a", "friend-b"));
        assertEquals(TeleportPadRule.TeleportOutcome.SUCCESS,
                TeleportPadRule.evaluateTeleport(true, true, true, origin.canUse("friend-b") && dest.canUse("friend-b"), 40, 16));

        // Non-owner cannot change public toggle or revoke
        assertFalse(origin.setPublicAccess("friend-b", true));
        assertTrue(origin.setAuthorityEnabled("owner-a", false));
        assertFalse(origin.isWorkAuthorized());
    }

    @Test
    void alchemyFurnaceHeatCurveStageTempsCoolingLavaAndColdLossGrace() {
        // 1) Huiling Powder follows 6 (r0-19) -> 9 (r20-39) -> 6 (r40-53)
        AlchemyFurnaceRule f = new AlchemyFurnaceRule();
        f.setFurnaceTier(2);
        f.addFuel(60);
        assertEquals(AlchemyFurnaceRule.StartResult.STARTED, f.startBatch(AlchemyRecipeDef.HUILING_POWDER, false, true));
        f.stepRound(3, AlchemyFurnaceRule.BottomHeatSource.CAMPFIRE, false); // progress becomes 1
        assertEquals(6, f.currentTemp());
        for (int i = 1; i < 20; i++) {
            f.stepRound(3, AlchemyFurnaceRule.BottomHeatSource.CAMPFIRE, false);
        }
        assertEquals(20, f.roundProgress());
        f.stepRound(3, AlchemyFurnaceRule.BottomHeatSource.CAMPFIRE, false); // round 21 -> mid stage 9
        assertEquals(9, f.currentTemp());
        for (int i = 21; i < 40; i++) {
            f.stepRound(3, AlchemyFurnaceRule.BottomHeatSource.CAMPFIRE, false);
        }
        f.stepRound(3, AlchemyFurnaceRule.BottomHeatSource.CAMPFIRE, false); // round 41 -> settle stage 6
        assertEquals(6, f.currentTemp());
        for (int i = 41; i < 54; i++) {
            f.stepRound(3, AlchemyFurnaceRule.BottomHeatSource.CAMPFIRE, false);
        }
        assertEquals(AlchemyFurnaceRule.State.OUTPUT_CLOGGED, f.state());
        assertEquals(2, f.outputProductCount());

        // 2) Idle cooling without bottom heat cools by 1 every 2 rounds (6 -> 5 after 2 rounds)
        f.stepRound(0, AlchemyFurnaceRule.BottomHeatSource.NONE, false);
        assertEquals(6, f.currentTemp());
        f.stepRound(0, AlchemyFurnaceRule.BottomHeatSource.NONE, false);
        assertEquals(5, f.currentTemp());

        // 3) Overheat pauses progress and ruins on 3rd round; lava pushes Nuanxi (6) into 8-10 turbulent overheat
        AlchemyFurnaceRule lavaFurnace = new AlchemyFurnaceRule();
        lavaFurnace.addFuel(36);
        lavaFurnace.startBatch(AlchemyRecipeDef.NUANXI_POWDER, false, true);
        lavaFurnace.stepRound(2, AlchemyFurnaceRule.BottomHeatSource.LAVA, false); // temp 8 -> <= 8 ok
        lavaFurnace.stepRound(2, AlchemyFurnaceRule.BottomHeatSource.LAVA, false); // temp 9 > 8 -> overheat round 1 (paused!)
        assertEquals(1, lavaFurnace.roundProgress());
        assertEquals(1, lavaFurnace.overheatRounds());

        // 4) Cold-loss without bottom heat warns 2 rounds (comparator 15) and ruins on 3rd round (<70%)
        AlchemyFurnaceRule cold = new AlchemyFurnaceRule();
        cold.addFuel(36);
        cold.startBatch(AlchemyRecipeDef.NUANXI_POWDER, false, true);
        cold.stepRound(2, AlchemyFurnaceRule.BottomHeatSource.CAMPFIRE, false);
        cold.stepRound(0, AlchemyFurnaceRule.BottomHeatSource.NONE, false); // coldLoss 1
        assertEquals(AlchemyFurnaceRule.State.WARM_HOLD, cold.state());
        assertEquals(15, cold.comparatorOutput(2));
        cold.stepRound(0, AlchemyFurnaceRule.BottomHeatSource.NONE, false); // coldLoss 2
        assertEquals(AlchemyFurnaceRule.State.WARM_HOLD, cold.state());
        cold.stepRound(0, AlchemyFurnaceRule.BottomHeatSource.NONE, false); // coldLoss 3 -> ruin
        assertTrue(cold.outputReadyDregs());
    }

    @Test
    void goldenCorePersonalQiRecoveryMatchesDocRecalcRAndDebtPriority() {
        CultivationLedger gc = goldenCoreLedger();
        gc.setFocusMode(CultivationLedger.FocusMode.QI_FIRST);
        assertEquals(2, Realm.GOLDEN_CORE.standingQiRecoveryPerRound());
        assertEquals(4, Realm.GOLDEN_CORE.meditationQiRecoveryPerRound());

        // Matches docs/04-qi.md Recalc R: 784/1200 remaining -> needs 416.
        // Interrupt (spell cast) sets 2-round quiet wait; 14 standing recovery checks yield 12 active rounds x 2 = 24.
        gc.setMeditating(false);
        gc.setPersonalQi(784);
        gc.interruptQiRecovery();
        assertEquals(2, gc.recoveryQuietWaitRounds());
        for (int r = 1; r <= 2; r++) {
            assertEquals(0, gc.requestedExternalQiForStanding());
            var waitRes = gc.stepStandingRecoveryRound(2);
            assertEquals(0, waitRes.personalQiGained());
        }
        for (int r = 3; r <= 14; r++) {
            assertEquals(2, gc.requestedExternalQiForStanding());
            gc.stepStandingRecoveryRound(2);
        }
        assertEquals(808, gc.personalQi());

        // Sitting on mat recovers at 4/round even with 8 available external qi, repaying demonic debt 1:1 FIRST
        gc.setPersonalQi(0);
        gc.setDemonicDebt(6);
        gc.setMeditating(true);
        gc.advanceRound(8, true, true); // 4 recovery -> repays 4 debt (2 left), 0 personalQi; remaining 4 goes toward Yuan
        assertEquals(2, gc.demonicDebt());
        assertEquals(0, gc.personalQi());
        gc.advanceRound(8, true, true); // 4 recovery -> repays remaining 2 debt, +2 personalQi
        assertEquals(0, gc.demonicDebt());
        assertEquals(2, gc.personalQi());
    }

    @Test
    void spellCastRuleEnforcesRobeUpkeepAntiDoubleChargeBreakthroughLockAndDemonicOverdraft() {
        CultivationLedger gc = goldenCoreLedger();
        gc.setPersonalQi(50);

        // Breakthrough lock refuses external spell casting
        var locked = SpellCastRule.attemptCast(gc, SpellCostRule.CoreSpell.THUNDER_STRIKE,
                RobeUpkeepRule.RobeTier.NONE, true, false, new SpellCostRule.ChargeContext());
        assertFalse(locked.succeeded());
        assertEquals(SpellCastRule.CastFailure.ACTIVE_BREAKTHROUGH_LOCKED, locked.failure());

        // Cloud Silk robe reduces THUNDER_STRIKE (42 + 4x2=50 -> 42 + 2x2=46)
        SpellCostRule.ChargeContext sharedCtx = new SpellCostRule.ChargeContext();
        var ok = SpellCastRule.attemptCast(gc, SpellCostRule.CoreSpell.THUNDER_STRIKE,
                RobeUpkeepRule.RobeTier.CLOUD_SILK, false, false, sharedCtx);
        assertTrue(ok.succeeded());
        assertEquals(46, ok.totalCost());
        assertEquals(4, gc.personalQi());
        assertEquals(2, gc.recoveryQuietWaitRounds());

        // Same ChargeContext cannot double charge
        var doubleCast = SpellCastRule.attemptCast(gc, SpellCostRule.CoreSpell.THUNDER_STRIKE,
                RobeUpkeepRule.RobeTier.CLOUD_SILK, false, false, sharedCtx);
        assertFalse(doubleCast.succeeded());
        assertEquals(SpellCastRule.CastFailure.ALREADY_CHARGED, doubleCast.failure());

        // Demonic overdraft on insufficient qi (has 4, needs 16 for FORMATION_PULSE with plain linen -> shortfall 12 -> debt 18)
        // FORMATION_PULSE: startup 12, upkeep 2/round x 3 rounds; plain linen -1 -> max(1, 1)=1 x 3 => total 15 -> shortfall 11 -> debt ceil(11*1.5)=17
        var overdraft = SpellCastRule.attemptCast(gc, SpellCostRule.CoreSpell.FORMATION_PULSE,
                RobeUpkeepRule.RobeTier.PLAIN_LINEN, false, true, new SpellCostRule.ChargeContext());
        assertTrue(overdraft.succeeded());
        assertEquals(15, overdraft.totalCost());
        assertEquals(4, overdraft.qiPaidFromPool());
        assertEquals(11, overdraft.overdraftDrawn());
        assertEquals(17, overdraft.debtIncurred());
        assertEquals(0, gc.personalQi());
        assertEquals(17, gc.demonicDebt());
    }

    @Test
    void allNewLangKeysExistInBothEnUsAndZhCn() throws Exception {
        String en = Files.readString(Path.of("src/main/resources/assets/shanhe/lang/en_us.json"), StandardCharsets.UTF_8);
        String zh = Files.readString(Path.of("src/main/resources/assets/shanhe/lang/zh_cn.json"), StandardCharsets.UTF_8);

        Pattern keyPat = Pattern.compile("\"((?:message|hud|block|item|tooltip|itemGroup|subtitles)\\.shanhe\\.[^\"]+)\"");
        Matcher enM = keyPat.matcher(en);
        int count = 0;
        while (enM.find()) {
            String key = enM.group(1);
            assertTrue(zh.contains("\"" + key + "\""), "Missing key in zh_cn.json: " + key);
            count++;
        }
        assertTrue(count >= 40);
        assertTrue(en.contains("message.shanhe.sword_rack.recovered"));
        assertTrue(zh.contains("message.shanhe.spell.alchemy_fire_control"));
    }
}
