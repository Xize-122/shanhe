package io.github.xize122.shanhe.rules.formation;

import io.github.xize122.shanhe.api.ShanheConstants;

/**
 * Pure formation network topology and fault-status rules.
 * Ensures broken flags immediately signal fault 4 and stranger replacement flags at the same coordinates
 * never inherit previous authorization (checked via instanceUid).
 */
public final class FormationNetworkRule {
    public enum FlagTier {
        SMALL(ShanheConstants.SMALL_FLAG_DISTANCE, ShanheConstants.SMALL_FLAG_THROUGHPUT, 1, 8),
        SPIRIT(16, 8, 1, 24),
        TREASURE(32, 16, 1, 48);

        private final int maxDistance;
        private final int netThroughput;
        private final int segmentMaintenance;
        private final int maxIntercept;

        FlagTier(int maxDistance, int netThroughput, int segmentMaintenance, int maxIntercept) {
            this.maxDistance = maxDistance;
            this.netThroughput = netThroughput;
            this.segmentMaintenance = segmentMaintenance;
            this.maxIntercept = maxIntercept;
        }

        public int maxDistance() { return maxDistance; }
        public int netThroughput() { return netThroughput; }
        public int segmentMaintenance() { return segmentMaintenance; }
        public int maxIntercept() { return maxIntercept; }
    }

    public static final int STATUS_OFF = 0;
    public static final int STATUS_SLEEPING = 2;
    public static final int STATUS_LINK_BROKEN = 4;
    public static final int STATUS_SHORTAGE = 6;
    public static final int STATUS_READY = 8;
    public static final int STATUS_STABLE = 12;
    public static final int STATUS_OVERLOAD = 15;

    public record FlagNode(
            long posKey,
            String instanceUid,
            String ownerUid,
            FlagTier tier,
            boolean hasNextLink,
            long nextPosKey,
            String expectedNextUid
    ) {}

    public record LinkEvaluation(int statusCode, int deliveredQi) {}

    public record ChainBottleneck(int minThroughput, int bottleneckIndex) {}

    private FormationNetworkRule() {}

    public static ChainBottleneck evaluateChainThroughput(java.util.List<FlagTier> flags) {
        if (flags == null || flags.isEmpty()) {
            return new ChainBottleneck(0, -1);
        }
        int min = Integer.MAX_VALUE;
        int minIdx = 0;
        for (int i = 0; i < flags.size(); i++) {
            int tp = flags.get(i).netThroughput();
            if (tp < min) {
                min = tp;
                minIdx = i;
            }
        }
        return new ChainBottleneck(min, minIdx);
    }

    public static LinkEvaluation evaluateSingleHop(
            FlagNode sourceFlag,
            FlagNode targetFlag,
            double distance,
            boolean targetChunkTicking,
            int availableInputQi
    ) {
        if (sourceFlag == null || !sourceFlag.hasNextLink()) {
            return new LinkEvaluation(STATUS_READY, 0);
        }
        if (!targetChunkTicking) {
            return new LinkEvaluation(STATUS_SLEEPING, 0);
        }
        if (targetFlag == null
                || targetFlag.posKey() != sourceFlag.nextPosKey()
                || !targetFlag.instanceUid().equals(sourceFlag.expectedNextUid())) {
            return new LinkEvaluation(STATUS_LINK_BROKEN, 0);
        }
        int maxDist = Math.min(sourceFlag.tier().maxDistance(), targetFlag.tier().maxDistance());
        if (distance > maxDist + 1e-6) {
            return new LinkEvaluation(STATUS_LINK_BROKEN, 0);
        }
        int cap = Math.min(sourceFlag.tier().netThroughput(), targetFlag.tier().netThroughput());
        int maint = sourceFlag.tier().segmentMaintenance();
        if (availableInputQi <= maint) {
            return new LinkEvaluation(STATUS_SHORTAGE, 0);
        }
        int delivered = Math.min(cap, availableInputQi - maint);
        return new LinkEvaluation(STATUS_STABLE, delivered);
    }
}
