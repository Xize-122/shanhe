package io.github.xize122.shanhe.rules.herb;

import io.github.xize122.shanhe.api.ShanheConstants;

/**
 * Pure rule state for Herb Drying Rack (灵药架):
 * Processes 1..16 fresh herbs (of one kind) in 120 rounds (2,400 effective ticks) into dried herbs.
 * Freshness decays 1 round per 20 ticks while waiting; zero freshness spoils to withered dregs.
 */
public final class HerbDryingRackRule {
    public record Snapshot(String herbId, int inputCount, int minFreshnessRounds, int dryingProgressRounds, int outputDriedCount, int outputDregsCount) {}

    public static final int MAX_BATCH = 16;

    private HerbType herbType;
    private int inputCount;
    private int minFreshnessRounds;
    private int dryingProgressRounds;
    private int outputDriedCount;
    private int outputDregsCount;

    public boolean insertFresh(HerbType type, int count, int freshnessRounds) {
        if (type == null || type == HerbType.SPIRIT_GRAIN || count <= 0) {
            return false;
        }
        if (outputDriedCount > 0 || outputDregsCount > 0) {
            return false;
        }
        if (herbType != null && herbType != type) {
            return false;
        }
        int room = MAX_BATCH - inputCount;
        if (room <= 0) {
            return false;
        }
        int accepted = Math.min(room, count);
        int clampedFresh = FreshnessRule.clampRounds(freshnessRounds);
        if (clampedFresh <= 0) {
            return false;
        }
        if (inputCount == 0) {
            this.herbType = type;
            this.minFreshnessRounds = clampedFresh;
            this.dryingProgressRounds = 0;
        } else {
            this.minFreshnessRounds = Math.min(this.minFreshnessRounds, clampedFresh);
        }
        this.inputCount += accepted;
        return true;
    }

    /**
     * Advances one 20-tick round.
     * Drying progresses only when ventilated and lit (or lit >= 7).
     */
    public void stepRound(boolean ventilatedAndLit) {
        if (inputCount <= 0 || herbType == null) {
            return;
        }
        minFreshnessRounds = FreshnessRule.decay(minFreshnessRounds, 1);
        if (minFreshnessRounds <= 0) {
            outputDregsCount += inputCount;
            inputCount = 0;
            dryingProgressRounds = 0;
            herbType = null;
            return;
        }
        if (ventilatedAndLit) {
            dryingProgressRounds++;
            if (dryingProgressRounds >= ShanheConstants.RACK_DRYING_ROUNDS) {
                outputDriedCount += inputCount;
                inputCount = 0;
                dryingProgressRounds = 0;
            }
        }
    }

    public int extractDried(int maxCount) {
        if (maxCount <= 0 || outputDriedCount <= 0) {
            return 0;
        }
        int took = Math.min(maxCount, outputDriedCount);
        outputDriedCount -= took;
        if (outputDriedCount == 0 && inputCount == 0 && outputDregsCount == 0) {
            herbType = null;
        }
        return took;
    }

    public int extractDregs(int maxCount) {
        if (maxCount <= 0 || outputDregsCount <= 0) {
            return 0;
        }
        int took = Math.min(maxCount, outputDregsCount);
        outputDregsCount -= took;
        return took;
    }

    public int comparatorSignal() {
        if (outputDriedCount > 0 || outputDregsCount > 0) {
            return 15;
        }
        if (inputCount <= 0) {
            return 0;
        }
        return 1 + (dryingProgressRounds * 13 / ShanheConstants.RACK_DRYING_ROUNDS);
    }

    public HerbType herbType() { return herbType; }
    public int inputCount() { return inputCount; }
    public int minFreshnessRounds() { return minFreshnessRounds; }
    public int dryingProgressRounds() { return dryingProgressRounds; }
    public int outputDriedCount() { return outputDriedCount; }
    public int outputDregsCount() { return outputDregsCount; }

    public Snapshot toSnapshot() {
        return new Snapshot(
                herbType == null ? "" : herbType.id(),
                inputCount,
                minFreshnessRounds,
                dryingProgressRounds,
                outputDriedCount,
                outputDregsCount
        );
    }

    public static HerbDryingRackRule fromSnapshot(Snapshot snap) {
        HerbDryingRackRule rule = new HerbDryingRackRule();
        rule.herbType = snap.herbId().isEmpty() ? null : HerbType.fromId(snap.herbId());
        rule.inputCount = Math.max(0, snap.inputCount());
        rule.minFreshnessRounds = Math.max(0, snap.minFreshnessRounds());
        rule.dryingProgressRounds = Math.max(0, snap.dryingProgressRounds());
        rule.outputDriedCount = Math.max(0, snap.outputDriedCount());
        rule.outputDregsCount = Math.max(0, snap.outputDregsCount());
        return rule;
    }
}
