package io.github.xize122.shanhe.rules.formation;

import io.github.xize122.shanhe.rules.furnace.AlchemyFurnaceRule;
import io.github.xize122.shanhe.rules.furnace.AlchemyRecipeDef;
import io.github.xize122.shanhe.rules.furnace.ForgingFurnaceRule;
import io.github.xize122.shanhe.rules.furnace.ForgingRecipeDef;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class M12Tier3MultiblocksTest {
    @Test
    void baguaAltarValidatesTier3DowngradesSmoothlyToTier2AndGrantsPureCraftMasteryResonance() {
        boolean[] fourTrue = {true, true, true, true};
        var s2 = SancaiStoveRule.evaluateFull(true, false, fourTrue, fourTrue, true, false, false, false, false);
        assertTrue(s2.valid());

        Set<BaguaAltarRule.WingType> pure3 = EnumSet.of(
                BaguaAltarRule.WingType.REHEAT_WING,
                BaguaAltarRule.WingType.FROST_DEW_WING,
                BaguaAltarRule.WingType.REDSTONE_VALVE_WING
        );
        var b3 = BaguaAltarRule.evaluate(s2, 4, 8, 4, 4, 4, false, pure3);
        assertTrue(b3.validTier3());
        assertEquals(3, b3.resultingTier());
        assertEquals(1, b3.overheatGraceBonus());

        // Mixed wings (< 3 pure craft) yield 0 overheat bonus
        Set<BaguaAltarRule.WingType> mixed = EnumSet.of(
                BaguaAltarRule.WingType.REHEAT_WING,
                BaguaAltarRule.WingType.STARLIGHT_CROWN
        );
        var bMixed = BaguaAltarRule.evaluate(s2, 4, 8, 4, 4, 4, false, mixed);
        assertEquals(0, bMixed.overheatGraceBonus());

        // Outer ring loss smoothly downgrades Tier 3 -> Tier 2 (NEVER crashes straight to Tier 1)
        var downgraded2 = BaguaAltarRule.evaluate(s2, 3, 8, 4, 4, 4, false, pure3);
        assertFalse(downgraded2.validTier3());
        assertEquals(2, downgraded2.resultingTier());

        // Pure-Craft Mastery Resonance gives +1 overheat grace round (4 instead of 3) and NEVER doubles output!
        AlchemyFurnaceRule altar = new AlchemyFurnaceRule();
        altar.setFurnaceTier(3);
        altar.setExtraOverheatGrace(b3.overheatGraceBonus());
        altar.addFuel(80);
        assertEquals(AlchemyFurnaceRule.StartResult.STARTED, altar.startBatch(AlchemyRecipeDef.NINGYING_DEW, false, true));
        altar.adjustDamper(15); // overheat!
        altar.stepRound(4, true, false);
        altar.stepRound(4, true, false);
        altar.stepRound(4, true, false);
        assertFalse(altar.outputReadyDregs()); // still alive at 3rd round due to +1 grace!
        altar.stepRound(4, true, false);
        assertTrue(altar.outputReadyDregs()); // ruined on 4th overheat round
    }

    @Test
    void xuanhuoForgeAllowsSingleSpiritGoldAt11RequiresTier3ForStarIronAndSmoothlyDowngrades() {
        ForgingFurnaceRule forge = new ForgingFurnaceRule();
        assertEquals(11, forge.maxSupportedTemp());
        forge.addFuel(50);

        // Single-block Tier 1 smelts raw spirit gold ore @ temp 11 cleanly (does NOT gatekeep behind Tier 3!)
        assertTrue(forge.startBatch(ForgingRecipeDef.SPIRIT_GOLD_INGOT, false));
        forge.adjustTemp(11);
        for (int i = 0; i < 12; i++) {
            forge.stepRound(3);
        }
        assertEquals(ForgingRecipeDef.SPIRIT_GOLD_INGOT.id(), forge.takeOutputRecipeId());

        // Tier 1 refuses temp 12 Star Iron
        assertFalse(forge.startBatch(ForgingRecipeDef.STAR_IRON_INGOT, false));

        // Xuanhuo Tier 3 validates 3 -> 2 -> 1 smooth steps and allows 12-temp Star Iron
        assertEquals(3, XuanhuoForgeRule.evaluate(true, 4, 4, true, 4, 4, 8, 6, 4, true, false).resultingTier());
        assertEquals(2, XuanhuoForgeRule.evaluate(true, 4, 4, true, 1, 3, 8, 4, 4, true, false).resultingTier());
        assertEquals(1, XuanhuoForgeRule.evaluate(true, 3, 4, true, 1, 3, 8, 4, 4, true, false).resultingTier());

        forge.setFurnaceTier(3);
        assertEquals(15, forge.maxSupportedTemp());
        assertTrue(forge.startBatch(ForgingRecipeDef.STAR_IRON_INGOT, false));
        for (int i = 0; i < 8; i++) {
            forge.stepRound(3);
        }
        assertEquals(ForgingRecipeDef.STAR_IRON_INGOT.id(), forge.takeOutputRecipeId());
    }

    @Test
    void m12AssetsExist() {
        Path res = Path.of("src", "main", "resources");
        for (String it : List.of("ningying_dew", "quench_body_elixir", "raw_spirit_gold_ore", "raw_star_iron_ore")) {
            assertTrue(Files.exists(res.resolve("assets/shanhe/models/item/" + it + ".json")), it);
            assertTrue(Files.exists(res.resolve("assets/shanhe/textures/item/" + it + ".png")), it);
        }
    }
}
