package io.github.xize122.shanhe.rules.qi;

import io.github.xize122.shanhe.api.ShanheConstants;
import io.github.xize122.shanhe.rules.spell.DemonicDebtRule;
import io.github.xize122.shanhe.rules.spell.SpiritRootAffinityRule;

/**
 * Pure cultivation state ledger for a single player.
 * Separates personal qi, long-term true yuan, progress remainder, induction residual, and settle ticks.
 */
public final class CultivationLedger {
    public enum FocusMode {
        YUAN_FIRST,
        QI_FIRST
    }

    public record DirectRecoveryResult(
            int debtRepaid,
            int personalQiGained,
            int overflow
    ) {}

    public record RoundOutcome(
            int externalQiConsumed,
            int residualQiConsumed,
            int personalQiGained,
            int yuanSettledThisCycle,
            boolean settledCycleNow
    ) {}

    private Realm realm = Realm.MORTAL;
    private int trueYuan = 0;
    private int progressRemainder = 0;
    private int personalQi = 0;
    private int inductionResidualQi = 0;
    private boolean hasCompletedInduction = false;
    private boolean meditating = false;
    private int settleTickAccumulator = 0;
    private int cycleEarnedYuan = 0;
    private int cycleExternalRefinedQi = 0;
    private int currentSegmentCap = 0;
    private boolean foundationPillConsumed = false;
    private int breakthroughCooldownRounds = 0;
    private int spiritRootCount = 3;
    private boolean spiritRootInitialized = false;
    private int demonicDebt = 0;
    private FocusMode focusMode = FocusMode.YUAN_FIRST;
    private int recoveryQuietWaitRounds = 0;

    public boolean completeFirstInduction(int grantedResidualQi) {
        if (hasCompletedInduction || realm != Realm.MORTAL) {
            return false;
        }
        realm = Realm.QI_CONDENSATION;
        hasCompletedInduction = true;
        inductionResidualQi += Math.max(0, grantedResidualQi);
        currentSegmentCap = Realm.QI_CONDENSATION.yuanTarget();
        // Per first-release.md: the 8 kept points only enter cultivation progress;
        // personal Qi is replenished separately when sitting/practicing.
        return true;
    }

    public int maxYuanInCurrentSegment() {
        if (realm == Realm.MORTAL || realm.yuanTarget() <= 0) {
            return 0;
        }
        if (currentSegmentCap <= 0 || currentSegmentCap > realm.yuanTarget()) {
            return realm.yuanTarget();
        }
        return currentSegmentCap;
    }

    public boolean isAtSegmentBottleneck() {
        return realm != Realm.MORTAL && trueYuan >= maxYuanInCurrentSegment();
    }

    /**
     * How much external qi this player can still use for cultivation progress or personal qi recovery this round.
     */
    public int requestedExternalQiForMeditation() {
        if (realm == Realm.MORTAL || !meditating) {
            return 0;
        }
        boolean canProgressYuan = !isAtSegmentBottleneck();
        boolean canRecoverNow = needsPersonalRecovery() && recoveryQuietWaitRounds == 0;
        if (!canProgressYuan && !canRecoverNow) {
            return 0;
        }
        int yuanWant = canProgressYuan ? ShanheConstants.EARTH_QI_NORMAL_OUTPUT_PER_ROUND : 0;
        int qiWant = canRecoverNow ? Math.min(realm.meditationQiRecoveryPerRound(), remainingRecoveryNeed()) : 0;
        return Math.max(yuanWant, qiWant);
    }

    public int requestedExternalQiForStanding() {
        if (realm == Realm.MORTAL || meditating || recoveryQuietWaitRounds > 0 || !needsPersonalRecovery()) {
            return 0;
        }
        return Math.min(realm.standingQiRecoveryPerRound(), remainingRecoveryNeed());
    }

    public boolean needsPersonalRecovery() {
        return realm != Realm.MORTAL && (personalQi < realm.maxPersonalQi() || demonicDebt > 0);
    }

