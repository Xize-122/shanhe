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
        int breakthroughCooldownRounds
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
                0
        );
    }
}
