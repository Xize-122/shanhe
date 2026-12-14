package io.github.xize122.shanhe.rules.formation;

import io.github.xize122.shanhe.rules.furnace.AlchemyFurnaceRule;
import io.github.xize122.shanhe.rules.furnace.AlchemyRecipeDef;
import io.github.xize122.shanhe.rules.furnace.FuelHeatValues;
import io.github.xize122.shanhe.rules.qi.EarthQiColumnRule;
import io.github.xize122.shanhe.rules.qi.SpiritStoneRule;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SancaiStoveAndStep6Test {
    @Test
    void manualAndAutoSancaiStoveValidateRotationsForbidMixingAndBlockSharing() {
        boolean[] fourTrue = {true, true, true, true};
        boolean[] missingOne = {true, true, false, true};

        // Manual North-South & East-West orientations
        var ns = SancaiStoveRule.evaluateFull(true, false, fourTrue, fourTrue, true, false, false, false, false);
        assertTrue(ns.valid());
        assertEquals(SancaiStoveRule.LayoutMode.MANUAL, ns.layoutMode());
        assertEquals(SancaiStoveRule.FluePattern.NORTH_SOUTH, ns.fluePattern());
        assertEquals(2, ns.resultingTier());

        var ew = SancaiStoveRule.evaluateFull(true, false, fourTrue, fourTrue, false, true, false, false, false);
        assertTrue(ew.valid());
        assertEquals(SancaiStoveRule.FluePattern.EAST_WEST, ew.fluePattern());

        // Missing corner brick, missing center campfire, missing flues
        assertEquals(SancaiStoveRule.FailureReason.MISSING_CORNER_BRICK,
                SancaiStoveRule.evaluateFull(true, false, missingOne, fourTrue, true, false, false, false, false).reason());
        assertEquals(SancaiStoveRule.FailureReason.MISSING_CENTER_CAMPFIRE,
                SancaiStoveRule.evaluateFull(false, false, fourTrue, fourTrue, true, false, false, false, false).reason());
        assertEquals(SancaiStoveRule.FailureReason.MISSING_SPIRIT_FLUES,
                SancaiStoveRule.evaluateFull(true, false, fourTrue, fourTrue, false, false, false, false, false).reason());

        // Auto 4-way rotated diagonal flues + heat boot
        var autoNwSe = SancaiStoveRule.evaluateFull(false, true, fourTrue, fourTrue, false, false, true, false, false);
        assertTrue(autoNwSe.valid());
        assertEquals(SancaiStoveRule.LayoutMode.AUTO, autoNwSe.layoutMode());
        assertEquals(SancaiStoveRule.FluePattern.NW_SE, autoNwSe.fluePattern());

        var autoNeSw = SancaiStoveRule.evaluateFull(false, true, fourTrue, fourTrue, false, false, false, true, false);
        assertTrue(autoNeSw.valid());
        assertEquals(SancaiStoveRule.FluePattern.NE_SW, autoNeSw.fluePattern());

        // Mixing half-manual and half-auto is forbidden
        var mixedBootCardinalFlue = SancaiStoveRule.evaluateFull(false, true, fourTrue, fourTrue, true, false, false, false, false);
        assertFalse(mixedBootCardinalFlue.valid());
        assertEquals(SancaiStoveRule.FailureReason.MIXED_LAYOUT_FORBIDDEN, mixedBootCardinalFlue.reason());

        var mixedCenterDiagonalFlue = SancaiStoveRule.evaluateFull(true, false, fourTrue, fourTrue, false, false, true, false, false);
        assertFalse(mixedCenterDiagonalFlue.valid());
        assertEquals(SancaiStoveRule.FailureReason.MIXED_LAYOUT_FORBIDDEN, mixedCenterDiagonalFlue.reason());

        // Shared brick/flue with another active stove is rejected
        var shared = SancaiStoveRule.evaluateFull(true, false, fourTrue, fourTrue, true, false, false, false, true);
        assertFalse(shared.valid());
        assertEquals(SancaiStoveRule.FailureReason.SHARED_BLOCK_CONFLICT, shared.reason());
    }

    @Test
    void brickBreakDowngradePreservesExperienceAndResumesHuilingWithTwoRewarmHeat() {
        AlchemyFurnaceRule furnace = new AlchemyFurnaceRule();
        // Complete 1 Nuanxi batch first so experienceCount == 1
        furnace.addFuel(36);
        assertEquals(AlchemyFurnaceRule.StartResult.STARTED, furnace.startBatch(AlchemyRecipeDef.NUANXI_POWDER, false, true));
        for (int i = 0; i < 30; i++) {
            furnace.stepRound(2, true, false);
        }
        assertEquals(1, furnace.experienceCount());
        assertTrue(furnace.takeProduct());
        assertTrue(furnace.takeBottle());
        assertEquals(AlchemyFurnaceRule.State.IDLE, furnace.state());

        // Upgrade to Tier 2 Sancai Stove, add charcoal to start Huiling Powder (54 rounds @ 9 temp, 3 qi/round)
        furnace.setFurnaceTier(2);
        furnace.addFuel(FuelHeatValues.lookup("minecraft:charcoal").heatUnits() * 3); // 6 leftover + 54 = 60
        assertEquals(AlchemyFurnaceRule.StartResult.STARTED, furnace.startBatch(AlchemyRecipeDef.HUILING_POWDER, false, true));
        furnace.adjustDamper(9);

        for (int r = 0; r < 30; r++) {
            assertEquals(3, furnace.qiNeededThisRound(false));
            furnace.stepRound(3, true, false);
        }
        assertEquals(30, furnace.roundProgress());
        assertEquals(AlchemyFurnaceRule.State.BREWING, furnace.state());

        // Break an inner refractory brick -> downgrade Tier 2 -> Tier 1 smoothly
        furnace.setFurnaceTier(1);
        assertEquals(AlchemyFurnaceRule.State.WARM_HOLD, furnace.state());
        assertEquals(1, furnace.experienceCount());
        assertEquals(30, furnace.roundProgress());
        assertTrue(furnace.needRewarmFee());
        assertEquals(0, furnace.qiNeededThisRound(false));

        // 5 rounds in warm hold with campfire bottom heat
        for (int w = 0; w < 5; w++) {
            furnace.stepRound(0, true, false);
            assertEquals(AlchemyFurnaceRule.State.WARM_HOLD, furnace.state());
        }
        assertEquals(5, furnace.warmHoldUsedRounds());

        // Rebuild brick & revalidate -> Tier 2 restored, first resume round charges +2 rewarm + 1 heat = 3
        furnace.setFurnaceTier(2);
        int heatBeforeResume = furnace.remainingHeat();
        assertEquals(3, furnace.qiNeededThisRound(false));
        furnace.stepRound(3, true, false);
        assertEquals(heatBeforeResume - 3, furnace.remainingHeat());
        assertEquals(AlchemyFurnaceRule.State.BREWING, furnace.state());
        assertEquals(31, furnace.roundProgress());

        // Remaining 23 rounds finish the batch -> total 56 heat spent (60 -> 4), outputs 2 packs of Huiling Powder
        for (int r = 0; r < 23; r++) {
            furnace.stepRound(3, true, false);
        }
        assertEquals(AlchemyFurnaceRule.State.OUTPUT_CLOGGED, furnace.state());
        assertEquals(2, furnace.outputProductCount());
        assertEquals(0, furnace.outputBottleCount()); // dry-brewed
        assertEquals(0, furnace.outputEmptyShellCount());
        assertEquals(2, furnace.experienceCount());
        assertEquals(4, furnace.remainingHeat());
    }

    @Test
    void releasePedestalDrainsFourPerRoundRefusesBottomPartialAndFullStoneCheck() {
        assertFalse(SpiritStoneRule.isFull(79));
        assertFalse(SpiritStoneRule.isFull(0));
        assertTrue(SpiritStoneRule.isFull(80));
        assertTrue(SpiritStoneRule.isPartial(40));

        ReleasePedestalRule pedestal = new ReleasePedestalRule();
        assertFalse(pedestal.insertStone(0)); // refuses empty shell
        assertTrue(pedestal.insertStone(80));
        assertFalse(pedestal.canExtractBottomShell());

        // 19 rounds at 4/round -> remaining 4 (still partial, bottom extraction strictly forbidden)
        for (int i = 0; i < 19; i++) {
            assertEquals(4, pedestal.stepRelease(10));
        }
        assertEquals(4, pedestal.stoneQi());
        assertFalse(pedestal.canExtractBottomShell());
        assertEquals(-1, pedestal.extractBottomEmptyShell());

        // Demand 2 -> remaining 2 -> demand 4 -> drains last 2 -> qi == 0 -> bottom shell unlocked
        assertEquals(2, pedestal.stepRelease(2));
        assertFalse(pedestal.canExtractBottomShell());
        assertEquals(2, pedestal.stepRelease(4));
        assertEquals(0, pedestal.stoneQi());
        assertTrue(pedestal.canExtractBottomShell());
        assertEquals(0, pedestal.extractBottomEmptyShell());
        assertFalse(pedestal.hasStone());
    }

    @Test
    void step6Ledger446QiAnd94HeatBalancesAcrossFourStonesAndTwoBrews() {
        // Reproduces docs/12-recipes.md lines 203-207:
        // Furnace has 6 heat left + 5 charcoal (90 heat) = 96 -> Huiling (54) + Foundation Pill (40) = 94 heat -> 2 left
        AlchemyFurnaceRule furnace = new AlchemyFurnaceRule();
        furnace.setFurnaceTier(2);
        furnace.addFuel(6 + FuelHeatValues.lookup("minecraft:charcoal").heatUnits() * 5);

        EarthQiColumnRule column = new EarthQiColumnRule();
        // Spirit Spring Stone draws 4 from Stone A via pedestal OR column?
        // Here Stone A (80) pays 4 for Spirit Spring Water Bottle + 54*1 to Huiling Powder = 22 left!
        ReleasePedestalRule pedestalA = new ReleasePedestalRule();
        pedestalA.insertStone(80);
        int springBottleQi = pedestalA.stepRelease(4);
        assertEquals(4, springBottleQi);

        long earthDrawn = 0;
        long stoneDrawn = springBottleQi;

        // Batch 1: Huiling Powder (54 rounds, 3 qi/round = 162 qi: 2/round from earth column + 1/round from Stone A)
        assertEquals(AlchemyFurnaceRule.StartResult.STARTED,
                furnace.startBatch(AlchemyRecipeDef.HUILING_POWDER, false, true, false));
        for (int r = 1; r <= 54; r++) {
            column.beginRound(r);
            int earth = column.drawNormal(2);
            int supplement = pedestalA.stepRelease(3 - earth);
            earthDrawn += earth;
            stoneDrawn += supplement;
            furnace.stepRound(earth + supplement, true, false);
        }
        assertEquals(22, pedestalA.stoneQi());
        assertEquals(2, furnace.takeAllProducts());
        assertEquals(AlchemyFurnaceRule.State.IDLE, furnace.state());

        // Batch 2: Foundation Aux Pill (40 rounds, 3 qi/round = 120 qi: 2/round from earth + 1/round from Stone B, plus Stones C+D = 160 catalyst)
        ReleasePedestalRule pedestalB = new ReleasePedestalRule();
        pedestalB.insertStone(80);
        assertEquals(AlchemyFurnaceRule.StartResult.STARTED,
                furnace.startBatch(AlchemyRecipeDef.FOUNDATION_AUX_PILL, false, true, false)); // sweet berries route -> 1 bottle + 2 shells
        for (int r = 55; r <= 94; r++) {
            column.beginRound(r);
            int earth = column.drawNormal(2);
            int supplement = pedestalB.stepRelease(3 - earth);
            earthDrawn += earth;
            stoneDrawn += supplement;
            furnace.stepRound(earth + supplement, true, false);
        }
        assertEquals(40, pedestalB.stoneQi());
        assertEquals(1, furnace.takeAllProducts());
        assertEquals(1, furnace.takeAllBottles()); // spring water bottle only (sweet berries return 0 bottles)
        assertEquals(2, furnace.takeAllEmptyShells()); // Stones C & D empty shells
        assertEquals(2, furnace.remainingHeat());

        // Exact accounting check: 188 earth + 58 from Stone A + 40 from Stone B + 160 Stones C&D = 446 qi;
        // Total starting pool (188 earth + 4*80 stones = 508) == 446 spent + 22 + 40 remaining!
        long catalystQi = 160;
        long totalSpent = earthDrawn + stoneDrawn + catalystQi;
        assertEquals(188, earthDrawn);
        assertEquals(446, totalSpent);
        assertEquals(earthDrawn + 4 * 80L, totalSpent + pedestalA.stoneQi() + pedestalB.stoneQi());
    }

    @Test
    void step6AssetsLootTablesRecipesAndLangExist() throws Exception {
        Path res = Path.of("src", "main", "resources");
        List<String> blocks = List.of(
                "refractory_brick", "spirit_flue", "stone_pedestal_base",
                "copper_heat_boot", "release_pedestal_single", "spirit_spring_stone"
        );
        for (String b : blocks) {
            assertTrue(Files.exists(res.resolve("assets/shanhe/blockstates/" + b + ".json")), b + " blockstate");
            assertTrue(Files.exists(res.resolve("assets/shanhe/models/block/" + b + ".json")), b + " block model");
            assertTrue(Files.exists(res.resolve("assets/shanhe/models/item/" + b + ".json")), b + " item model");
            assertTrue(Files.exists(res.resolve("assets/shanhe/textures/block/" + b + ".png")), b + " block tex");
            assertTrue(Files.exists(res.resolve("data/shanhe/loot_tables/blocks/" + b + ".json")), b + " loot table");
            String loot = Files.readString(res.resolve("data/shanhe/loot_tables/blocks/" + b + ".json"), StandardCharsets.UTF_8);
            assertFalse(loot.contains("copy_nbt"), b + " loot must not copy_nbt");
        }
        assertTrue(Files.exists(res.resolve("assets/shanhe/textures/block/release_pedestal_single_charged.png")));

        List<String> items = List.of(
                "low_spirit_stone", "spirit_spring_water_bottle", "huiling_powder", "foundation_aux_pill"
        );
        for (String it : items) {
            assertTrue(Files.exists(res.resolve("assets/shanhe/models/item/" + it + ".json")), it + " model");
            assertTrue(Files.exists(res.resolve("assets/shanhe/textures/item/" + it + ".png")), it + " tex");
        }

        List<String> recipes = List.of(
                "refractory_brick", "spirit_flue", "stone_pedestal_base",
                "copper_heat_boot", "release_pedestal_single", "spirit_spring_stone", "low_spirit_stone_shell"
        );
        for (String rec : recipes) {
            assertTrue(Files.exists(res.resolve("data/shanhe/recipes/" + rec + ".json")), rec + " recipe");
        }

        String brickRecipe = Files.readString(res.resolve("data/shanhe/recipes/refractory_brick.json"), StandardCharsets.UTF_8)
                .replaceAll("\\s+", " ");
        assertTrue(brickRecipe.contains("\"count\": 4"));
        String flueRecipe = Files.readString(res.resolve("data/shanhe/recipes/spirit_flue.json"), StandardCharsets.UTF_8)
                .replaceAll("\\s+", " ");
        assertTrue(flueRecipe.contains("\"count\": 2"));
        String shellRecipe = Files.readString(res.resolve("data/shanhe/recipes/low_spirit_stone_shell.json"), StandardCharsets.UTF_8);
        assertTrue(shellRecipe.contains("shanhe:low_spirit_stone"));

        String zh = Files.readString(res.resolve("assets/shanhe/lang/zh_cn.json"), StandardCharsets.UTF_8);
        String en = Files.readString(res.resolve("assets/shanhe/lang/en_us.json"), StandardCharsets.UTF_8);
        assertTrue(zh.contains("item.shanhe.foundation_aux_pill"));
        assertTrue(en.contains("item.shanhe.foundation_aux_pill"));
        assertTrue(zh.contains("message.shanhe.sancai_stove.formed"));
        assertTrue(en.contains("message.shanhe.sancai_stove.formed"));
    }
}
