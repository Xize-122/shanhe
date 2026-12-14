package io.github.xize122.shanhe.rules.qi;

public record CultivationSnapshot(
        int realmIndex,
        int trueYuan,
        int progressRemainder,
        int personalQi,
        int inductionResidualQi,
        boolean hasCompletedInduction,
        boolean meditating,
        int settleTickAccumulator
) {}
