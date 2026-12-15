package io.github.xize122.shanhe.rules.profession;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

final class M14SixArtsAnd43BlocksTest {
    @Test
    void starlightObservatoryAndLensFollowSkyLightNightThreeHopsAndOpaqueCutoff() {
        assertFalse(StarlightObservatoryRule.isValidCondition(15, false));
        assertFalse(StarlightObservatoryRule.isValidCondition(14, true));
        assertTrue(StarlightObservatoryRule.isValidCondition(15, true));
        assertEquals(0, StarlightObservatoryRule.observeTick(14, true, 100));

        StarlightObservatoryRule.BeamResult threeHops = StarlightObservatoryRule.traceLensBeam(
                100,
                List.of(
                        new StarlightObservatoryRule.HopSegment(16, false),
                        new StarlightObservatoryRule.HopSegment(16, false),
                        new StarlightObservatoryRule.HopSegment(16, false)
                )
        );
        assertTrue(threeHops.reached());
        assertEquals(73, threeHops.finalStrength()); // 100 -> 90 -> 81 -> 73
        assertEquals(3, threeHops.hopsUsed());

        StarlightObservatoryRule.BeamResult blocked = StarlightObservatoryRule.traceLensBeam(
                100,
                List.of(
                        new StarlightObservatoryRule.HopSegment(8, false),
                        new StarlightObservatoryRule.HopSegment(8, true)
                )
        );
        assertFalse(blocked.reached());
        assertEquals(0, blocked.finalStrength());

        StarlightObservatoryRule.BeamResult fourHops = StarlightObservatoryRule.traceLensBeam(
                100,
                List.of(
                        new StarlightObservatoryRule.HopSegment(4, false),
                        new StarlightObservatoryRule.HopSegment(4, false),
                        new StarlightObservatoryRule.HopSegment(4, false),
                        new StarlightObservatoryRule.HopSegment(4, false)
                )
        );
        assertFalse(fourHops.reached());
        assertEquals(0, fourHops.finalStrength());
    }

    @Test
    void talismanDeskLightningPillarAndTeleportPadEnforceStrictBoundaries() {
        TalismanDeskRule desk = new TalismanDeskRule();
        assertEquals(TalismanDeskRule.StartOutcome.REJECTED_COARSE_INK,
                desk.startCraft(true, TalismanDeskRule.InkQuality.COARSE, TalismanDeskRule.ProductType.FORMATION_FLAG, 50));
        assertEquals(TalismanDeskRule.StartOutcome.REJECTED_COARSE_INK,
                desk.startCraft(true, TalismanDeskRule.InkQuality.COARSE, TalismanDeskRule.ProductType.SEALING_TALISMAN, 50));
        assertEquals(TalismanDeskRule.StartOutcome.STARTED,
                desk.startCraft(true, TalismanDeskRule.InkQuality.COARSE, TalismanDeskRule.ProductType.PRACTICE_TALISMAN, 12));
        assertFalse(desk.advanceRound());
        assertTrue(desk.advanceRound());
        assertEquals(TalismanDeskRule.ProductType.PRACTICE_TALISMAN, desk.collect());
        assertEquals(0, TalismanDeskRule.burnToAshQiRefund());

        LightningPillarRule pillar = new LightningPillarRule();
        assertEquals(0, pillar.addRedstoneAttempt());
        assertEquals(0, pillar.storedCharge());
        assertEquals(24, pillar.addChargeAttempt(LightningPillarRule.TriggerSource.NATURAL_LIGHTNING));
        assertEquals(16, pillar.addChargeAttempt(LightningPillarRule.TriggerSource.PAID_THUNDER_SPELL));
        assertEquals(40, pillar.storedCharge());

        assertEquals(TeleportPadRule.TeleportOutcome.REFUSED_TARGET_UNLOADED,
                TeleportPadRule.evaluateTeleport(true, false, true, true, 100, 16));
        assertEquals(TeleportPadRule.TeleportOutcome.REFUSED_OBSTRUCTED_LANDING,
                TeleportPadRule.evaluateTeleport(true, true, false, true, 100, 16));
        assertEquals(TeleportPadRule.TeleportOutcome.REFUSED_NO_PERMISSION,
                TeleportPadRule.evaluateTeleport(true, true, true, false, 100, 16));
        assertEquals(TeleportPadRule.TeleportOutcome.SUCCESS,
                TeleportPadRule.evaluateTeleport(true, true, true, true, 16, 16));
    }

