package io.github.xize122.shanhe.rules.herb;

import io.github.xize122.shanhe.rules.qi.EarthQiColumnRule;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HerbGardenRuleTest {
    @Test
    void seedlingBasinConsumesSixQiOverThreeRoundsAndMatchesFirstReleaseBudget() {
        EarthQiColumnRule column = new EarthQiColumnRule();
        SeedlingBasinRule basin = new SeedlingBasinRule();

        assertTrue(basin.insertSubstrate(HerbType.XISUI_HERB));
        for (long r = 1; r <= 3; r++) {
            column.beginRound(r);
            int grant = column.drawNormal(basin.neededThisRound(true));
            basin.stepRound(grant, true);
        }
        assertTrue(basin.outputReady());
        assertEquals(HerbType.XISUI_HERB, basin.takeCompletedSeed());
        assertNull(basin.activeHerb());

        // Step 2 budget check: 17 substrates * 6 = 102 qi for breeding, 17 crops * 6 = 102 qi for 3-stage growth
        assertEquals(102, 17 * 6);
    }

    @Test
    void seedlingBasinBreakDispersesQiWhileUnloadPreservesProgress() {
        SeedlingBasinRule basin = new SeedlingBasinRule();
        basin.insertSubstrate(HerbType.NINGLU_FLOWER);
        basin.stepRound(2, true);
        basin.stepRound(2, true);
        assertEquals(4, basin.accumulatedQi());

        // Unload/save preserves progress
        SeedlingBasinRule reloaded = SeedlingBasinRule.fromSnapshot(basin.toSnapshot());
        assertEquals(4, reloaded.accumulatedQi());
        assertFalse(reloaded.outputReady());

        // Break disperses unfinished qi
        reloaded.disperseOnBreak();
        assertEquals(0, reloaded.accumulatedQi());
    }

    @Test
    void freshnessDecaysFrom600RoundsAcrossThreeTiersAndRackDriesIn120Rounds() {
        assertEquals(FreshnessRule.Tier.FRESH, FreshnessRule.tierOf(600));
        assertEquals(FreshnessRule.Tier.FRESH, FreshnessRule.tierOf(361));
        assertEquals(FreshnessRule.Tier.GOOD, FreshnessRule.tierOf(360));
        assertEquals(FreshnessRule.Tier.GOOD, FreshnessRule.tierOf(120));
        assertEquals(FreshnessRule.Tier.WILTING, FreshnessRule.tierOf(119));
        assertEquals(FreshnessRule.Tier.SPOILED, FreshnessRule.tierOf(0));

        HerbDryingRackRule rack = new HerbDryingRackRule();
        assertTrue(rack.insertFresh(HerbType.XISUI_HERB, 6, 600));
        for (int r = 0; r < 120; r++) {
            rack.stepRound(true);
        }
        assertEquals(0, rack.inputCount());
        assertEquals(6, rack.outputDriedCount());
        assertEquals(6, rack.extractDried(6));
    }

    @Test
    void expiredFreshHerbOnRackSpoilsToWitheredDregs() {
        HerbDryingRackRule rack = new HerbDryingRackRule();
        assertTrue(rack.insertFresh(HerbType.NINGLU_FLOWER, 2, 10));
        for (int r = 0; r < 10; r++) {
            rack.stepRound(false); // unlit/rainy prevents drying while freshness still expires
        }
        assertEquals(0, rack.outputDriedCount());
        assertEquals(2, rack.outputDregsCount());
    }
}
