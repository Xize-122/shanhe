package io.github.xize122.shanhe.rules.furnace;

import io.github.xize122.shanhe.rules.sword.UniqueArtifactLedger;
import org.junit.jupiter.api.Test;

import java.util.EnumSet;

import static org.junit.jupiter.api.Assertions.*;

class Step11PublicFurnacePolicyTest {
    @Test
    void visitorPermissionsEnforceTempInsertVsExtractRevokeAndAtomicDeliveryCommit() {
        FurnaceAccessPolicy policy = new FurnaceAccessPolicy();
        policy.bindOwner("owner-a");
        policy.grantVisitor("visitor-b", EnumSet.of(
                FurnaceAccessPolicy.Permission.VIEW,
                FurnaceAccessPolicy.Permission.INSERT_MATERIALS,
                FurnaceAccessPolicy.Permission.ADJUST_TEMP
        ));
        policy.setDesignatedOutputOwner("owner-a");

        // Visitor can insert materials & adjust damper, CANNOT extract outputs or toggle extraction
        assertTrue(policy.hasPermission("visitor-b", FurnaceAccessPolicy.Permission.INSERT_MATERIALS));
        assertTrue(policy.hasPermission("visitor-b", FurnaceAccessPolicy.Permission.ADJUST_TEMP));
        assertFalse(policy.canExtractOutput("visitor-b"));
        assertTrue(policy.canExtractOutput("owner-a"));

        // Owner revokes visitor: visitor immediately loses temp & insert permissions while owner keeps running paid batch
        policy.revokeVisitor("visitor-b");
        assertFalse(policy.hasPermission("visitor-b", FurnaceAccessPolicy.Permission.ADJUST_TEMP));
        assertFalse(policy.hasPermission("visitor-b", FurnaceAccessPolicy.Permission.INSERT_MATERIALS));

        AlchemyFurnaceRule furnace = new AlchemyFurnaceRule();
        furnace.addFuel(36);
        assertEquals(AlchemyFurnaceRule.StartResult.STARTED, furnace.startBatch(AlchemyRecipeDef.NUANXI_POWDER, false, true));
        for (int i = 0; i < 30; i++) {
            furnace.stepRound(2, true, false);
        }
        assertTrue(furnace.outputReadyProduct());

        // Atomic single delivery commit: survives hopper disconnect / reload without refunding or double-delivering
        assertTrue(policy.commitOutputOnce("batch-100", "chest-east"));
        assertFalse(policy.commitOutputOnce("batch-100", "chest-east"));

        FurnaceAccessPolicy reloaded = FurnaceAccessPolicy.fromSnapshot(policy.toSnapshot());
        assertTrue(reloaded.isReceiptCommitted("batch-100"));
        assertFalse(reloaded.commitOutputOnce("batch-100", "chest-east"));

        // Personal bonded sword in UniqueArtifactLedger stays private to original owner regardless of furnace grants
        UniqueArtifactLedger swordLedger = new UniqueArtifactLedger();
        var sword = swordLedger.registerNew("bonded-sword-1", "owner-a");
        assertEquals("owner-a", sword.holderId());
        assertEquals("owner-a", swordLedger.get("bonded-sword-1").holderId());
    }
}
