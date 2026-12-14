package io.github.xize122.shanhe.rules.sword;

import io.github.xize122.shanhe.rules.qi.Realm;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SwordAndJianqiuRuleTest {
    @Test
    void uniqueArtifactLedgerEnforcesGenerationAcrossFiveStates() {
        UniqueArtifactLedger ledger = new UniqueArtifactLedger();
        UniqueArtifactLedger.ArtifactEntry entry = ledger.registerNew("sword-uid-1", "player-a");
        assertNotNull(entry);
        assertEquals(1, entry.generation());
        assertEquals(UniqueArtifactLedger.State.IN_HAND, entry.state());

        UniqueArtifactLedger.ArtifactEntry onRack = ledger.transition(
                "sword-uid-1", 1, UniqueArtifactLedger.State.ON_RACK, "rack-1"
        );
        assertNotNull(onRack);
        assertEquals(2, onRack.generation());
        assertEquals(UniqueArtifactLedger.State.ON_RACK, onRack.state());

        // Stale generation (duplication / old disconnect snapshot) must be rejected atomically
        assertNull(ledger.transition("sword-uid-1", 1, UniqueArtifactLedger.State.IN_HAND, "duper"));

        UniqueArtifactLedger.ArtifactEntry inFlight = ledger.transition(
                "sword-uid-1", 2, UniqueArtifactLedger.State.IN_FLIGHT, "world"
        );
        UniqueArtifactLedger.ArtifactEntry entrusted = ledger.transition(
                "sword-uid-1", 3, UniqueArtifactLedger.State.ENTRUSTED, "friend-b"
        );
        UniqueArtifactLedger.ArtifactEntry tomb = ledger.transition(
                "sword-uid-1", 4, UniqueArtifactLedger.State.TOMB, "tomb-1"
        );
        assertNotNull(inFlight);
        assertNotNull(entrusted);
        assertNotNull(tomb);
        assertEquals(5, tomb.generation());
        assertEquals(UniqueArtifactLedger.State.TOMB, tomb.state());
    }

    @Test
    void jianqiuRequiresQiCondensationAndSixQiAndStopsAtObstacle() {
        List<JianqiuCutRule.StepCell> cells = List.of(
                new JianqiuCutRule.StepCell(false, false, false),
                new JianqiuCutRule.StepCell(true, true, false), // Fence/wall blocks step 2
                new JianqiuCutRule.StepCell(false, true, false)
        );

        JianqiuCutRule.CutOutcome mortal = JianqiuCutRule.evaluate(Realm.MORTAL, 20, cells);
        assertFalse(mortal.executed());
        assertEquals(0, mortal.qiSpent());

        JianqiuCutRule.CutOutcome lowQi = JianqiuCutRule.evaluate(Realm.QI_CONDENSATION, 5, cells);
        assertFalse(lowQi.executed());

        JianqiuCutRule.CutOutcome blocked = JianqiuCutRule.evaluate(Realm.QI_CONDENSATION, 6, cells);
        assertTrue(blocked.executed());
        assertEquals(6, blocked.qiSpent());
        assertEquals(1, blocked.visitedCells());
        assertTrue(blocked.stoppedByObstacle());
        assertEquals(-1, blocked.harvestedStepIndex());
    }

    @Test
    void jianqiuHarvestsSingleCropAndSkipsAlreadyHarvestedTarget() {
        List<JianqiuCutRule.StepCell> twoMature = List.of(
                new JianqiuCutRule.StepCell(false, false, false),
                new JianqiuCutRule.StepCell(false, true, false),
                new JianqiuCutRule.StepCell(false, true, false)
        );
        JianqiuCutRule.CutOutcome firstOnly = JianqiuCutRule.evaluate(Realm.QI_CONDENSATION, 12, twoMature);
        assertTrue(firstOnly.executed());
        assertEquals(6, firstOnly.qiSpent());
        assertEquals(1, firstOnly.harvestedStepIndex());
        assertEquals(2, firstOnly.visitedCells());

        List<JianqiuCutRule.StepCell> alreadyHarvested = List.of(
                new JianqiuCutRule.StepCell(false, true, true),
                new JianqiuCutRule.StepCell(false, false, false),
                new JianqiuCutRule.StepCell(false, false, false)
        );
        JianqiuCutRule.CutOutcome emptyPass = JianqiuCutRule.evaluate(Realm.QI_CONDENSATION, 12, alreadyHarvested);
        assertTrue(emptyPass.executed());
        assertEquals(6, emptyPass.qiSpent());
        assertEquals(-1, emptyPass.harvestedStepIndex());
        assertEquals(3, emptyPass.visitedCells());
    }
}
