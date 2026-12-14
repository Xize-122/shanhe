package io.github.xize122.shanhe.rules.qi;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FirstInductionGuaranteeTest {
    @Test
    void depletedEarthQiUsesOnePerRoundPersonalGuaranteeWithoutRefillingColumn() {
        EarthQiColumnRule depleted = new EarthQiColumnRule(0, 2, 1L);
        QiLampRule lamp = new QiLampRule();
        lamp.startGathering();

        QiLampRule.StepResult step = lamp.stepRound(depleted.drawNormal(lamp.neededThisRound()), true);
        assertEquals(0, step.publicDeducted());
        assertEquals(1, step.personalGuaranteeUsed());
        assertEquals(1, lamp.accumulatedTeachingQi());
        assertEquals(0, depleted.storage());

        // Non-eligible (already inducted) gets 0 personal guarantee
        QiLampRule secondLamp = new QiLampRule();
        secondLamp.startGathering();
        QiLampRule.StepResult nonEligible = secondLamp.stepRound(0, false);
        assertEquals(0, nonEligible.personalGuaranteeUsed());
        assertEquals(0, secondLamp.accumulatedTeachingQi());
    }

    @Test
    void inductionGrantsEightIntoCultivationProgressOnlyAndRequiresSittingToGainPersonalQi() {
        CultivationLedger ledger = new CultivationLedger();
        assertTrue(ledger.completeFirstInduction(8));
        assertFalse(ledger.completeFirstInduction(8));
        assertEquals(Realm.QI_CONDENSATION, ledger.realm());
        assertEquals(8, ledger.inductionResidualQi());
        assertEquals(0, ledger.personalQi());

        // Sit on meditation mat for 60 rounds (1200 ticks) with 2 external qi/round
        ledger.setMeditating(true);
        int settledYuan = 0;
        for (int i = 0; i < 60; i++) {
            CultivationLedger.RoundOutcome out = ledger.advanceRound(2, true, true);
            settledYuan += out.yuanSettledThisCycle();
        }
        // 8 residual + 4 external = 12 => 2 true yuan in Qi Condensation (6/yuan)
        assertEquals(2, settledYuan);
        assertEquals(2, ledger.trueYuan());
        assertEquals(0, ledger.inductionResidualQi());
        assertTrue(ledger.personalQi() > 0);
    }
}
