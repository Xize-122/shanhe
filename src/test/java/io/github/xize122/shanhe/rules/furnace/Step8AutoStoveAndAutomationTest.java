package io.github.xize122.shanhe.rules.furnace;

import io.github.xize122.shanhe.rules.formation.ReleasePedestalRule;
import io.github.xize122.shanhe.rules.formation.SancaiStoveRule;
import io.github.xize122.shanhe.rules.qi.EarthQiColumnRule;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class Step8AutoStoveAndAutomationTest {
    @Test
    void autoSancaiRebuildsAtRound30BalancesHeatAndLeavesStoneAEight() {
        boolean[] fourTrue = {true, true, true, true};
        var validAuto = SancaiStoveRule.evaluateFull(false, true, fourTrue, fourTrue, false, false, true, false, false);
        assertTrue(validAuto.valid());
        assertEquals(SancaiStoveRule.LayoutMode.AUTO, validAuto.layoutMode());

        // Furnace begins with 2 heat leftover + 3 charcoal (54) = 56 heat; Stone A has 22, Stone B has 40 (Step 6 remainder)
        AlchemyFurnaceRule furnace = new AlchemyFurnaceRule();
        furnace.setFurnaceTier(2);
        furnace.addFuel(2 + FuelHeatValues.lookup("minecraft:charcoal").heatUnits() * 3); // 56 heat
        assertEquals(AlchemyFurnaceRule.StartResult.STARTED,
                furnace.startBatch(AlchemyRecipeDef.HUILING_POWDER, false, true));

        EarthQiColumnRule column = new EarthQiColumnRule();
        ReleasePedestalRule pedestalB = new ReleasePedestalRule(true, 40, 0L);
        ReleasePedestalRule pedestalA = new ReleasePedestalRule(true, 22, 0L);

        // Lock back redstone signal mid-batch -> ongoing batch finishes normally; only NEXT batch is blocked!
        assertEquals(AlchemyFurnaceRule.StartResult.STARTED == furnace.startBatch(AlchemyRecipeDef.NUANXI_POWDER, true, true), false);

        for (int r = 1; r <= 30; r++) {
            column.beginRound(r);
            int earth = column.drawNormal(2);
            int extra = pedestalB.stepRelease(3 - earth); // first 30 rounds take 30 from Stone B
            furnace.stepRound(earth + extra, true, false);
        }
        assertEquals(30, furnace.roundProgress());
        assertEquals(10, pedestalB.stoneQi());

        // Break inner brick at round 30 -> smoothly downgrades to Tier 1, warm hold for 5 rounds
        furnace.setFurnaceTier(1);
        for (int w = 0; w < 5; w++) {
            furnace.stepRound(0, true, false);
            assertEquals(AlchemyFurnaceRule.State.WARM_HOLD, furnace.state());
        }
        assertEquals(5, furnace.warmHoldUsedRounds());

        // Rebuild -> Tier 2, +2 rewarm heat on round 31, finish remaining 24 rounds
        // Stone B gives remaining 10, Stone A gives 14 -> Stone A leaves 8!
        furnace.setFurnaceTier(2);
        for (int r = 31; r <= 54; r++) {
            column.beginRound(r);
            int earth = column.drawNormal(2);
            int need = 3 - earth;
            int fromB = pedestalB.stepRelease(need);
            int fromA = pedestalA.stepRelease(need - fromB);
            furnace.stepRound(earth + fromB + fromA, true, false);
        }
        assertEquals(AlchemyFurnaceRule.State.OUTPUT_CLOGGED, furnace.state());
        assertEquals(2, furnace.outputProductCount());
        assertFalse(furnace.outputDegraded());
        assertEquals(0, furnace.remainingHeat());
        assertEquals(0, pedestalB.stoneQi());
        assertEquals(8, pedestalA.stoneQi());

        // Back redstone blocks next batch cleanly even with full inputs
        assertEquals(AlchemyFurnaceRule.StartResult.REFUSED_BACK_REDSTONE,
                furnace.canStart(AlchemyRecipeDef.HUILING_POWDER, true, true));
    }

    @Test
    void forcedEarlyOpenRequiresSeventyPercentAndRefusesBreakthroughPillDegradation() {
        AlchemyFurnaceRule below70 = new AlchemyFurnaceRule();
        below70.setFurnaceTier(2);
        below70.addFuel(60);
        below70.startBatch(AlchemyRecipeDef.HUILING_POWDER, false, true);
        for (int i = 0; i < 37; i++) {
            below70.stepRound(3, true, false);
        }
        assertEquals(AlchemyFurnaceRule.EarlyOpenResult.WASTE_DREGS, below70.forceFinishEarly());
        assertTrue(below70.outputReadyDregs());
        assertEquals(0, below70.outputProductCount());

        AlchemyFurnaceRule at70 = new AlchemyFurnaceRule();
        at70.setFurnaceTier(2);
        at70.addFuel(60);
        at70.startBatch(AlchemyRecipeDef.HUILING_POWDER, false, true);
        for (int i = 0; i < 38; i++) {
            at70.stepRound(3, true, false);
        }
        assertEquals(AlchemyFurnaceRule.EarlyOpenResult.DEGRADED_PRODUCT, at70.forceFinishEarly());
        assertEquals(1, at70.outputProductCount());
        assertTrue(at70.outputDegraded());
        assertFalse(at70.outputReadyDregs());

        // Foundation Aux Pill strictly forbids degraded early output -> becomes waste dregs (never usable for breakthrough)
        AlchemyFurnaceRule pill = new AlchemyFurnaceRule();
        pill.setFurnaceTier(2);
        pill.addFuel(60);
        pill.startBatch(AlchemyRecipeDef.FOUNDATION_AUX_PILL, false, true, false);
        for (int i = 0; i < 35; i++) { // 35/40 = 87.5% > 70%
            pill.stepRound(3, true, false);
        }
        assertEquals(AlchemyFurnaceRule.EarlyOpenResult.WASTE_DREGS, pill.forceFinishEarly());
        assertTrue(pill.outputReadyDregs());
        assertEquals(0, pill.outputProductCount());
        assertEquals(2, pill.outputEmptyShellCount());
    }
}
