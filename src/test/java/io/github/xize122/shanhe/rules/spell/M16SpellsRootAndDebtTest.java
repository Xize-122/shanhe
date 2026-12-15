package io.github.xize122.shanhe.rules.spell;

import io.github.xize122.shanhe.rules.qi.CultivationLedger;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

final class M16SpellsRootAndDebtTest {
    @Test
    void spiritRootAffinityTiersApplyOnlyToPersonalRefinement() {
        assertEquals(130, SpiritRootAffinityRule.efficiencyPercent(1));
        assertEquals(115, SpiritRootAffinityRule.efficiencyPercent(2));
        assertEquals(105, SpiritRootAffinityRule.efficiencyPercent(3));
        assertEquals(95, SpiritRootAffinityRule.efficiencyPercent(4));
        assertEquals(85, SpiritRootAffinityRule.efficiencyPercent(5));

        assertEquals(130, SpiritRootAffinityRule.applyPersonalRefinement(100, 1));
        assertEquals(85, SpiritRootAffinityRule.applyPersonalRefinement(100, 5));
    }

    @Test
    void robeUpkeepEnforcesOnePerRoundFloorAndMatchesDocExamples() {
        assertEquals(1, RobeUpkeepRule.effectivePerRoundUpkeep(2, RobeUpkeepRule.RobeTier.CLOUD_SILK));
        assertEquals(1, RobeUpkeepRule.effectivePerRoundUpkeep(1, RobeUpkeepRule.RobeTier.PLAIN_LINEN));

        // Fire Feather: startup 38, upkeep 4/round x 3 rounds -> 50 none, 44 Cloud Silk
        assertEquals(50, RobeUpkeepRule.totalSpellCost(38, 4, 3, RobeUpkeepRule.RobeTier.NONE));
        assertEquals(47, RobeUpkeepRule.totalSpellCost(38, 4, 3, RobeUpkeepRule.RobeTier.PLAIN_LINEN));
        assertEquals(44, RobeUpkeepRule.totalSpellCost(38, 4, 3, RobeUpkeepRule.RobeTier.CLOUD_SILK));

        // XuanTing Thunder: startup 42, upkeep 4/round x 2 rounds -> 50 none, 46 Cloud Silk
        assertEquals(50, SpellCostRule.CoreSpell.THUNDER_STRIKE.totalCost(RobeUpkeepRule.RobeTier.NONE));
        assertEquals(46, SpellCostRule.CoreSpell.THUNDER_STRIKE.totalCost(RobeUpkeepRule.RobeTier.CLOUD_SILK));
    }

    @Test
    void demonicDebtPersistsAcrossDeathAndDimensionReturnAndRefusesMilk() {
        assertEquals(15, DemonicDebtRule.computeDebt(10));
        assertEquals(17, DemonicDebtRule.computeDebt(11));
        assertFalse(DemonicDebtRule.tryClearWithMilk());

        CultivationLedger ledger = new CultivationLedger();
        ledger.setSpiritRootCount(2);
        assertEquals(30, ledger.incurDemonicDebt(20));

        CultivationLedger afterDeath = ledger.copyForClone(true);
        assertEquals(30, afterDeath.demonicDebt());
        assertEquals(2, afterDeath.spiritRootCount());
        assertTrue(afterDeath.spiritRootInitialized());

        CultivationLedger afterDimension = afterDeath.copyForClone(false);
        assertEquals(30, afterDimension.demonicDebt());
        assertEquals(2, afterDimension.spiritRootCount());

        afterDimension.repayDemonicDebt(12);
        assertEquals(18, afterDimension.demonicDebt());
    }

    @Test
    void eightCoreSpellsAndAntiDoubleChargeGuardHold() {
        assertEquals(8, SpellCostRule.CoreSpell.values().length);
        SpellCostRule.ChargeContext ctx = new SpellCostRule.ChargeContext();
        assertFalse(ctx.transferredOnce());
        assertEquals(12, ctx.chargeOnce(50, 12));
        assertTrue(ctx.transferredOnce());
        assertEquals(0, ctx.chargeOnce(50, 12));
        assertEquals(12, ctx.chargedAmount());
    }
}