    public int remainingRecoveryNeed() {
        if (realm == Realm.MORTAL) {
            return 0;
        }
        return Math.max(0, demonicDebt) + Math.max(0, realm.maxPersonalQi() - personalQi);
    }

    public DirectRecoveryResult applyDirectQiRecovery(int amount) {
        int clamped = Math.max(0, amount);
        if (realm == Realm.MORTAL || clamped == 0) {
            return new DirectRecoveryResult(0, 0, clamped);
        }
        int debtPaid = Math.min(demonicDebt, clamped);
        demonicDebt -= debtPaid;
        int rem = clamped - debtPaid;
        int qiGain = Math.min(rem, Math.max(0, realm.maxPersonalQi() - personalQi));
        personalQi += qiGain;
        return new DirectRecoveryResult(debtPaid, qiGain, rem - qiGain);
    }

    public DirectRecoveryResult stepStandingRecoveryRound(int externalQiAvailable) {
        if (realm == Realm.MORTAL) {
            return new DirectRecoveryResult(0, 0, 0);
        }
        if (recoveryQuietWaitRounds > 0) {
            recoveryQuietWaitRounds--;
            return new DirectRecoveryResult(0, 0, 0);
        }
        int cap = Math.min(Math.max(0, externalQiAvailable), realm.standingQiRecoveryPerRound());
        return applyDirectQiRecovery(cap);
    }

