package io.github.xize122.shanhe.rules.qi;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PlayerCloneBranchTest {
    @Test
    void endReturnPreservesPersonalQiAndDoesNotRegrantInduction() {
        CultivationLedger original = new CultivationLedger();
        original.completeFirstInduction(8);
        original.setPersonalQi(42);
        original.setMeditating(true);

        CultivationLedger endReturn = original.copyForClone(false);
        assertEquals(Realm.QI_CONDENSATION, endReturn.realm());
        assertEquals(42, endReturn.personalQi());
        assertEquals(8, endReturn.inductionResidualQi());
        assertTrue(endReturn.hasCompletedInduction());
        assertFalse(endReturn.meditating());
        assertFalse(endReturn.completeFirstInduction(8));
    }

    @Test
    void deathRespawnPreservesRealmAndTrueYuanWhileClearingTransientStates() {
        CultivationLedger original = new CultivationLedger();
        original.completeFirstInduction(8);
        original.setPersonalQi(55);
        original.setMeditating(true);

        CultivationLedger respawned = original.copyForClone(true);
        assertEquals(Realm.QI_CONDENSATION, respawned.realm());
        assertTrue(respawned.hasCompletedInduction());
        assertEquals(0, respawned.personalQi());
        assertFalse(respawned.meditating());
    }

    @Test
    void bottleneckStopsRequestingExternalQi() {
        CultivationLedger ledger = new CultivationLedger();
        ledger.completeFirstInduction(0);
        ledger.restore(Realm.QI_CONDENSATION, 81, 0, 100, 0, true, true, 0, 0, 0, 81);
        assertTrue(ledger.isAtSegmentBottleneck());
        assertEquals(0, ledger.requestedExternalQiForMeditation());
    }
}