    @Test
    void scriptureShelfSpiritBeastNestAndPuppetWorkbenchRulesHold() {
        ScriptureShelfRule shelf = new ScriptureShelfRule();
        shelf.setOwnerId("owner-1");
        assertTrue(shelf.placeSlip(0, "SwordRouteA"));
        assertTrue(shelf.placeSlip(1, "SwordRouteB"));
        assertEquals(2, shelf.comparatorOutput());
        assertEquals(ScriptureShelfRule.AccessResult.GRANTED_READ_COPY,
                shelf.requestAccess("visitor-2", false, 0, ScriptureShelfRule.ShelfAction.READ_COPY, 10));
        assertEquals(ScriptureShelfRule.AccessResult.DENIED_TAKING_FORBIDDEN,
                shelf.requestAccess("visitor-2", false, 0, ScriptureShelfRule.ShelfAction.TAKE_ORIGINAL, 50));
        assertNull(shelf.takeOriginal("visitor-2", false, 0));
        assertEquals("SwordRouteA", shelf.takeOriginal("owner-1", false, 0));
        assertEquals(1, shelf.comparatorOutput());

        SpiritBeastNestRule nest = new SpiritBeastNestRule();
        assertTrue(nest.feedGrainCake(true));
        for (int i = 0; i < 59; i++) {
            assertFalse(nest.tickRound());
        }
        assertTrue(nest.tickRound());
        assertEquals(1, nest.stamina());

        PuppetWorkbenchRule bench = new PuppetWorkbenchRule(2);
        assertEquals(PuppetWorkbenchRule.WorkStatus.EXECUTED, bench.stepWork(true, true, true));
        assertEquals(1, bench.toolDurability());
        assertEquals(PuppetWorkbenchRule.WorkStatus.HALTED_OBSTACLE, bench.stepWork(true, true, false));
        assertTrue(bench.isHalted());
        assertEquals(PuppetWorkbenchRule.WorkStatus.HALTED_UNAUTHORIZED, bench.stepWork(true, false, true));
        assertEquals(1, bench.completedOps());
    }

    @Test
    void m14AssetsRecipesAndLootTablesMatchSpec() throws Exception {
        String[] blocks = {
                "starlight_lens", "observatory_armillary", "talisman_desk", "puppet_workbench",
                "spirit_beast_nest", "scripture_shelf", "lightning_pillar", "teleport_pad",
                "budding_spirit_rock", "vein_core", "spirit_cluster"
        };
        for (String id : blocks) {
            assertTrue(Files.exists(Path.of("src/main/resources/assets/shanhe/textures/block/" + id + ".png")), id);
            assertTrue(Files.exists(Path.of("src/main/resources/assets/shanhe/blockstates/" + id + ".json")), id);
            assertTrue(Files.exists(Path.of("src/main/resources/assets/shanhe/models/block/" + id + ".json")), id);
            assertTrue(Files.exists(Path.of("src/main/resources/data/shanhe/loot_tables/blocks/" + id + ".json")), id);
        }
        String[] items = {
                "coarse_spirit_ink", "copper_lamp_cup", "frost_jade_chip",
                "twin_tone_bell", "grain_cake", "beast_repellent_incense", "plain_wood_pouch"
        };
        for (String id : items) {
            assertTrue(Files.exists(Path.of("src/main/resources/assets/shanhe/textures/item/" + id + ".png")), id);
            assertTrue(Files.exists(Path.of("src/main/resources/assets/shanhe/models/item/" + id + ".json")), id);
            assertTrue(Files.exists(Path.of("src/main/resources/data/shanhe/recipes/" + id + ".json")), id);
        }
        assertTrue(Files.exists(Path.of("src/main/resources/assets/shanhe/textures/item/practice_talisman.png")));
        assertTrue(Files.exists(Path.of("src/main/resources/assets/shanhe/models/item/practice_talisman.json")));
        assertFalse(Files.exists(Path.of("src/main/resources/data/shanhe/recipes/practice_talisman.json")),
                "Practice Talisman must be crafted on Talisman Desk (12 qi, 2 rounds), not free on crafting table");
        String buddingLoot = Files.readString(Path.of("src/main/resources/data/shanhe/loot_tables/blocks/budding_spirit_rock.json"));
        assertTrue(buddingLoot.contains("\"pools\": []"), "Budding spirit rock must drop nothing even with Silk Touch");
        String clusterLoot = Files.readString(Path.of("src/main/resources/data/shanhe/loot_tables/blocks/spirit_cluster.json"));
        assertTrue(clusterLoot.contains("\"stage\": \"3\""));
        assertTrue(clusterLoot.contains("{qi:80}"));
    }
}
