package io.github.xize122.shanhe.rules.qi;

import io.github.xize122.shanhe.api.ShanheConstants;

/**
 * Pure rule for Low Spirit Stone (下品灵石):
 * - Total capacity: 80 qi (0 = empty shell, 1..79 = partial, 80 = full).
 * - High-tier alchemy recipes refuse partial stones and accept only full stones (qi == 80).
 * - Bottom hopper extraction from a release pedestal is allowed ONLY at qi == 0 (empty shell).
 */
public final class SpiritStoneRule {
    public record TransferResult(int newStoneQi, int transferredQi) {}

    private SpiritStoneRule() {}

    public static int clampQi(int qi) {
        return Math.max(0, Math.min(ShanheConstants.SPIRIT_STONE_CAPACITY, qi));
    }

    public static boolean isFull(int qi) {
        return clampQi(qi) == ShanheConstants.SPIRIT_STONE_CAPACITY;
    }

    public static boolean isEmptyShell(int qi) {
        return clampQi(qi) == 0;
    }

    public static boolean isPartial(int qi) {
        int clamped = clampQi(qi);
        return clamped > 0 && clamped < ShanheConstants.SPIRIT_STONE_CAPACITY;
    }

    public static boolean canExtractEmptyShellFromBottom(boolean hasStone, int qi) {
        return hasStone && isEmptyShell(qi);
    }

    public static TransferResult charge(int currentQi, int availableQi) {
        int clamped = clampQi(currentQi);
        if (availableQi <= 0 || clamped >= ShanheConstants.SPIRIT_STONE_CAPACITY) {
            return new TransferResult(clamped, 0);
        }
        int added = Math.min(availableQi, ShanheConstants.SPIRIT_STONE_CAPACITY - clamped);
        return new TransferResult(clamped + added, added);
    }

    public static TransferResult release(int currentQi, int maxDemand) {
        int clamped = clampQi(currentQi);
        if (maxDemand <= 0 || clamped <= 0) {
            return new TransferResult(clamped, 0);
        }
        int cap = Math.min(ShanheConstants.RELEASE_PEDESTAL_OUTPUT_PER_ROUND, maxDemand);
        int taken = Math.min(clamped, cap);
        return new TransferResult(clamped - taken, taken);
    }
}
