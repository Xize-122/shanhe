package io.github.xize122.shanhe.rules.formation;

/**
 * Pure validation rule for the 3x3x2 Sancai Alchemy Furnace (三才炼丹炉).
 * Supports BOTH 4-way horizontally rotated layouts from docs/17-multiblocks-sanctuary.md:
 * 1) MANUAL: Y=-1 has 4 corner bricks, 4 cardinal supports, center campfire;
 *            Y=0 has opposite cardinal flues (N+S or E+W).
 * 2) AUTO:   Y=-1 has 4 corner bricks, 1 cardinal copper_heat_boot (+ outer campfire),
 *            3 other cardinal supports, center D open/hopper;
 *            Y=0 has matching diagonal flues (NW+SE or NE+SW) — half-manual/half-auto is forbidden.
 * Also forbids sharing any structural key block with another active Sancai Stove.
 */
public final class SancaiStoveRule {
    public enum LayoutMode {
        NONE,
        MANUAL,
        AUTO
    }

    public enum FluePattern {
        NONE,
        NORTH_SOUTH,
        EAST_WEST,
        NW_SE,
        NE_SW
    }

    public enum FailureReason {
        NONE,
        MISSING_CORNER_BRICK,
        MISSING_CARDINAL_SUPPORT_OR_BOOT,
        MISSING_CENTER_CAMPFIRE,
        MISSING_SPIRIT_FLUES,
        MIXED_LAYOUT_FORBIDDEN,
        SHARED_BLOCK_CONFLICT
    }

    public record ValidationResult(
            boolean valid,
            FailureReason reason,
            LayoutMode layoutMode,
            FluePattern fluePattern,
            int resultingTier
    ) {}

    private SancaiStoveRule() {}

    /**
     * Backward-compatible manual-focused evaluation helper.
     */
    public static ValidationResult evaluate(
            boolean centerCampfirePresent,
            boolean[] fourCornerBricksPresent,
            boolean[] fourCardinalSupportsPresent,
            boolean northSouthFluesPresent,
            boolean eastWestFluesPresent,
            boolean anyKeyBlockOwnedByOtherFurnace
    ) {
        return evaluateFull(
                centerCampfirePresent,
                false,
                fourCornerBricksPresent,
                fourCardinalSupportsPresent,
                northSouthFluesPresent,
                eastWestFluesPresent,
                false,
                false,
                anyKeyBlockOwnedByOtherFurnace
        );
    }

    /**
     * Full evaluation covering both MANUAL and AUTO 4-way rotated layouts, enforcing strict shape integrity.
     *
     * @param centerCampfirePresent         center (0,-1,0) is campfire/soul_campfire
     * @param autoHeatBootWithCampfire      exactly 1 cardinal on Y=-1 is copper_heat_boot with campfire outside it
     * @param fourCornerBricksPresent       all 4 corners on Y=-1 are refractory_brick
     * @param cardinalSupportOrBootPresent  all 4 cardinals on Y=-1 are valid support (Manual) or 3 supports + 1 boot (Auto)
     * @param northSouthFluesPresent        (0,0,-1) & (0,0,+1) are spirit_flue
     * @param eastWestFluesPresent          (-1,0,0) & (+1,0,0) are spirit_flue
     * @param nwSeFluesPresent              (-1,0,-1) & (+1,0,+1) are spirit_flue
     * @param neSwFluesPresent              (+1,0,-1) & (-1,0,+1) are spirit_flue
     * @param anyKeyBlockOwnedByOther       true if any corner/cardinal/flue block is claimed by another active stove
     */
    public static ValidationResult evaluateFull(
            boolean centerCampfirePresent,
            boolean autoHeatBootWithCampfire,
            boolean[] fourCornerBricksPresent,
            boolean[] cardinalSupportOrBootPresent,
            boolean northSouthFluesPresent,
            boolean eastWestFluesPresent,
            boolean nwSeFluesPresent,
            boolean neSwFluesPresent,
            boolean anyKeyBlockOwnedByOther
    ) {
        if (fourCornerBricksPresent == null || fourCornerBricksPresent.length < 4) {
            return fail(FailureReason.MISSING_CORNER_BRICK);
        }
        for (int i = 0; i < 4; i++) {
            if (!fourCornerBricksPresent[i]) {
                return fail(FailureReason.MISSING_CORNER_BRICK);
            }
        }
        if (cardinalSupportOrBootPresent == null || cardinalSupportOrBootPresent.length < 4) {
            return fail(FailureReason.MISSING_CARDINAL_SUPPORT_OR_BOOT);
        }
        for (int i = 0; i < 4; i++) {
            if (!cardinalSupportOrBootPresent[i]) {
                return fail(FailureReason.MISSING_CARDINAL_SUPPORT_OR_BOOT);
            }
        }

        boolean hasManualFlues = northSouthFluesPresent || eastWestFluesPresent;
        boolean hasAutoFlues = nwSeFluesPresent || neSwFluesPresent;

        if (!hasManualFlues && !hasAutoFlues) {
            return fail(FailureReason.MISSING_SPIRIT_FLUES);
        }

        LayoutMode mode;
        FluePattern pattern;
        if (autoHeatBootWithCampfire) {
            if (!hasAutoFlues) {
                return fail(hasManualFlues ? FailureReason.MIXED_LAYOUT_FORBIDDEN : FailureReason.MISSING_SPIRIT_FLUES);
            }
            mode = LayoutMode.AUTO;
            pattern = nwSeFluesPresent ? FluePattern.NW_SE : FluePattern.NE_SW;
        } else {
            if (!centerCampfirePresent) {
                return fail(FailureReason.MISSING_CENTER_CAMPFIRE);
            }
            if (!hasManualFlues) {
                return fail(hasAutoFlues ? FailureReason.MIXED_LAYOUT_FORBIDDEN : FailureReason.MISSING_SPIRIT_FLUES);
            }
            mode = LayoutMode.MANUAL;
            pattern = northSouthFluesPresent ? FluePattern.NORTH_SOUTH : FluePattern.EAST_WEST;
        }

        if (anyKeyBlockOwnedByOther) {
            return fail(FailureReason.SHARED_BLOCK_CONFLICT);
        }

        return new ValidationResult(true, FailureReason.NONE, mode, pattern, 2);
    }

    private static ValidationResult fail(FailureReason reason) {
        return new ValidationResult(false, reason, LayoutMode.NONE, FluePattern.NONE, 1);
    }
}
