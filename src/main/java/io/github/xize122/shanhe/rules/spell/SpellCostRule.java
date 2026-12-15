package io.github.xize122.shanhe.rules.spell;

public final class SpellCostRule {
    public enum CoreSpell {
        SWORD_JIANQIU(6, 0, 0),
        FORMATION_PULSE(12, 2, 3),
        ALCHEMY_FIRE_CONTROL(10, 2, 2),
        FORGING_QUENCH_SURGE(14, 2, 2),
        TALISMAN_SEAL(12, 0, 0),
        STARLIGHT_FOCUS(16, 3, 2),
        BEAST_CALL(18, 2, 3),
        THUNDER_STRIKE(42, 4, 2);

        private final int startupCost;
        private final int basePerRoundUpkeep;
        private final int defaultRounds;

        CoreSpell(int startupCost, int basePerRoundUpkeep, int defaultRounds) {
            this.startupCost = startupCost;
            this.basePerRoundUpkeep = basePerRoundUpkeep;
            this.defaultRounds = defaultRounds;
        }

        public int startupCost() { return startupCost; }
        public int basePerRoundUpkeep() { return basePerRoundUpkeep; }
        public int defaultRounds() { return defaultRounds; }

        public int totalCost(RobeUpkeepRule.RobeTier robeTier) {
            return RobeUpkeepRule.totalSpellCost(startupCost, basePerRoundUpkeep, defaultRounds, robeTier);
        }
    }

    public static final class ChargeContext {
        private boolean transferredOnce = false;
        private int chargedAmount = 0;

        public boolean transferredOnce() { return transferredOnce; }
        public int chargedAmount() { return chargedAmount; }

        public int chargeOnce(int availableQi, int requiredCost) {
            if (transferredOnce || requiredCost <= 0 || availableQi < requiredCost) {
                return 0;
            }
            transferredOnce = true;
            chargedAmount = requiredCost;
            return requiredCost;
        }
    }

    private SpellCostRule() {}
}
