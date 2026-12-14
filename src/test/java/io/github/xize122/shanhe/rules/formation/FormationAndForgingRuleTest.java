package io.github.xize122.shanhe.rules.formation;

import io.github.xize122.shanhe.rules.furnace.ForgingFurnaceRule;
import io.github.xize122.shanhe.rules.furnace.ForgingRecipeDef;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FormationAndForgingRuleTest {
    @Test
    void smallFlagWithinEightBlocksIsStableAndBrokenOrReplacedFlagReportsFault4() {
        FormationNetworkRule.FlagNode src = new FormationNetworkRule.FlagNode(
                100L, "uid-a", "player-1", FormationNetworkRule.FlagTier.SMALL,
                true, 200L, "uid-b"
        );
        FormationNetworkRule.FlagNode validTarget = new FormationNetworkRule.FlagNode(
                200L, "uid-b", "player-1", FormationNetworkRule.FlagTier.SMALL,
                false, 0L, ""
        );
        FormationNetworkRule.LinkEvaluation ok = FormationNetworkRule.evaluateSingleHop(src, validTarget, 8.0, true, 4);
        assertEquals(FormationNetworkRule.STATUS_STABLE, ok.statusCode());
        assertEquals(3, ok.deliveredQi()); // 4 net throughput - 1 maintenance = 3

        // Out of 8-block range -> fault 4
        FormationNetworkRule.LinkEvaluation far = FormationNetworkRule.evaluateSingleHop(src, validTarget, 8.5, true, 4);
        assertEquals(FormationNetworkRule.STATUS_LINK_BROKEN, far.statusCode());

        // Broken target (null) -> fault 4
        FormationNetworkRule.LinkEvaluation broken = FormationNetworkRule.evaluateSingleHop(src, null, 4.0, true, 4);
        assertEquals(FormationNetworkRule.STATUS_LINK_BROKEN, broken.statusCode());

        // Stranger places new flag at exact same coordinate (different uid) -> NEVER inherits authorization -> fault 4
        FormationNetworkRule.FlagNode strangerFlag = new FormationNetworkRule.FlagNode(
                200L, "uid-stranger", "player-2", FormationNetworkRule.FlagTier.SMALL,
                false, 0L, ""
        );
        FormationNetworkRule.LinkEvaluation strangerEval = FormationNetworkRule.evaluateSingleHop(src, strangerFlag, 4.0, true, 4);
        assertEquals(FormationNetworkRule.STATUS_LINK_BROKEN, strangerEval.statusCode());

        // Sleeping chunk -> status 2
        FormationNetworkRule.LinkEvaluation sleeping = FormationNetworkRule.evaluateSingleHop(src, validTarget, 4.0, false, 4);
        assertEquals(FormationNetworkRule.STATUS_SLEEPING, sleeping.statusCode());
    }

    @Test
    void forgingFurnaceSmeltsFourSpiritCopperIngotsWith32QiAnd16HeatMatchingStep4Budget() {
        ForgingFurnaceRule forge = new ForgingFurnaceRule();
        assertEquals(11, forge.maxSupportedTemp());
        forge.addFuel(18); // 1 charcoal = 18 heat

        int totalQi = 0;
        for (int ingot = 0; ingot < 4; ingot++) {
            assertTrue(forge.startBatch(ForgingRecipeDef.SPIRIT_COPPER_INGOT, false));
            for (int r = 0; r < 4; r++) {
                int need = forge.qiNeededThisRound();
                totalQi += need;
                forge.stepRound(need);
            }
            assertTrue(forge.outputReady());
            assertEquals("spirit_copper_ingot", forge.takeOutputRecipeId());
        }
        assertEquals(32, totalQi);
        assertEquals(2, forge.remainingHeat()); // 18 - 16 = 2 heat remaining per first-release.md Step 4 & 5!
        assertEquals(4, forge.experienceCount());
    }

    @Test
    void forgingFurnaceBreakYieldsEmbryoWhileUnloadPreservesProgress() {
        ForgingFurnaceRule forge = new ForgingFurnaceRule();
        forge.addFuel(18);
        forge.startBatch(ForgingRecipeDef.HOT_IRON_SWORD_BLANK, false);
        for (int r = 0; r < 5; r++) {
            forge.stepRound(forge.qiNeededThisRound());
        }
        assertEquals(5, forge.roundProgress());

        ForgingFurnaceRule reloaded = ForgingFurnaceRule.fromSnapshot(forge.toSnapshot());
        assertEquals(5, reloaded.roundProgress());
        assertFalse(reloaded.outputReady());

        assertTrue(reloaded.onTrueBlockRemovedHasEmbryo());
        assertEquals(ForgingFurnaceRule.State.IDLE, reloaded.state());
    }
}
