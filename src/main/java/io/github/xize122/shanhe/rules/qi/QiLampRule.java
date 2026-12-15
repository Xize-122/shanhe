package io.github.xize122.shanhe.rules.qi;

import io.github.xize122.shanhe.api.ShanheConstants;

/**
 * Pure rule state for the Qi Lamp (引气盏) initial induction workflow.
 * - True block removal MUST call {@link #disperseOnBreak()} so unfinished teaching qi disperses and is never dropped/saved.
 * - Chunk unload/reload MUST ONLY serialize/restore via {@link #toSnapshot()} / {@link #fromSnapshot(Snapshot)}.
 */
public final class QiLampRule {
    public record Snapshot(int accumulatedTeachingQi, boolean completedOnce, boolean gathering, int publicContributedQi) {
        public Snapshot(int accumulatedTeachingQi, boolean completedOnce, boolean gathering) {
            this(accumulatedTeachingQi, completedOnce, gathering, accumulatedTeachingQi);
        }
    }

    public record StepResult(
            int publicDeducted,
            int personalGuaranteeUsed,
            int newProgress,
            boolean readyToComplete
    ) {}

    public record InductionResult(int returnedToWorld, int grantedPersonalResidual) {}

    private int accumulatedTeachingQi;
    private int publicContributedQi;
    private boolean completedOnce;
    private boolean gathering;

    public QiLampRule() {
        this(0, false, false, 0);
    }

    public QiLampRule(int accumulatedTeachingQi, boolean completedOnce, boolean gathering) {
        this(accumulatedTeachingQi, completedOnce, gathering, accumulatedTeachingQi);
    }

    public QiLampRule(int accumulatedTeachingQi, boolean completedOnce, boolean gathering, int publicContributedQi) {
        this.accumulatedTeachingQi = Math.max(0, Math.min(ShanheConstants.QI_LAMP_TEACHING_TARGET, accumulatedTeachingQi));
        this.publicContributedQi = Math.max(0, Math.min(this.accumulatedTeachingQi, publicContributedQi));
        this.completedOnce = completedOnce;
        this.gathering = gathering && !completedOnce && this.accumulatedTeachingQi < ShanheConstants.QI_LAMP_TEACHING_TARGET;
    }

    public boolean startGathering() {
        if (completedOnce || accumulatedTeachingQi >= ShanheConstants.QI_LAMP_TEACHING_TARGET) {
            gathering = false;
            return false;
        }
        gathering = true;
        return true;
    }

    public void stopGathering() {
        gathering = false;
    }

    public boolean toggleGathering() {
        if (gathering) {
            stopGathering();
            return false;
        }
        return startGathering();
    }

    /**
     * How much public qi this lamp wants in the current 20-tick round.
     * Returns 0 when idle, completed, or already full (12).
     */
    public int neededThisRound() {
        if (!gathering || completedOnce || accumulatedTeachingQi >= ShanheConstants.QI_LAMP_TEACHING_TARGET) {
            return 0;
        }
        return Math.min(
                ShanheConstants.EARTH_QI_NORMAL_OUTPUT_PER_ROUND,
                ShanheConstants.QI_LAMP_TEACHING_TARGET - accumulatedTeachingQi
        );
    }

    /**
     * Advances one 20-tick round with an already-approved public qi share.
     * If public share is 0 and player is eligible for first induction, personal breathing guarantees 1/round
     * without refilling the public earth qi column.
     */
    public StepResult stepRound(int approvedPublicShare, boolean eligibleForFirstInduction) {
        if (!gathering || completedOnce || accumulatedTeachingQi >= ShanheConstants.QI_LAMP_TEACHING_TARGET) {
            return new StepResult(0, 0, accumulatedTeachingQi, isReadyToComplete());
        }
        int remaining = ShanheConstants.QI_LAMP_TEACHING_TARGET - accumulatedTeachingQi;
        int publicDeducted = Math.max(0, Math.min(approvedPublicShare, remaining));
        int personalGuaranteeUsed = 0;
        if (publicDeducted == 0 && eligibleForFirstInduction) {
            personalGuaranteeUsed = Math.min(ShanheConstants.PERSONAL_GUARANTEE_PER_ROUND, remaining);
        }
        accumulatedTeachingQi += publicDeducted + personalGuaranteeUsed;
        publicContributedQi += publicDeducted;
        if (accumulatedTeachingQi >= ShanheConstants.QI_LAMP_TEACHING_TARGET) {
            gathering = false;
        }
        return new StepResult(publicDeducted, personalGuaranteeUsed, accumulatedTeachingQi, isReadyToComplete());
    }

    public boolean isReadyToComplete() {
        return !completedOnce && accumulatedTeachingQi >= ShanheConstants.QI_LAMP_TEACHING_TARGET;
    }

    /**
     * Completes first induction once the lamp holds 12 teaching qi:
     * 4 disperses back to the world, 8 is granted to the player as induction residual qi.
     * Subsequent attempts return empty (0, 0).
     */
    public InductionResult tryCompleteInduction() {
        if (!isReadyToComplete()) {
            return new InductionResult(0, 0);
        }
        int returnedToWorld = Math.min(
                ShanheConstants.QI_LAMP_TEACHING_RETURN,
                Math.max(0, publicContributedQi - ShanheConstants.QI_LAMP_TEACHING_KEPT)
        );
        accumulatedTeachingQi = 0;
        publicContributedQi = 0;
        completedOnce = true;
        gathering = false;
        return new InductionResult(
                returnedToWorld,
                ShanheConstants.QI_LAMP_TEACHING_KEPT
        );
    }

    /**
     * MUST be called ONLY when the block is truly broken/removed by gameplay (e.g. Block#onRemove).
     * Disperses any unfinished teaching qi so breaking & re-placing cannot duplicate or store qi in drops.
     */
    public void disperseOnBreak() {
        accumulatedTeachingQi = 0;
        publicContributedQi = 0;
        gathering = false;
    }

    public int publicContributedQi() {
        return publicContributedQi;
    }

    public int accumulatedTeachingQi() {
        return accumulatedTeachingQi;
    }

    public boolean completedOnce() {
        return completedOnce;
    }

    public boolean gathering() {
        return gathering;
    }

    public int comparatorSignal() {
        if (accumulatedTeachingQi <= 0) {
            return 0;
        }
        if (accumulatedTeachingQi >= ShanheConstants.QI_LAMP_TEACHING_TARGET) {
            return 15;
        }
        return Math.min(15, (int) Math.ceil(accumulatedTeachingQi * 15.0 / ShanheConstants.QI_LAMP_TEACHING_TARGET));
    }

    /**
     * 0 = empty, 1 = low (1..5), 2 = high (6..11), 3 = full/ready (12).
     */
    public int fillLevel() {
        if (accumulatedTeachingQi <= 0) {
            return 0;
        }
        if (accumulatedTeachingQi < 6) {
            return 1;
        }
        if (accumulatedTeachingQi < ShanheConstants.QI_LAMP_TEACHING_TARGET) {
            return 2;
        }
        return 3;
    }

    public Snapshot toSnapshot() {
        return new Snapshot(accumulatedTeachingQi, completedOnce, gathering, publicContributedQi);
    }

    public static QiLampRule fromSnapshot(Snapshot snapshot) {
        return new QiLampRule(snapshot.accumulatedTeachingQi(), snapshot.completedOnce(), snapshot.gathering(), snapshot.publicContributedQi());
    }
}
