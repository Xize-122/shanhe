package io.github.xize122.shanhe.rules.formation;

import java.util.EnumSet;
import java.util.Set;

/**
 * Pure validation rule for Tier-3 Bagua Alchemy Altar (5x5x3 八卦丹台):
 * - Wraps an intact Tier-2 Sancai Stove at its center.
 * - Requires outer 5x5 Y=-1 ring: 4 spirit_gold_base corners, 8 stone/slate/blackstone brick edges.
 * - Requires outer 5x5 Y=0 & Y=+1: 4 spirit_copper_wire, 4 upper refractory_brick, 4 upper spirit_flue.
 * - Supports 4 modular wing slots; >= 3 pure-craft wings grant Pure-Craft Mastery Resonance (+1 overheat grace, never doubles output).
 * - Smooth downgrade: losing outer Bagua blocks falls back cleanly to Tier 2 (if inner Sancai remains valid) or Tier 1.
 */
public final class BaguaAltarRule {
    public enum WingType {
        REHEAT_WING(true),
        FROST_DEW_WING(true),
        REDSTONE_VALVE_WING(true),
        STARLIGHT_CROWN(false),
        POISON_GOURD_WING(false);

        private final boolean pureCraft;

        WingType(boolean pureCraft) {
            this.pureCraft = pureCraft;
        }

        public boolean isPureCraft() {
            return pureCraft;
        }
    }

    public record ValidationResult(
            boolean validTier3,
            int resultingTier, // 3 (Bagua), 2 (Sancai fallback), or 1 (single furnace)
            boolean sharedBlockConflict,
            int pureCraftWingCount,
            int overheatGraceBonus
    ) {}

    private BaguaAltarRule() {}

    public static int computeOverheatGraceBonus(Set<WingType> installedWings) {
        if (installedWings == null || installedWings.isEmpty()) {
            return 0;
        }
        int pureCount = 0;
        for (WingType w : installedWings) {
            if (w != null && w.isPureCraft()) {
                pureCount++;
            }
        }
        return pureCount >= 3 ? 1 : 0;
    }

    public static ValidationResult evaluate(
            SancaiStoveRule.ValidationResult innerSancai,
            int outerGoldBases,     // needs 4
            int outerEdgeBricks,    // needs 8
            int copperWires,        // needs 4
            int upperBricks,        // needs 4
            int upperFlues,         // needs 4
            boolean anyKeyOwnedByOther,
            Set<WingType> installedWings
    ) {
        if (anyKeyOwnedByOther) {
            return new ValidationResult(false, 1, true, 0, 0);
        }
        if (innerSancai == null || !innerSancai.valid()) {
            return new ValidationResult(false, 1, false, 0, 0);
        }

        boolean outerComplete = outerGoldBases >= 4
                && outerEdgeBricks >= 8
                && copperWires >= 4
                && upperBricks >= 4
                && upperFlues >= 4;

        if (!outerComplete) {
            // Smooth tier-by-tier downgrade: stays at Tier 2 Sancai instead of crashing to Tier 1
            return new ValidationResult(false, 2, false, 0, 0);
        }

        EnumSet<WingType> safeWings = EnumSet.noneOf(WingType.class);
        int pureCount = 0;
        if (installedWings != null) {
            for (WingType w : installedWings) {
                if (w != null && safeWings.add(w) && w.isPureCraft()) {
                    pureCount++;
                }
            }
        }
        int bonus = pureCount >= 3 ? 1 : 0;
        return new ValidationResult(true, 3, false, pureCount, bonus);
    }
}
