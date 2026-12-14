package io.github.xize122.shanhe.rules.herb;

import io.github.xize122.shanhe.api.ShanheConstants;

/**
 * Pure freshness rule for harvested herbs (600 rounds = 12,000 effective ticks).
 * Three visible tiers: FRESH (>60%), GOOD (20%..60%), WILTING (<20%), plus SPOILED (0).
 */
public final class FreshnessRule {
    public enum Tier {
        SPOILED(0, "spoiled"),
        WILTING(1, "wilting"),
        GOOD(2, "good"),
        FRESH(3, "fresh");

        private final int barCount;
        private final String id;

        Tier(int barCount, String id) {
            this.barCount = barCount;
            this.id = id;
        }

        public int barCount() {
            return barCount;
        }

        public String id() {
            return id;
        }
    }

    private FreshnessRule() {}

    public static int clampRounds(int rounds) {
        return Math.max(0, Math.min(ShanheConstants.FRESH_HERB_MAX_ROUNDS, rounds));
    }

    public static int decay(int currentRounds, int elapsedRounds) {
        if (elapsedRounds <= 0) {
            return clampRounds(currentRounds);
        }
        return Math.max(0, clampRounds(currentRounds) - elapsedRounds);
    }

    public static Tier tierOf(int remainingRounds) {
        int clamped = clampRounds(remainingRounds);
        if (clamped <= 0) {
            return Tier.SPOILED;
        }
        // > 60% of 600 = > 360 (361..600)
        if (clamped > 360) {
            return Tier.FRESH;
        }
        // 20%..60% of 600 = 120..360
        if (clamped >= 120) {
            return Tier.GOOD;
        }
        return Tier.WILTING;
    }
}
