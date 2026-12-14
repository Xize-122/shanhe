package io.github.xize122.shanhe.rules.furnace;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AlchemyFurnaceRuleTest {
    @Test
    void tier1SingleFurnaceRefusesHuilingPowderNineTempWithZeroCostAndBrewsNuanxiWithSixHeatLeftover() {
        AlchemyFurnaceRule furnace = new AlchemyFurnaceRule();
        assertEquals(7, furnace.maxSupportedTemp());

        // Attempting temp-9 Huiling Powder on single-block tier 1 MUST be refused immediately
        AlchemyFurnaceRule.StartResult refused = furnace.startBatch(AlchemyRecipeDef.HUILING_POWDER, false, true);
        assertEquals(AlchemyFurnaceRule.StartResult.REFUSED_TEMP_LIMIT, refused);
        assertEquals(AlchemyFurnaceRule.State.IDLE, furnace.state());

        // Two charcoal = 36 heat; Nuanxi Powder = 30 rounds @ temp 6, 2 qi/round (60 qi), 1 heat/round (30 heat) -> 6 heat left!
        furnace.addFuel(FuelHeatValues.lookup("minecraft:charcoal").heatUnits() * 2);
        assertEquals(36, furnace.remainingHeat());
        assertEquals(AlchemyFurnaceRule.StartResult.STARTED, furnace.startBatch(AlchemyRecipeDef.NUANXI_POWDER, false, true));

        for (int r = 1; r <= 30; r++) {
            int need = furnace.qiNeededThisRound(false);
            assertEquals(2, need);
            furnace.stepRound(need, true, false);
        }

        assertEquals(AlchemyFurnaceRule.State.OUTPUT_CLOGGED, furnace.state());
        assertTrue(furnace.outputReadyProduct());
        assertTrue(furnace.outputReadyBottle());
        assertFalse(furnace.outputReadyDregs());
        assertEquals(6, furnace.remainingHeat());
        assertEquals(1, furnace.experienceCount());
    }

    @Test
    void overheatThreeConsecutiveRoundsRuinsBatchToWasteDregs() {
        AlchemyFurnaceRule furnace = new AlchemyFurnaceRule();
        furnace.setFurnaceTier(2); // max 11
        furnace.addFuel(36);
        furnace.startBatch(AlchemyRecipeDef.NUANXI_POWDER, false, true); // recipe temp 6 -> > 8 is overheat
        furnace.adjustDamper(10);

        furnace.stepRound(2, true, false);
        furnace.stepRound(2, true, false);
        assertEquals(2, furnace.overheatRounds());
        assertFalse(furnace.outputReadyDregs());

        furnace.stepRound(2, true, false);
        assertTrue(furnace.outputReadyDregs());
        assertFalse(furnace.outputReadyProduct());
    }

    @Test
    void warmHoldAllowsUpTo30RoundsWith2HeatRewarmAndBackRedstoneOnlyBlocksNewBatch() {
        AlchemyFurnaceRule furnace = new AlchemyFurnaceRule();
        furnace.addFuel(36);
        assertEquals(AlchemyFurnaceRule.StartResult.REFUSED_BACK_REDSTONE,
                furnace.startBatch(AlchemyRecipeDef.NUANXI_POWDER, true, true));

        assertEquals(AlchemyFurnaceRule.StartResult.STARTED,
                furnace.startBatch(AlchemyRecipeDef.NUANXI_POWDER, false, true));

        for (int r = 0; r < 10; r++) {
            furnace.stepRound(2, true, false);
        }
        assertEquals(10, furnace.roundProgress());

        // Enter warm hold for 5 rounds due to qi loss or side signal
        for (int r = 0; r < 5; r++) {
            furnace.stepRound(0, true, false);
            assertEquals(AlchemyFurnaceRule.State.WARM_HOLD, furnace.state());
        }
        assertEquals(5, furnace.warmHoldUsedRounds());
        assertTrue(furnace.needRewarmFee());

        // Resume: pays 2 rewarm + 1 round heat = 3 heat total
        int heatBefore = furnace.remainingHeat();
        furnace.stepRound(2, true, false);
        assertEquals(heatBefore - 3, furnace.remainingHeat());
        assertEquals(11, furnace.roundProgress());
    }

    @Test
    void breakWhileBrewingYieldsEmbryoWhileUnloadPreservesExactProgress() {
        AlchemyFurnaceRule furnace = new AlchemyFurnaceRule();
        furnace.addFuel(18);
        furnace.startBatch(AlchemyRecipeDef.NUANXI_POWDER, false, true);
        furnace.stepRound(2, true, false);
        furnace.stepRound(2, true, false);
        assertEquals(2, furnace.roundProgress());

        // Unload/reload preserves exact progress & heat
        AlchemyFurnaceRule reloaded = AlchemyFurnaceRule.fromSnapshot(furnace.toSnapshot());
        assertEquals(2, reloaded.roundProgress());
        assertEquals(16, reloaded.remainingHeat());
        assertEquals(AlchemyFurnaceRule.State.BREWING, reloaded.state());

        // True block break produces irreversible interrupted embryo
        assertTrue(reloaded.onTrueBlockRemovedHasEmbryo());
        assertEquals(AlchemyFurnaceRule.State.IDLE, reloaded.state());
    }
}
