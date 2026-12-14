package io.github.xize122.shanhe.rules.qi;

import io.github.xize122.shanhe.api.ShanheConstants;

/**
 * Pure rule for Foundation -> Golden Core Breakthrough (结丹):
 * - 3 stages of 20 rounds each (60 rounds total): Stage 1 = 4/round (80), Stage 2 = 8/round (160), Stage 3 = 12/round (240) -> 480 qi total.
 * - Pre-flight simulation previews the exact first round where steady supply + pillar reserve falls short.
 * - Atomic per-round execution: if available < roundCost, DOES NOT swallow partial qi; immediately aborts challenge,
 *   producing a damaged core embryo (recoverable via 20 rounds x 2/round = 40 qi nurturing), while keeping Foundation peak.
 */
public final class GoldenCoreBreakthroughRule {
    public enum Status {
        IDLE,
        IN_PROGRESS,
        SUCCEEDED,
        FAILED_SHORTFALL
    }

    private Status status = Status.IDLE;
    private int completedRounds = 0;
    private int totalConsumedQi = 0;
    private boolean hasDamagedEmbryo = false;

    public static int costForRound(int oneBasedRound) {
        if (oneBasedRound <= 20) return 4;
        if (oneBasedRound <= 40) return 8;
        if (oneBasedRound <= 60) return 12;
        return 0;
    }

    /**
     * Simulates all 60 rounds against steady external supply (with optional other load & pillar discharge cap 8)
     * and returns the 1-based round of the first shortfall, or -1 if all 60 rounds succeed.
     */
    public static int previewShortfallRound(
            int steadySupplyPerRound,
            int initialPillarReserve,
            int competingLoadPerRound,
            int pillarCapPerRound
    ) {
        int pillar = Math.max(0, Math.min(ShanheConstants.QI_PILLAR_CAPACITY, initialPillarReserve));
        for (int r = 1; r <= 60; r++) {
            int need = costForRound(r) + Math.max(0, competingLoadPerRound);
            int diff = need - steadySupplyPerRound;
            if (diff < 0) {
                pillar = Math.min(ShanheConstants.QI_PILLAR_CAPACITY, pillar + Math.min(pillarCapPerRound, -diff));
            } else if (diff > 0) {
                int maxPull = Math.min(pillarCapPerRound, pillar);
                if (diff > maxPull) {
                    return r;
                }
                pillar -= diff;
            }
        }
        return -1;
    }

    public boolean startChallenge(CultivationLedger ledger, boolean hasCleanCoreEmbryo) {
        if (status == Status.IN_PROGRESS || !hasCleanCoreEmbryo || ledger == null || ledger.realm() != Realm.FOUNDATION) {
            return false;
        }
        this.status = Status.IN_PROGRESS;
        this.completedRounds = 0;
        this.totalConsumedQi = 0;
        this.hasDamagedEmbryo = false;
        return true;
    }

    public int currentRoundDemand() {
        if (status != Status.IN_PROGRESS) {
            return 0;
        }
        return costForRound(completedRounds + 1);
    }

    /**
     * Steps 1 round atomically. Returns the qi actually spent (0 if failed shortfall!).
     */
    public int stepRound(int availableQi, CultivationLedger ledger) {
        if (status != Status.IN_PROGRESS) {
            return 0;
        }
        int cost = costForRound(completedRounds + 1);
        if (availableQi < cost) {
            // Atomic: do NOT swallow partial qi of this failing round
            this.status = Status.FAILED_SHORTFALL;
            this.hasDamagedEmbryo = true;
            return 0;
        }
        totalConsumedQi += cost;
        completedRounds++;
        if (completedRounds >= 60) {
            this.status = Status.SUCCEEDED;
            if (ledger != null) {
                ledger.promoteToGoldenCore();
            }
        }
        return cost;
    }

    public Status status() { return status; }
    public int completedRounds() { return completedRounds; }
    public int totalConsumedQi() { return totalConsumedQi; }
    public boolean hasDamagedEmbryo() { return hasDamagedEmbryo; }
}
