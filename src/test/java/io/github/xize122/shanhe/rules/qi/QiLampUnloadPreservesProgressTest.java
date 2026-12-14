package io.github.xize122.shanhe.rules.qi;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class QiLampUnloadPreservesProgressTest {
    @Test
    void chunkUnloadAndReloadPreservesProgressWithoutFreeOfflineRounds() {
        EarthQiColumnRule column = new EarthQiColumnRule();
        QiLampRule beforeUnload = new QiLampRule();
        beforeUnload.startGathering();

        for (long r = 1; r <= 3; r++) {
            column.beginRound(r);
            beforeUnload.stepRound(column.drawNormal(beforeUnload.neededThisRound()), true);
        }
        assertEquals(6, beforeUnload.accumulatedTeachingQi());
        assertTrue(beforeUnload.gathering());

        // Unload/save snapshot does NOT call disperseOnBreak
        QiLampRule.Snapshot lampSnap = beforeUnload.toSnapshot();
        EarthQiColumnRule.Snapshot colSnap = column.toSnapshot();

        // Reload after offline gap: exact same state, zero free rounds awarded
        QiLampRule afterReload = QiLampRule.fromSnapshot(lampSnap);
        EarthQiColumnRule colReloaded = EarthQiColumnRule.fromSnapshot(colSnap);
        assertEquals(6, afterReload.accumulatedTeachingQi());
        assertTrue(afterReload.gathering());
        assertFalse(afterReload.isReadyToComplete());

        // Resume 3 more active rounds to finish 12
        for (long r = 4; r <= 6; r++) {
            colReloaded.beginRound(r);
            afterReload.stepRound(colReloaded.drawNormal(afterReload.neededThisRound()), true);
        }
        assertTrue(afterReload.isReadyToComplete());
        QiLampRule.InductionResult done = afterReload.tryCompleteInduction();
        assertEquals(4, done.returnedToWorld());
        assertEquals(8, done.grantedPersonalResidual());
    }
}
