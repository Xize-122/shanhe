package io.github.xize122.shanhe.rules.spell;

public final class SpiritRootAffinityRule {
    public static final int MIN_ROOTS = 1;
    public static final int MAX_ROOTS = 5;

    private SpiritRootAffinityRule() {}

    public static int clampRoots(int rootCount) {
        return Math.max(MIN_ROOTS, Math.min(MAX_ROOTS, rootCount));
    }

    public static int efficiencyPercent(int rootCount) {
        return switch (clampRoots(rootCount)) {
            case 1 -> 130;
            case 2 -> 115;
            case 3 -> 105;
            case 4 -> 95;
            default -> 85;
        };
    }

    public static int applyPersonalRefinement(int baseQi, int rootCount) {
        if (baseQi <= 0) {
            return 0;
        }
        return (baseQi * efficiencyPercent(rootCount)) / 100;
    }
}
