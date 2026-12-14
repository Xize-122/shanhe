package io.github.xize122.shanhe.rules.sword;

import io.github.xize122.shanhe.api.ShanheConstants;
import io.github.xize122.shanhe.rules.qi.Realm;

import java.util.List;

/**
 * Pure rule for Jade Slip route recording (玉简录路 / 留山):
 * - 1..8 relative (dx, dy, dz) waypoints; 48 ticks base demonstration window.
 * - Recording costs 21 personal qi at Foundation (15 + 2*3) or 42 at Golden Core.
 * - Obstacle during recording fails cleanly, keeping any previously saved route untouched.
 */
public final class SwordPathRule {
    public record Waypoint(int dx, int dy, int dz) {}

    public record RecordOutcome(
            boolean succeeded,
            int qiSpent,
            List<Waypoint> activeRoute
    ) {}

    private SwordPathRule() {}

    public static int recordingCostFor(Realm realm) {
        if (realm == null || realm.index() < Realm.FOUNDATION.index()) {
            return -1;
        }
        if (realm == Realm.FOUNDATION) {
            return ShanheConstants.RECORD_PATH_COST_FOUNDATION;
        }
        return ShanheConstants.RECORD_PATH_COST_GOLDEN_CORE;
    }

    public static RecordOutcome tryRecord(
            Realm realm,
            int currentPersonalQi,
            List<Waypoint> candidateRoute,
            boolean pathClear,
            List<Waypoint> existingRoute
    ) {
        int cost = recordingCostFor(realm);
        if (cost < 0 || currentPersonalQi < cost || candidateRoute == null || candidateRoute.isEmpty() || candidateRoute.size() > 8) {
            return new RecordOutcome(false, 0, existingRoute == null ? List.of() : List.copyOf(existingRoute));
        }
        // Recording spends the demonstration personal qi; if obstructed, preserves old route intact
        if (!pathClear) {
            return new RecordOutcome(false, cost, existingRoute == null ? List.of() : List.copyOf(existingRoute));
        }
        return new RecordOutcome(true, cost, List.copyOf(candidateRoute));
    }
}
