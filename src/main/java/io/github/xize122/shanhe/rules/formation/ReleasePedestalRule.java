package io.github.xize122.shanhe.rules.formation;

import io.github.xize122.shanhe.rules.qi.SpiritStoneRule;

/**
 * Pure rule state machine for the Single-Slot Qi Release Pedestal (散气台·单格).
 * - Holds at most 1 Low Spirit Stone (0..80 qi).
 * - Smoothly releases up to 4 qi per round to meet consumer demand.
 * - Bottom hopper/pipe extraction is strictly forbidden until stoneQi == 0 (empty shell).
 */
public final class ReleasePedestalRule {
    public record Snapshot(boolean hasStone, int stoneQi, long totalReleasedQi) {}

    private boolean hasStone;
    private int stoneQi;
    private long totalReleasedQi;

    public ReleasePedestalRule() {
        this(false, 0, 0L);
    }

    public ReleasePedestalRule(boolean hasStone, int stoneQi, long totalReleasedQi) {
        this.hasStone = hasStone;
        this.stoneQi = hasStone ? SpiritStoneRule.clampQi(stoneQi) : 0;
        this.totalReleasedQi = Math.max(0L, totalReleasedQi);
    }

    public boolean insertStone(int qi) {
        if (hasStone) {
            return false;
        }
        int clamped = SpiritStoneRule.clampQi(qi);
        if (clamped <= 0) {
            return false;
        }
        this.hasStone = true;
        this.stoneQi = clamped;
        return true;
    }

    public boolean canExtractBottomShell() {
        return SpiritStoneRule.canExtractEmptyShellFromBottom(hasStone, stoneQi);
    }

    public int takeStoneOrShell() {
        if (!hasStone) {
            return -1;
        }
        int q = stoneQi;
        hasStone = false;
        stoneQi = 0;
        return q;
    }

    public int extractBottomEmptyShell() {
        if (!canExtractBottomShell()) {
            return -1;
        }
        hasStone = false;
        stoneQi = 0;
        return 0;
    }

    /**
     * Releases up to min(4, demand, stoneQi) qi this round.
     */
    public int stepRelease(int demand) {
        if (!hasStone || stoneQi <= 0 || demand <= 0) {
            return 0;
        }
        SpiritStoneRule.TransferResult res = SpiritStoneRule.release(stoneQi, demand);
        this.stoneQi = res.newStoneQi();
        this.totalReleasedQi += res.transferredQi();
        return res.transferredQi();
    }

    public boolean hasStone() { return hasStone; }
    public int stoneQi() { return stoneQi; }
    public long totalReleasedQi() { return totalReleasedQi; }

    public Snapshot toSnapshot() {
        return new Snapshot(hasStone, stoneQi, totalReleasedQi);
    }

    public static ReleasePedestalRule fromSnapshot(Snapshot s) {
        return new ReleasePedestalRule(s.hasStone(), s.stoneQi(), s.totalReleasedQi());
    }
}
