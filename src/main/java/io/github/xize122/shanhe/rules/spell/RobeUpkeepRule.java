package io.github.xize122.shanhe.rules.spell;

public final class RobeUpkeepRule {
    public static final int MIN_UPKEEP_PER_ROUND = 1;

    public enum RobeTier {
        NONE(0),
        PLAIN_LINEN(1),
        CLOUD_SILK(2);

        private final int upkeepDiscount;

        RobeTier(int upkeepDiscount) {
            this.upkeepDiscount = upkeepDiscount;
        }

        public int upkeepDiscount() {
            return upkeepDiscount;
        }
    }

    private RobeUpkeepRule() {}

    public static int effectivePerRoundUpkeep(int basePerRound, RobeTier tier) {
        if (basePerRound <= 0) {
            return 0;
        }
        int discount = tier == null ? 0 : tier.upkeepDiscount();
        return Math.max(MIN_UPKEEP_PER_ROUND, basePerRound - discount);
    }

    public static int totalSpellCost(int startupCost, int basePerRound, int rounds, RobeTier tier) {
        int startup = Math.max(0, startupCost);
        if (rounds <= 0 || basePerRound <= 0) {
            return startup;
        }
        return startup + effectivePerRoundUpkeep(basePerRound, tier) * rounds;
    }
}
