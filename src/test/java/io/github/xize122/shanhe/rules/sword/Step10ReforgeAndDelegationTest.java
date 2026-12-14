package io.github.xize122.shanhe.rules.sword;

import io.github.xize122.shanhe.rules.qi.Realm;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class Step10ReforgeAndDelegationTest {
    @Test
    void damagedEmbryoRefusesMendingAndPreservesRepairCostAcrossUpgradeAndConsecration() {
        var fresh = new ArtifactReforgeRule.ArtifactState("uid-99", 1, 450, 450, false, 1, 3, "sharpness:3,mending:1", 0);
        assertTrue(ArtifactReforgeRule.acceptsVanillaMending(fresh));

        // Breaking to 0 durability leaves blunt damaged embryo; Mending strictly rejects it
        var broken = ArtifactReforgeRule.hitDurability(fresh, 500);
        assertEquals(0, broken.durability());
        assertTrue(broken.damagedEmbryo());
        assertFalse(ArtifactReforgeRule.acceptsVanillaMending(broken));
        assertEquals(3, broken.repairCost());

        // Anvil repair with 1 spirit copper + 20 qi @ 9 temp -> restores 450 & keeps RepairCost=3 + enchants
        var repaired = ArtifactReforgeRule.repairDamagedArtifactEmbryo(broken, 1, 20, 9);
        assertNotNull(repaired);
        assertFalse(repaired.damagedEmbryo());
        assertEquals(450, repaired.durability());
        assertEquals(3, repaired.repairCost());
        assertEquals("sharpness:3,mending:1", repaired.enchantments());
        assertEquals(1, repaired.historyMarks());

        // Spirit-tier upgrade (2 star iron + 90 qi @ 12 temp + clean quench) -> 900 max, 2 slots, still keeps RepairCost=3!
        var spirit = ArtifactReforgeRule.upgradeToSpiritTier(repaired, 2, 90, 12, true);
        assertNotNull(spirit);
        assertEquals(2, spirit.grade());
        assertEquals(900, spirit.maxDurability());
        assertEquals(2, spirit.inscriptionSlots());
        assertEquals(3, spirit.repairCost());
        assertEquals(2, spirit.historyMarks());

        // Golden Core consecration (3 star iron + spring water + 240 qi) -> 1400 max, 3 slots, RepairCost=3 preserved
        var consec = ArtifactReforgeRule.consecrateGoldenCore(spirit, 3, 1, 240);
        assertNotNull(consec);
        assertEquals(3, consec.grade());
        assertEquals(1400, consec.maxDurability());
        assertEquals(3, consec.inscriptionSlots());
        assertEquals("uid-99", consec.artifactUid());
        assertEquals(3, consec.repairCost());
    }

    @Test
    void goldenCoreFiveRoundPatrolSpends14Of24HaltsOnRevokeOrObstacleWithoutCloningAndRecovers() {
        UniqueArtifactLedger ledger = new UniqueArtifactLedger();
        var created = ledger.registerNew("uid-sword-1", "player-a");
        var onRack = ledger.transition("uid-sword-1", created.generation(), UniqueArtifactLedger.State.ON_RACK, "rack");

        SwordRackRule rack = new SwordRackRule();
        rack.placeSword("uid-sword-1", onRack.generation(), "player-a");
        assertEquals(24, rack.chargeExternalQi(24));

        List<SwordPathRule.Waypoint> route = List.of(
                new SwordPathRule.Waypoint(1, 0, 0),
                new SwordPathRule.Waypoint(2, 0, 0),
                new SwordPathRule.Waypoint(3, 0, 0),
                new SwordPathRule.Waypoint(3, 0, 1),
                new SwordPathRule.Waypoint(2, 0, 1)
        );

        // Patrol 1: 4 base + 5*2 = 14 spent -> 10 remaining, returns to rack (comparator 15)
        var firstPatrol = SwordDelegationRule.executePatrol(Realm.GOLDEN_CORE, rack, ledger, route, 5, true, 0);
        assertEquals(SwordDelegationRule.Status.COMPLETED, firstPatrol.status());
        assertEquals(5, firstPatrol.completedRounds());
        assertEquals(14, firstPatrol.qiSpent());
        assertEquals(10, firstPatrol.remainingRackQi());
        assertEquals(15, firstPatrol.comparatorOutput());

        // Patrol 2 without topping up >= 4: 10 qi only supports base(4) + 3 rounds = 10 -> halts cleanly!
        var secondShort = SwordDelegationRule.executePatrol(Realm.GOLDEN_CORE, rack, ledger, route, 5, true, 0);
        assertEquals(SwordDelegationRule.Status.HALTED_IN_FIELD, secondShort.status());
        assertEquals(3, secondShort.completedRounds());
        assertEquals(8, secondShort.comparatorOutput());
        assertTrue(rack.hasSword()); // never clones replacement sword on rack
        assertTrue(rack.outOnPatrol());

        // Recover back onto rack after obstacle cleared, recharge 14 qi, then revoke authority mid-patrol
        var recovered = ledger.transition("uid-sword-1", ledger.get("uid-sword-1").generation(), UniqueArtifactLedger.State.ON_RACK, "rack");
        assertTrue(rack.returnFromPatrol("uid-sword-1", recovered.generation()));
        assertEquals(15, rack.comparatorOutput());
        rack.chargeExternalQi(14);
        var revoked = SwordDelegationRule.executePatrol(Realm.GOLDEN_CORE, rack, ledger, route, 5, false, 0);
        assertEquals(SwordDelegationRule.Status.HALTED_IN_FIELD, revoked.status());
        assertEquals(8, revoked.comparatorOutput());
    }

    @Test
    void step10AssetsRecipesAndLootExist() throws Exception {
        Path res = Path.of("src", "main", "resources");
        for (String b : List.of("spirit_gold_base", "spirit_copper_wire", "forging_anvil", "spring_quench_trough")) {
            assertTrue(Files.exists(res.resolve("assets/shanhe/blockstates/" + b + ".json")), b);
            assertTrue(Files.exists(res.resolve("assets/shanhe/models/block/" + b + ".json")), b);
            assertTrue(Files.exists(res.resolve("assets/shanhe/textures/block/" + b + ".png")), b);
            String loot = Files.readString(res.resolve("data/shanhe/loot_tables/blocks/" + b + ".json"), StandardCharsets.UTF_8);
            assertFalse(loot.contains("copy_nbt"), b);
            assertTrue(Files.exists(res.resolve("data/shanhe/recipes/" + b + ".json")), b + " recipe");
        }
        for (String it : List.of("spirit_gold_ingot", "star_iron_ingot")) {
            assertTrue(Files.exists(res.resolve("assets/shanhe/models/item/" + it + ".json")), it);
            assertTrue(Files.exists(res.resolve("assets/shanhe/textures/item/" + it + ".png")), it);
        }
    }
}
