package io.github.xize122.shanhe.rules.formation;

/**
 * Pure validation rule for Forging Furnace multiblock evolution:
 * - Tier 1 (1x1 single block): max temp 11 (native spirit gold @ 11 allowed)
 * - Tier 2 Blast Forge (3x3x2): max temp 11 + steady anvil coupling (4 refractory_brick, 4 base brick, bottom heat, 1 spirit_flue, 1 forging_anvil)
 * - Tier 3 Xuanhuo Forge (5x5x3): max temp 15 martial fire (Blast Forge + 4 spirit_gold_base, 6+ refractory_brick total, 4 spirit_flue, 4 spirit_copper_wire, anvil + quench trough/cauldron)
 * - Enforces anti-shared-block and smooth tier-by-tier downgrade 3 -> 2 -> 1.
 */
public final class XuanhuoForgeRule {
    public record ValidationResult(
            int resultingTier, // 1, 2, or 3
            boolean sharedBlockConflict
    ) {}

    private XuanhuoForgeRule() {}

    public static ValidationResult evaluate(
            boolean hasBottomHeat,
            int innerRefractoryBricks, // needs 4
            int innerHeavyBricks,      // needs 4
            boolean hasAnvilAdjacent,
            int spiritFlues,           // Tier 2 needs >=1; Tier 3 needs >=4
            int spiritGoldBases,       // Tier 3 needs 4
            int outerBricks,           // Tier 3 needs >=8 (plus >=2 upper bricks = 6 total refractory bricks)
            int totalRefractoryBricks, // Tier 3 needs >=6
            int copperWires,           // Tier 3 needs 4
            boolean hasQuenchAdjacent, // Tier 3 needs trough or cauldron
            boolean anyKeyOwnedByOther
    ) {
        if (anyKeyOwnedByOther) {
            return new ValidationResult(1, true);
        }
        boolean tier2Valid = hasBottomHeat
                && innerRefractoryBricks >= 4
                && innerHeavyBricks >= 4
                && hasAnvilAdjacent
                && spiritFlues >= 1;
        if (!tier2Valid) {
            return new ValidationResult(1, false);
        }

        boolean tier3Valid = spiritGoldBases >= 4
                && outerBricks >= 8
                && totalRefractoryBricks >= 6
                && spiritFlues >= 4
                && copperWires >= 4
                && hasQuenchAdjacent;

        return new ValidationResult(tier3Valid ? 3 : 2, false);
    }
}
