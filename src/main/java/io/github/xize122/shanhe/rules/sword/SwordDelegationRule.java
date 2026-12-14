package io.github.xize122.shanhe.rules.sword;

import io.github.xize122.shanhe.rules.qi.Realm;

import java.util.List;

/**
 * Pure rule for Golden Core late-stage autonomous Sword Rack patrol delegation (托剑五轮巡田):
 * - Record cost 42 personal qi; dispatch base cost 4 qi + 2 qi per active round (5 rounds = 14 qi total).
 * - With 24 qi buffered on rack, 1st patrol leaves 10 remaining; 2nd patrol needs >= 4 extra recharge to complete all 5 rounds.
 * - Authority revoke or obstacle mid-patrol halts at last reachable waypoint, keeping comparator at 8 and never cloning a replacement.
 * - Upon recovery & re-verify, sword returns to rack (comparator 15) and increments ledger generation cleanly.
 */
public final class SwordDelegationRule {
    public enum Status {
        ON_RACK,
        PATROLLING,
        HALTED_IN_FIELD,
        COMPLETED
    }

    public record PatrolOutcome(
            Status status,
            int completedRounds,
            int qiSpent,
            int remainingRackQi,
            int lastReachableIndex,
            int comparatorOutput
    ) {}

    private SwordDelegationRule() {}

    public static int dispatchBaseCost() {
        return 4;
    }

    public static int costPerPatrolRound() {
        return 2;
    }

    public static PatrolOutcome executePatrol(
            Realm ownerRealm,
            SwordRackRule rack,
            UniqueArtifactLedger ledger,
            List<SwordPathRule.Waypoint> route,
            int requestedRounds,
            boolean authorityValid,
            int obstacleAtRound
    ) {
        if (ownerRealm == null || ownerRealm.index() < Realm.GOLDEN_CORE.index()
                || rack == null || !rack.hasSword() || route == null || route.isEmpty()) {
            return new PatrolOutcome(Status.ON_RACK, 0, 0, rack == null ? 0 : rack.qiBuffer(), -1,
                    rack == null ? 0 : rack.comparatorOutput());
        }
        if (rack.qiBuffer() < dispatchBaseCost()) {
            return new PatrolOutcome(Status.ON_RACK, 0, 0, rack.qiBuffer(), -1, rack.comparatorOutput());
        }

        // Dispatch: rack generation transitions ON_RACK -> IN_FLIGHT
        UniqueArtifactLedger.ArtifactEntry flightEntry = ledger.transition(
                rack.artifactUid(), rack.generation(), UniqueArtifactLedger.State.IN_FLIGHT, "patrol"
        );
        if (flightEntry == null) {
            return new PatrolOutcome(Status.ON_RACK, 0, 0, rack.qiBuffer(), -1, rack.comparatorOutput());
        }
        rack.markOutOnPatrol();
        rack.spendBufferQi(dispatchBaseCost());
        int totalSpent = dispatchBaseCost();
        int doneRounds = 0;
        int lastIndex = 0;

        for (int r = 1; r <= requestedRounds; r++) {
            if (!authorityValid || (obstacleAtRound > 0 && r >= obstacleAtRound)) {
                return new PatrolOutcome(Status.HALTED_IN_FIELD, doneRounds, totalSpent, rack.qiBuffer(), lastIndex, 8);
            }
            if (!rack.spendBufferQi(costPerPatrolRound())) {
                return new PatrolOutcome(Status.HALTED_IN_FIELD, doneRounds, totalSpent, rack.qiBuffer(), lastIndex, 8);
            }
            totalSpent += costPerPatrolRound();
            doneRounds++;
            lastIndex = Math.min(route.size() - 1, r - 1);
        }

        // Clean return: transition IN_FLIGHT -> ON_RACK
        UniqueArtifactLedger.ArtifactEntry returned = ledger.transition(
                rack.artifactUid(), flightEntry.generation(), UniqueArtifactLedger.State.ON_RACK, "rack"
        );
        if (returned != null) {
            rack.returnFromPatrol(rack.artifactUid(), returned.generation());
        }
        return new PatrolOutcome(Status.COMPLETED, doneRounds, totalSpent, rack.qiBuffer(), lastIndex, rack.comparatorOutput());
    }
}
