package io.github.xize122.shanhe.rules.qi;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class EarthQiColumnRoundTest {
    @Test
    void singleLampReachesTwelveInSixRoundsLeavingFourInWorldAndEightInKept() {
        EarthQiColumnRule column = new EarthQiColumnRule();
        QiLampRule lamp = new QiLampRule();
        lamp.startGathering();

        for (long r = 1; r <= 6; r++) {
            column.beginRound(r);
            int grant = column.drawNormal(lamp.neededThisRound());
            QiLampRule.StepResult step = lamp.stepRound(grant, true);
            assertEquals(2, step.publicDeducted());
            assertEquals(0, step.personalGuaranteeUsed());
        }

        assertEquals(12, lamp.accumulatedTeachingQi());
        assertEquals(0, lamp.neededThisRound());

        QiLampRule.InductionResult result = lamp.tryCompleteInduction();
        assertEquals(4, result.returnedToWorld());
        assertEquals(8, result.grantedPersonalResidual());
        assertEquals(0, lamp.accumulatedTeachingQi());

        // Cannot draw a second induction from the same completed lamp
        QiLampRule.InductionResult second = lamp.tryCompleteInduction();
        assertEquals(0, second.returnedToWorld());
        assertEquals(0, second.grantedPersonalResidual());
    }

    @Test
    void fourLampsInSameColumnShareCapOfTwoPerRoundAndIdleDrawsZero() {
        EarthQiColumnRule column = new EarthQiColumnRule();
        column.beginRound(1L);

        Map<String, Integer> fourActive = EarthQiDistributor.distribute(
                column,
                List.of(
                        new EarthQiDistributor.ConsumerDemand("lamp1", 2),
                        new EarthQiDistributor.ConsumerDemand("lamp2", 2),
                        new EarthQiDistributor.ConsumerDemand("lamp3", 2),
                        new EarthQiDistributor.ConsumerDemand("lamp4", 2)
                ),
                1L
        );
        int sum = fourActive.values().stream().mapToInt(Integer::intValue).sum();
        assertEquals(2, sum);
        assertEquals(118, column.storage());

        // Next round with zero demand draws zero and restores back to 120 without overflowing
        column.beginRound(2L);
        assertEquals(120, column.storage());
        Map<String, Integer> idle = EarthQiDistributor.distribute(column, List.of(), 2L);
        assertEquals(0, idle.size());
        assertEquals(120, column.storage());
    }

    @Test
    void movingWithinSameColumnDoesNotResetBalanceOrRoundAllowance() {
        EarthQiColumnRule column = new EarthQiColumnRule();
        column.beginRound(10L);
        assertEquals(2, column.drawNormal(2));
        assertEquals(118, column.storage());
        assertEquals(0, column.remainingNormalAllowance());

        // Same round at roof (same 16x16 column)
        column.beginRound(10L);
        assertEquals(0, column.drawNormal(2));
        assertEquals(118, column.storage());
    }

    @Test
    void reloadSnapshotDoesNotReinitializeColumnStorage() {
        EarthQiColumnRule original = new EarthQiColumnRule();
        original.beginRound(1L);
        original.drawNormal(2);
        EarthQiColumnRule.Snapshot snap = original.toSnapshot();

        EarthQiColumnRule reloaded = EarthQiColumnRule.fromSnapshot(snap);
        assertEquals(118, reloaded.storage());
        assertEquals(2, reloaded.issuedThisRound());
        assertEquals(1L, reloaded.lastProcessedRound());
    }
}
