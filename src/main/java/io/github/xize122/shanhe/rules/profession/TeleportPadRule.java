package io.github.xize122.shanhe.rules.profession;

public final class TeleportPadRule {
    public static final int DEFAULT_QI_COST = 16;

    public enum TeleportOutcome {
        SUCCESS,
        REFUSED_ORIGIN_UNLOADED,
        REFUSED_TARGET_UNLOADED,
        REFUSED_OBSTRUCTED_LANDING,
        REFUSED_NO_PERMISSION,
        REFUSED_INSUFFICIENT_QI
    }

    private TeleportPadRule() {}

    public static TeleportOutcome evaluateTeleport(
            boolean originLoaded,
            boolean targetLoaded,
            boolean landingClear,
            boolean permitted,
            int playerQi,
            int requiredQi
    ) {
        if (!originLoaded) {
            return TeleportOutcome.REFUSED_ORIGIN_UNLOADED;
        }
        if (!targetLoaded) {
            return TeleportOutcome.REFUSED_TARGET_UNLOADED;
        }
        if (!landingClear) {
            return TeleportOutcome.REFUSED_OBSTRUCTED_LANDING;
        }
        if (!permitted) {
            return TeleportOutcome.REFUSED_NO_PERMISSION;
        }
        if (playerQi < Math.max(0, requiredQi)) {
            return TeleportOutcome.REFUSED_INSUFFICIENT_QI;
        }
        return TeleportOutcome.SUCCESS;
    }
}
