package io.github.xize122.shanhe.rules.sword;

/**
 * Pure rule for double-track artifact maintenance, reforge, and Golden Core consecration:
 * - Reaching 0 durability degrades to a blunt damaged embryo (cannot be wiped or fixed by Mending).
 * - Preserves vanilla enchantments, RepairCost anvil penalty, artifactUid, and historyMarks across all steps.
 * - Repairing damaged Artifact embryo -> 450 durability (1 spirit_copper_ingot + 20 qi, 6 rounds @ 9).
 * - Upgrading Artifact -> Spirit-tier -> 900 durability, 2 inscription slots (2 star_iron_ingot + 90 qi, 30 rounds @ 12 + quench 12->4).
 * - Golden Core consecration -> Fabao-tier 1400 durability, 3 inscription slots (3 star_iron_ingot + spring water + 240 qi, 60 rounds).
 */
public final class ArtifactReforgeRule {
    public record ArtifactState(
            String artifactUid,
            int grade,          // 1=Artifact, 2=Spirit, 3=Fabao
            int maxDurability,  // 450 -> 900 -> 1400
            int durability,     // 0 when damaged embryo
            boolean damagedEmbryo,
            int inscriptionSlots,
            int repairCost,
            String enchantments,
            int historyMarks
    ) {}

    private ArtifactReforgeRule() {}

    public static boolean acceptsVanillaMending(ArtifactState state) {
        return state != null && !state.damagedEmbryo() && state.durability() > 0;
    }

    public static ArtifactState hitDurability(ArtifactState state, int loss) {
        if (state == null || loss <= 0) return state;
        int nextDur = Math.max(0, state.durability() - loss);
        boolean damaged = state.damagedEmbryo() || nextDur == 0;
        return new ArtifactState(
                state.artifactUid(), state.grade(), state.maxDurability(),
                nextDur, damaged, state.inscriptionSlots(),
                state.repairCost(), state.enchantments(), state.historyMarks()
        );
    }

    public static ArtifactState repairDamagedArtifactEmbryo(ArtifactState state, int ingotsProvided, int qiPaid, int temp) {
        if (state == null || !state.damagedEmbryo() || ingotsProvided < 1 || qiPaid < 20 || temp < 9) {
            return null;
        }
        return new ArtifactState(
                state.artifactUid(), state.grade(), state.maxDurability(),
                state.maxDurability(), false, state.inscriptionSlots(),
                state.repairCost(), state.enchantments(), state.historyMarks() + 1
        );
    }

    public static ArtifactState upgradeToSpiritTier(ArtifactState state, int starIronIngots, int qiPaid, int peakTemp, boolean quenchedCleanly) {
        if (state == null || state.damagedEmbryo() || state.grade() >= 2
                || starIronIngots < 2 || qiPaid < 90 || peakTemp < 12 || !quenchedCleanly) {
            return null;
        }
        return new ArtifactState(
                state.artifactUid(), 2, 900, 900, false, 2,
                state.repairCost(), state.enchantments(), state.historyMarks() + 1
        );
    }

    public static ArtifactState consecrateGoldenCore(ArtifactState state, int starIronIngots, int springWaterBottles, int qiPaid) {
        if (state == null || state.damagedEmbryo() || state.grade() < 2
                || starIronIngots < 3 || springWaterBottles < 1 || qiPaid < 240) {
            return null;
        }
        return new ArtifactState(
                state.artifactUid(), 3, 1400, 1400, false, 3,
                state.repairCost(), state.enchantments(), state.historyMarks() + 1
        );
    }
}