    /**
     * Advances 1 round (20 effective game ticks).
     * Never advances on offline wall-clock or sleep.
     */
    public RoundOutcome advanceRound(int externalQiAvailable, boolean onMeditationMat, boolean activelyCultivating) {
        if (realm == Realm.MORTAL || !activelyCultivating) {
            return new RoundOutcome(0, 0, 0, 0, false);
        }

        boolean recoveryAllowedThisRound = (recoveryQuietWaitRounds == 0);
        if (recoveryQuietWaitRounds > 0) {
            recoveryQuietWaitRounds--;
        }

        int externalUsed = 0;
        int residualUsed = 0;
        int personalGained = 0;
        int recCap = onMeditationMat ? realm.meditationQiRecoveryPerRound() : realm.standingQiRecoveryPerRound();

        if (focusMode == FocusMode.QI_FIRST && meditating && recoveryAllowedThisRound && needsPersonalRecovery() && externalQiAvailable > 0) {
            int wantRecovery = Math.min(externalQiAvailable, Math.min(recCap, remainingRecoveryNeed()));
            if (wantRecovery > 0) {
                DirectRecoveryResult rec = applyDirectQiRecovery(wantRecovery);
                int spentForRecovery = rec.debtRepaid() + rec.personalQiGained();
                externalUsed += spentForRecovery;
                personalGained += rec.personalQiGained();
            }
        }

        int costPerYuan = realm.qiPerYuan();
        int maxYuanPerCycle = onMeditationMat ? 2 : 1;
        int availForYuan = Math.max(0, externalQiAvailable - externalUsed);

        if (!isAtSegmentBottleneck() && costPerYuan > 0) {
            // Maximum total qi that could ever be refined inside this 1,200-tick cycle,
            // respecting both cycle cap and segment bottleneck.
            int remainingYuanAllowedInSegment = maxYuanInCurrentSegment() - trueYuan;
            int remainingYuanInCycle = Math.max(0, maxYuanPerCycle - cycleEarnedYuan);
            int maxYuanAchievable = Math.min(remainingYuanAllowedInSegment, remainingYuanInCycle);
            int maxUsefulProgressTotal = maxYuanAchievable * costPerYuan;
            int neededToCap = Math.max(0, maxUsefulProgressTotal - progressRemainder);

            if (neededToCap > 0) {
                if (availForYuan > 0) {
                    int usedForYuan = Math.min(availForYuan, neededToCap);
                    externalUsed += usedForYuan;
                    int refinedGain = spiritRootInitialized
                            ? Math.max(1, SpiritRootAffinityRule.applyPersonalRefinement(usedForYuan, spiritRootCount))
                            : usedForYuan;
                    int appliedGain = Math.min(refinedGain, neededToCap);
                    progressRemainder += appliedGain;
                    cycleExternalRefinedQi += usedForYuan;
                    neededToCap -= appliedGain;
                }
                if (neededToCap > 0 && inductionResidualQi > 0) {
                    residualUsed = Math.min(inductionResidualQi, neededToCap);
                    inductionResidualQi -= residualUsed;
                    progressRemainder += residualUsed;
                    cycleExternalRefinedQi += residualUsed;
                }
            }
        }

        // Remaining external qi from this round can replenish personal qi (or repay debt 1:1) while meditating
        int leftoverExternal = Math.max(0, externalQiAvailable - externalUsed);
        if (meditating && recoveryAllowedThisRound && leftoverExternal > 0 && needsPersonalRecovery()) {
            int wantRecovery = Math.min(leftoverExternal, Math.min(recCap, remainingRecoveryNeed()));
            if (wantRecovery > 0) {
                DirectRecoveryResult rec = applyDirectQiRecovery(wantRecovery);
                int spentForRecovery = rec.debtRepaid() + rec.personalQiGained();
                externalUsed += spentForRecovery;
                personalGained += rec.personalQiGained();
            }
        }

        settleTickAccumulator += ShanheConstants.TICKS_PER_ROUND;
        int settledNowYuan = 0;
        boolean settledCycle = false;

        if (settleTickAccumulator >= ShanheConstants.CULTIVATION_SETTLE_TICKS) {
            settleTickAccumulator -= ShanheConstants.CULTIVATION_SETTLE_TICKS;
            settledCycle = true;

            if (!isAtSegmentBottleneck() && costPerYuan > 0) {
                // Personal guarantee (04-qi.md): fills missing progress up to the 1st base true yuan if under-supplied
                if (cycleEarnedYuan == 0 && progressRemainder < costPerYuan) {
                    progressRemainder = costPerYuan;
                }
                int possibleYuan = progressRemainder / costPerYuan;
                int capRemaining = Math.max(0, maxYuanInCurrentSegment() - trueYuan);
                int cycleRemaining = Math.max(0, maxYuanPerCycle - cycleEarnedYuan);
                settledNowYuan = Math.min(possibleYuan, Math.min(capRemaining, cycleRemaining));
                if (settledNowYuan > 0) {
                    trueYuan += settledNowYuan;
                    progressRemainder -= settledNowYuan * costPerYuan;
                }
            }
            cycleEarnedYuan = 0;
            cycleExternalRefinedQi = 0;
        }

        return new RoundOutcome(externalUsed, residualUsed, personalGained, settledNowYuan, settledCycle);
    }

    public CultivationLedger copyForClone(boolean isWasDeath) {
        CultivationLedger copy = new CultivationLedger();
        copy.realm = this.realm;
        copy.trueYuan = this.trueYuan;
        copy.progressRemainder = this.progressRemainder;
        copy.inductionResidualQi = this.inductionResidualQi;
        copy.hasCompletedInduction = this.hasCompletedInduction;
        copy.meditating = false; // transient state never persists across clone/disconnect
        copy.settleTickAccumulator = this.settleTickAccumulator;
        copy.cycleEarnedYuan = this.cycleEarnedYuan;
        copy.cycleExternalRefinedQi = this.cycleExternalRefinedQi;
        copy.currentSegmentCap = this.currentSegmentCap;
        copy.foundationPillConsumed = this.foundationPillConsumed;
        copy.breakthroughCooldownRounds = this.breakthroughCooldownRounds;
        copy.spiritRootCount = this.spiritRootCount;
        copy.spiritRootInitialized = this.spiritRootInitialized;
        copy.demonicDebt = this.demonicDebt;
        copy.focusMode = this.focusMode;
        copy.recoveryQuietWaitRounds = isWasDeath ? 2 : this.recoveryQuietWaitRounds;
        copy.personalQi = isWasDeath ? 0 : this.personalQi;
        return copy;
    }

