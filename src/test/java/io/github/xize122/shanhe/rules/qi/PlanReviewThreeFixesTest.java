package io.github.xize122.shanhe.rules.qi;

import io.github.xize122.shanhe.rules.formation.DualReleasePedestalRule;
import io.github.xize122.shanhe.rules.formation.ReleasePedestalRule;
import io.github.xize122.shanhe.rules.furnace.AlchemyFurnaceRule;
import io.github.xize122.shanhe.rules.furnace.AlchemyRecipeDef;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PlanReviewThreeFixesTest {
    private static CultivationLedger foundationPeakLedger() {
        CultivationLedger ledger = new CultivationLedger();
        ledger.completeFirstInduction(8);
        ledger.setMeditating(true);
        for (int i = 0; i < 45; i++) {
            for (int tick = 0; tick < 60; tick++) {
                ledger.advanceRound(2, true, true);
            }
        }
        ledger.setPersonalQi(60);
        FoundationBreakthroughRule.attempt(ledger, true, true);
        assertEquals(Realm.FOUNDATION, ledger.realm());
        return ledger;
    }

    @Test
    void personalGuaranteeDoesNotLeakIntoPublicEarthQiColumn() {
        QiLampRule lamp = new QiLampRule();
        lamp.startGathering();

        // Simulate depleted public earth qi (0 granted each round -> 1/round personal breathing guarantee for 12 rounds)
        for (long r = 1; r <= 12; r++) {
            lamp.stepRound(0, true);
        }
        assertTrue(lamp.isReadyToComplete());
        assertEquals(0, lamp.publicContributedQi());

        QiLampRule.InductionResult done = lamp.tryCompleteInduction();
        assertEquals(0, done.returnedToWorld(), "Personal breathing guarantee must NEVER return qi to public earth column");
        assertEquals(8, done.grantedPersonalResidual());

        // Snapshot round-trip preserves partial public vs guarantee split:
        // Rounds 1-3: 6 public qi; rounds 4-9: 6 personal guarantee qi => total 12, public 6 <= 8 => 0 returned
        QiLampRule mixed = new QiLampRule();
        mixed.startGathering();
        for (int r = 1; r <= 3; r++) {
            mixed.stepRound(2, true);
        }
        for (int r = 4; r <= 9; r++) {
            mixed.stepRound(0, true);
        }
        QiLampRule reloaded = QiLampRule.fromSnapshot(mixed.toSnapshot());
        assertEquals(6, reloaded.publicContributedQi());
        QiLampRule.InductionResult mixedDone = reloaded.tryCompleteInduction();
        assertEquals(0, mixedDone.returnedToWorld());
        assertEquals(8, mixedDone.grantedPersonalResidual());

        // 5 rounds public (10) + 2 rounds guarantee (2) => 12 total, 10 public => returns 2 (never returns guarantee qi)
        QiLampRule partialReturn = new QiLampRule();
        partialReturn.startGathering();
        for (int r = 1; r <= 5; r++) partialReturn.stepRound(2, true);
        for (int r = 6; r <= 7; r++) partialReturn.stepRound(0, true);
        QiLampRule.InductionResult partialDone = partialReturn.tryCompleteInduction();
        assertEquals(2, partialDone.returnedToWorld());
        assertEquals(8, partialDone.grantedPersonalResidual());
    }

    @Test
    void sharedRoundQiSettlementMatchesAllSixtyRoundGoldenCoreScenarios() {
        // 1) Baseline (no rescue stone, no overdrive): pillar hits 130 (r20), 70 (r40), 21 (r47), 0 (r50),
        //    fails atomically at r51 without starving furnace (furnace still completes at r54).
        EarthQiColumnRule col1 = new EarthQiColumnRule();
        VeinAndValveRule vein1 = new VeinAndValveRule();
        QiPillarRule pillar1 = new QiPillarRule(110);
        GoldenCoreBreakthroughRule gc1 = new GoldenCoreBreakthroughRule();
        CultivationLedger led1 = foundationPeakLedger();
        gc1.startChallenge(led1, true);
        AlchemyFurnaceRule furn1 = new AlchemyFurnaceRule();
        furn1.setFurnaceTier(2);
        furn1.addFuel(60);
        furn1.startBatch(AlchemyRecipeDef.HUILING_POWDER, false, true);

        int pillarAt20 = -1, pillarAt40 = -1, pillarAt47 = -1, pillarAt50 = -1;
        for (int r = 1; r <= 60; r++) {
            col1.beginRound(r);
            List<EarthQiDistributor.ConsumerDemand> demands = new ArrayList<>();
            int furnNeed = r <= 54 ? furn1.qiNeededThisRound(false) : 0;
            if (furnNeed > 0) demands.add(new EarthQiDistributor.ConsumerDemand("AF:1", furnNeed));
            int gcNeed = gc1.currentRoundDemand();
            if (gcNeed > 0) demands.add(new EarthQiDistributor.ConsumerDemand("GC:1", gcNeed));

            Map<String, Integer> grants = new LinkedHashMap<>(EarthQiDistributor.distribute(col1, demands, r));
            RoundQiSettlementRule.settleLocalProviders(
                    col1, demands, grants,
                    List.of(new RoundQiSettlementRule.VeinHandle(1L, vein1, false)),
                    List.<RoundQiSettlementRule.DualPedestalHandle>of(),
                    List.<RoundQiSettlementRule.SinglePedestalHandle>of(),
                    List.of(pillar1), List.of(pillar1), r
            );

            if (r <= 54) {
                furn1.stepRound(grants.getOrDefault("AF:1", 0), true, false);
            }
            if (gc1.status() == GoldenCoreBreakthroughRule.Status.IN_PROGRESS) {
                gc1.stepRound(grants.getOrDefault("GC:1", 0), led1);
            }
            if (r == 20) pillarAt20 = pillar1.storage();
            if (r == 40) pillarAt40 = pillar1.storage();
            if (r == 47) pillarAt47 = pillar1.storage();
            if (r == 50) pillarAt50 = pillar1.storage();
        }
        assertEquals(130, pillarAt20);
        assertEquals(70, pillarAt40);
        assertEquals(21, pillarAt47);
        assertEquals(0, pillarAt50);
        assertEquals(GoldenCoreBreakthroughRule.Status.FAILED_SHORTFALL, gc1.status());
        assertEquals(50, gc1.completedRounds());
        assertEquals(2, furn1.outputProductCount(), "Furnace must still complete 2 huiling powder at r54 when r51 GC aborts");

        // 2) Single-slot rescue stone inserted at round 48 -> both succeed, stone left 28, pillar left 0
        EarthQiColumnRule col2 = new EarthQiColumnRule();
        VeinAndValveRule vein2 = new VeinAndValveRule();
        QiPillarRule pillar2 = new QiPillarRule(110);
        ReleasePedestalRule pedestal2 = new ReleasePedestalRule(false, 0, 0L);
        GoldenCoreBreakthroughRule gc2 = new GoldenCoreBreakthroughRule();
        CultivationLedger led2 = foundationPeakLedger();
        gc2.startChallenge(led2, true);
        AlchemyFurnaceRule furn2 = new AlchemyFurnaceRule();
        furn2.setFurnaceTier(2);
        furn2.addFuel(60);
        furn2.startBatch(AlchemyRecipeDef.HUILING_POWDER, false, true);

        for (int r = 1; r <= 60; r++) {
            if (r == 48) {
                assertTrue(pedestal2.insertStone(80));
            }
            col2.beginRound(r);
            List<EarthQiDistributor.ConsumerDemand> demands = new ArrayList<>();
            int furnNeed = r <= 54 ? furn2.qiNeededThisRound(false) : 0;
            if (furnNeed > 0) demands.add(new EarthQiDistributor.ConsumerDemand("AF:1", furnNeed));
            int gcNeed = gc2.currentRoundDemand();
            if (gcNeed > 0) demands.add(new EarthQiDistributor.ConsumerDemand("GC:1", gcNeed));

            Map<String, Integer> grants = new LinkedHashMap<>(EarthQiDistributor.distribute(col2, demands, r));
            RoundQiSettlementRule.settleLocalProviders(
                    col2, demands, grants,
                    List.of(new RoundQiSettlementRule.VeinHandle(1L, vein2, false)),
                    List.<RoundQiSettlementRule.DualPedestalHandle>of(),
                    List.of(new RoundQiSettlementRule.SinglePedestalHandle(pedestal2, 4)),
                    List.of(pillar2), List.of(pillar2), r
            );
            if (r <= 54) furn2.stepRound(grants.getOrDefault("AF:1", 0), true, false);
            gc2.stepRound(grants.getOrDefault("GC:1", 0), led2);
        }
        assertEquals(GoldenCoreBreakthroughRule.Status.SUCCEEDED, gc2.status());
        assertEquals(2, furn2.outputProductCount());
        assertEquals(0, pillar2.storage());
        assertEquals(28, pedestal2.stoneQi());

        // 3) Failing GC pre-check must NOT waste loaded spirit stone or pillar storage when insufficient
        EarthQiColumnRule col3 = new EarthQiColumnRule();
        QiPillarRule pillar3 = new QiPillarRule(1);
        ReleasePedestalRule partialStone = new ReleasePedestalRule(true, 1, 0L); // max supply = 2 + 1 + 1 = 4 < 12!
        GoldenCoreBreakthroughRule gc3 = new GoldenCoreBreakthroughRule();
        CultivationLedger led3 = foundationPeakLedger();
        gc3.startChallenge(led3, true);
        for (int r = 1; r <= 40; r++) {
            gc3.stepRound(r <= 20 ? 4 : 8, led3); // advance to round 41 (cost 12)
        }
        col3.beginRound(41);
        List<EarthQiDistributor.ConsumerDemand> r41Demands = List.of(new EarthQiDistributor.ConsumerDemand("GC:1", 12));
        Map<String, Integer> grants3 = new LinkedHashMap<>(EarthQiDistributor.distribute(col3, r41Demands, 41));
        RoundQiSettlementRule.settleLocalProviders(
                col3, r41Demands, grants3,
                List.<RoundQiSettlementRule.VeinHandle>of(),
                List.<RoundQiSettlementRule.DualPedestalHandle>of(),
                List.of(new RoundQiSettlementRule.SinglePedestalHandle(partialStone, 4)),
                List.of(pillar3), List.of(pillar3), 41
        );
        gc3.stepRound(grants3.getOrDefault("GC:1", 0), led3);
        assertEquals(GoldenCoreBreakthroughRule.Status.FAILED_SHORTFALL, gc3.status());
        assertEquals(1, partialStone.stoneQi(), "Partial stone must NOT be drained when GC cannot succeed");
        assertEquals(1, pillar3.storage(), "Partial pillar must NOT be drained when GC cannot succeed");
    }

    @Test
    void batchAAssetsTexturesAndSoundsJsonAreValid() throws IOException {
        Path res = Path.of("src", "main", "resources", "assets", "shanhe");
        String sounds = Files.readString(res.resolve("sounds.json"));
        assertTrue(sounds.contains("\"type\": \"event\""));
        assertTrue(sounds.contains("minecraft:block.amethyst_block.chime"));
        assertTrue(sounds.contains("minecraft:entity.player.attack.sweep"));
        assertFalse(sounds.contains("block/amethyst_block/chime"));

        String pillarBs = Files.readString(res.resolve("blockstates/qi_pillar.json"));
        assertTrue(pillarBs.contains("facing=west,fill_level=4"));
        String furnaceBs = Files.readString(res.resolve("blockstates/alchemy_furnace.json"));
        assertTrue(furnaceBs.contains("facing=south,heat_band=5"));
        String lampBs = Files.readString(res.resolve("blockstates/qi_lamp.json"));
        assertTrue(lampBs.contains("qi_lamp_gathering_2"));

        String[] requiredBlockModels = {
                "meditation_mat.json", "meditation_mat_occupied.json",
                "qi_lamp_0.json", "qi_lamp_3.json", "qi_lamp_gathering_0.json", "qi_lamp_gathering_2.json",
                "alchemy_furnace_0.json", "alchemy_furnace_5.json",
                "qi_pillar.json", "qi_pillar_0.json", "qi_pillar_4.json"
        };
        for (String m : requiredBlockModels) {
            assertTrue(Files.exists(res.resolve("models/block/" + m)), "Missing model: " + m);
        }

        String[] textures16 = {
                "textures/block/meditation_mat_top.png",
                "textures/block/meditation_mat_occupied.png",
                "textures/block/meditation_mat_side.png",
                "textures/block/qi_lamp_wood.png",
                "textures/block/qi_lamp_charcoal.png",
                "textures/block/qi_lamp_core_off.png",
                "textures/block/qi_lamp_core_low.png",
                "textures/block/qi_lamp_core_high.png",
                "textures/block/qi_lamp_core_full.png",
                "textures/item/copper_lamp_cup.png",
                "textures/block/alchemy_furnace_body.png",
                "textures/block/alchemy_furnace_top.png",
                "textures/block/alchemy_furnace_front_0.png",
                "textures/block/alchemy_furnace_front_5.png",
                "textures/block/qi_pillar.png",
                "textures/block/qi_pillar_valve.png",
                "textures/block/qi_pillar_jade_empty.png",
                "textures/block/qi_pillar_jade_full.png",
                "textures/item/plain_iron_sword.png",
                "textures/item/plain_iron_sword_spirit.png",
                "textures/item/plain_iron_sword_fabao.png",
                "textures/item/plain_iron_sword_damaged.png"
        };
        for (String t : textures16) {
            Path tp = res.resolve(t);
            assertTrue(Files.exists(tp), "Missing 16x16 texture: " + tp);
            BufferedImage img = ImageIO.read(tp.toFile());
            assertNotNull(img);
            assertEquals(16, img.getWidth(), t + " width");
            assertEquals(16, img.getHeight(), t + " height");
        }

        // Batch A reference sheets stay in code-handoff/art/batch-a/, NOT in src/main/resources
        Path batchA = Path.of("code-handoff", "art", "batch-a");
        assertTrue(Files.exists(batchA.resolve("batch_a_orthographic_sheet.png")));
        assertTrue(Files.exists(batchA.resolve("batch_a_material_swatches.png")));
        assertTrue(Files.exists(batchA.resolve("batch_a_pixel_audit.png")));
        assertFalse(Files.exists(res.resolve("textures/batch_a_orthographic_sheet.png")));
    }
}
