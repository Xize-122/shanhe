package io.github.xize122.shanhe.rules.qi;

public record CultivationSnapshot(
        int realmIndex,
        int trueYuan,
        int progressRemainder,
        int personalQi,
        int inductionResidualQi,
        boolean hasCompletedInduction,
        boolean meditating,
        int settleTickAccumulator,
        boolean foundationPillConsumed,
        int breakthroughCooldownRounds,
        int spiritRootCount,
        int demonicDebt
) {
    public CultivationSnapshot(
            int realmIndex,
            int trueYuan,
            int progressRemainder,
            int personalQi,
            int inductionResidualQi,
            boolean hasCompletedInduction,
            boolean meditating,
            int settleTickAccumulator
    ) {
        this(
                realmIndex,
                trueYuan,
                progressRemainder,
                personalQi,
                inductionResidualQi,
                hasCompletedInduction,
                meditating,
                settleTickAccumulator,
                false,
                0,
                3,
                0
        );
    }

    public CultivationSnapshot(
            int realmIndex,
            int trueYuan,
            int progressRemainder,
            int personalQi,
            int inductionResidualQi,
            boolean hasCompletedInduction,
            boolean meditating,
            int settleTickAccumulator,
            boolean foundationPillConsumed,
            int breakthroughCooldownRounds
    ) {
        this(
                realmIndex,
                trueYuan,
                progressRemainder,
                personalQi,
                inductionResidualQi,
                hasCompletedInduction,
                meditating,
                settleTickAccumulator,
                foundationPillConsumed,
                breakthroughCooldownRounds,
                3,
                0
        );
    }
}
