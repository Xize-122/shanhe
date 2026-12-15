package io.github.xize122.shanhe.rules.world;

public final class InvertedStreamRealmRule {
    public static final int CYCLE_ROUNDS = 3600;
    public static final int ACTIVE_WINDOW_ROUNDS = 1200;
    public static final int EXTERNAL_QI_BUDGET = 40;
    public static final int SINGLE_CLAIM_DEADLINE_ROUND = 900;

    public enum ClaimResult {
        GRANTED,
        DENIED_WINDOW_EXPIRED,
        DENIED_ALREADY_CLAIMED,
        DENIED_REALM_INACTIVE
    }

    public enum RealmRuntimeState {
        ACTIVE_TICKING,
        HIBERNATING_ZERO_TICK,
        CLOSED_CLEANUP
    }

    public enum EvacuationTarget {
        ORIGINAL_ENTRY,
        BACKUP_ANCHOR,
        PUBLIC_SAFE_PAD,
        WORLD_SPAWN
    }

    private InvertedStreamRealmRule() {}

    public static boolean isActiveWindow(int cycleRound) {
        if (cycleRound < 0) {
            return false;
        }
        return Math.floorMod(cycleRound, CYCLE_ROUNDS) < ACTIVE_WINDOW_ROUNDS;
    }

    public static ClaimResult attemptSingleClaim(int activeRound, boolean alreadyClaimed) {
        if (activeRound < 0 || activeRound >= ACTIVE_WINDOW_ROUNDS) {
            return ClaimResult.DENIED_REALM_INACTIVE;
        }
        if (alreadyClaimed) {
            return ClaimResult.DENIED_ALREADY_CLAIMED;
        }
        if (activeRound <= SINGLE_CLAIM_DEADLINE_ROUND) {
            return ClaimResult.GRANTED;
        }
        return ClaimResult.DENIED_WINDOW_EXPIRED;
    }

    public static RealmRuntimeState runtimeState(int activePlayersOnline, boolean hasPendingCargo) {
        if (activePlayersOnline <= 0) {
            return hasPendingCargo ? RealmRuntimeState.HIBERNATING_ZERO_TICK : RealmRuntimeState.CLOSED_CLEANUP;
        }
        return RealmRuntimeState.ACTIVE_TICKING;
    }

    public static EvacuationTarget resolveEvacuation(
            boolean originalEntrySafe,
            boolean backupAnchorSafe,
            boolean publicSafePadSafe
    ) {
        if (originalEntrySafe) {
            return EvacuationTarget.ORIGINAL_ENTRY;
        }
        if (backupAnchorSafe) {
            return EvacuationTarget.BACKUP_ANCHOR;
        }
        if (publicSafePadSafe) {
            return EvacuationTarget.PUBLIC_SAFE_PAD;
        }
        return EvacuationTarget.WORLD_SPAWN;
    }
}