    public CultivationSnapshot toSnapshot() {
        return new CultivationSnapshot(
                realm.index(),
                trueYuan,
                progressRemainder,
                personalQi,
                inductionResidualQi,
                hasCompletedInduction,
                meditating,
                settleTickAccumulator,
                foundationPillConsumed,
                breakthroughCooldownRounds,
                spiritRootCount,
                demonicDebt
        );
    }

    public void restore(
            Realm realm,
            int trueYuan,
            int progressRemainder,
            int personalQi,
            int inductionResidualQi,
            boolean hasCompletedInduction,
            boolean meditating,
            int settleTickAccumulator,
            int cycleEarnedYuan,
            int cycleExternalRefinedQi,
            int currentSegmentCap
    ) {
        restore(realm, trueYuan, progressRemainder, personalQi, inductionResidualQi, hasCompletedInduction,
                meditating, settleTickAccumulator, cycleEarnedYuan, cycleExternalRefinedQi, currentSegmentCap,
                false, 0);
    }

    public void restore(
            Realm realm,
            int trueYuan,
            int progressRemainder,
            int personalQi,
            int inductionResidualQi,
            boolean hasCompletedInduction,
            boolean meditating,
            int settleTickAccumulator,
            int cycleEarnedYuan,
            int cycleExternalRefinedQi,
            int currentSegmentCap,
            boolean foundationPillConsumed,
            int breakthroughCooldownRounds
    ) {
        restore(realm, trueYuan, progressRemainder, personalQi, inductionResidualQi, hasCompletedInduction,
                meditating, settleTickAccumulator, cycleEarnedYuan, cycleExternalRefinedQi, currentSegmentCap,
                foundationPillConsumed, breakthroughCooldownRounds, this.spiritRootCount, this.spiritRootInitialized, this.demonicDebt);
    }

    public void restore(
            Realm realm,
            int trueYuan,
            int progressRemainder,
            int personalQi,
            int inductionResidualQi,
            boolean hasCompletedInduction,
            boolean meditating,
            int settleTickAccumulator,
            int cycleEarnedYuan,
            int cycleExternalRefinedQi,
            int currentSegmentCap,
            boolean foundationPillConsumed,
            int breakthroughCooldownRounds,
            int spiritRootCount,
            boolean spiritRootInitialized,
            int demonicDebt
    ) {
        this.realm = realm;
        this.trueYuan = Math.max(0, trueYuan);
        this.progressRemainder = Math.max(0, progressRemainder);
        this.personalQi = Math.max(0, Math.min(realm.maxPersonalQi(), personalQi));
        this.inductionResidualQi = Math.max(0, inductionResidualQi);
        this.hasCompletedInduction = hasCompletedInduction;
        this.meditating = meditating;
        this.settleTickAccumulator = Math.max(0, Math.min(ShanheConstants.CULTIVATION_SETTLE_TICKS - 1, settleTickAccumulator));
        this.cycleEarnedYuan = Math.max(0, cycleEarnedYuan);
        this.cycleExternalRefinedQi = Math.max(0, cycleExternalRefinedQi);
        this.currentSegmentCap = currentSegmentCap > 0 ? currentSegmentCap : realm.yuanTarget();
        this.foundationPillConsumed = foundationPillConsumed;
        this.breakthroughCooldownRounds = Math.max(0, breakthroughCooldownRounds);
        this.spiritRootCount = SpiritRootAffinityRule.clampRoots(spiritRootCount);
        this.spiritRootInitialized = spiritRootInitialized;
        this.demonicDebt = Math.max(0, demonicDebt);
    }

    public void markFoundationPillConsumed() {
        this.foundationPillConsumed = true;
    }

    public boolean foundationPillConsumed() {
        return foundationPillConsumed;
    }

    public void clearFoundationPillConsumed() {
        this.foundationPillConsumed = false;
    }

    public int breakthroughCooldownRounds() {
        return breakthroughCooldownRounds;
    }

    public void setBreakthroughCooldownRounds(int rounds) {
        this.breakthroughCooldownRounds = Math.max(0, rounds);
    }

    public void tickBreakthroughCooldown() {
        if (breakthroughCooldownRounds > 0) {
            breakthroughCooldownRounds--;
        }
    }

    public boolean promoteToFoundation() {
        if (realm != Realm.QI_CONDENSATION) {
            return false;
        }
        this.realm = Realm.FOUNDATION;
        this.trueYuan = 0;
        this.progressRemainder = 0;
        this.cycleEarnedYuan = 0;
        this.cycleExternalRefinedQi = 0;
        this.currentSegmentCap = Realm.FOUNDATION.yuanTarget();
        this.foundationPillConsumed = false;
        this.breakthroughCooldownRounds = 0;
        this.personalQi = Math.min(this.personalQi, Realm.FOUNDATION.maxPersonalQi());
        return true;
    }

    public boolean promoteToGoldenCore() {
        if (realm != Realm.FOUNDATION) {
            return false;
        }
        this.realm = Realm.GOLDEN_CORE;
        this.trueYuan = 0;
        this.progressRemainder = 0;
        this.cycleEarnedYuan = 0;
        this.cycleExternalRefinedQi = 0;
        this.currentSegmentCap = Realm.GOLDEN_CORE.yuanTarget();
        this.breakthroughCooldownRounds = 0;
        this.personalQi = Math.min(this.personalQi, Realm.GOLDEN_CORE.maxPersonalQi());
        return true;
    }

    public Realm realm() { return realm; }
    public int trueYuan() { return trueYuan; }
    public int progressRemainder() { return progressRemainder; }
    public int personalQi() { return personalQi; }
    public int inductionResidualQi() { return inductionResidualQi; }
    public boolean hasCompletedInduction() { return hasCompletedInduction; }
    public boolean meditating() { return meditating; }
    public void setMeditating(boolean meditating) { this.meditating = meditating; }
    public int settleTickAccumulator() { return settleTickAccumulator; }
    public int cycleEarnedYuan() { return cycleEarnedYuan; }
    public int cycleExternalRefinedQi() { return cycleExternalRefinedQi; }
    public int currentSegmentCap() { return currentSegmentCap; }
    public void setCurrentSegmentCap(int cap) { this.currentSegmentCap = Math.max(0, cap); }
    public void setPersonalQi(int personalQi) {
        this.personalQi = Math.max(0, Math.min(realm.maxPersonalQi(), personalQi));
    }

    public int spiritRootCount() { return spiritRootCount; }
    public boolean spiritRootInitialized() { return spiritRootInitialized; }
    public void setSpiritRootCount(int spiritRootCount) {
        this.spiritRootCount = SpiritRootAffinityRule.clampRoots(spiritRootCount);
        this.spiritRootInitialized = true;
    }

    public int demonicDebt() { return demonicDebt; }
    public void setDemonicDebt(int demonicDebt) {
        this.demonicDebt = Math.max(0, demonicDebt);
    }
    public int incurDemonicDebt(int drawnQi) {
        int added = DemonicDebtRule.computeDebt(drawnQi);
        this.demonicDebt += added;
        return added;
    }
    public void repayDemonicDebt(int payment) {
        this.demonicDebt = DemonicDebtRule.repayDebt(this.demonicDebt, payment);
    }

    public FocusMode focusMode() { return focusMode; }
    public void setFocusMode(FocusMode focusMode) {
        this.focusMode = focusMode == null ? FocusMode.YUAN_FIRST : focusMode;
    }

    public int recoveryQuietWaitRounds() { return recoveryQuietWaitRounds; }
    public void setRecoveryQuietWaitRounds(int rounds) {
        this.recoveryQuietWaitRounds = Math.max(0, Math.min(2, rounds));
    }
    public void interruptQiRecovery() {
        this.recoveryQuietWaitRounds = 2;
    }
}
