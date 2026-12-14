package io.github.xize122.shanhe.rules.formation;

import io.github.xize122.shanhe.api.ShanheConstants;
import io.github.xize122.shanhe.rules.qi.SpiritStoneRule;

/**
 * Dual-slot Qi Release Pedestal (双槽释灵座):
 * Holds up to 2 Low Spirit Stones, draining up to 4/round from each for a combined 8/round cap.
 * Bottom hopper extraction allowed strictly per-slot when stoneQi == 0 (empty shell).
 */
public final class DualReleasePedestalRule {
    public record Snapshot(boolean hasSlot0, int qi0, boolean hasSlot1, int qi1) {}

    private final ReleasePedestalRule slot0;
    private final ReleasePedestalRule slot1;

    public DualReleasePedestalRule() {
        this.slot0 = new ReleasePedestalRule();
        this.slot1 = new ReleasePedestalRule();
    }

    private DualReleasePedestalRule(ReleasePedestalRule s0, ReleasePedestalRule s1) {
        this.slot0 = s0;
        this.slot1 = s1;
    }

    public boolean insertStone(int qi) {
        return slot0.insertStone(qi) || slot1.insertStone(qi);
    }

    public int stepRelease(int demand) {
        if (demand <= 0) {
            return 0;
        }
        int capped = Math.min(ShanheConstants.DUAL_PEDESTAL_OUTPUT_PER_ROUND, demand);
        int from0 = slot0.stepRelease(Math.min(SpiritStoneRule.clampQi(80), capped));
        int rem = capped - from0;
        int from1 = rem > 0 ? slot1.stepRelease(rem) : 0;
        return from0 + from1;
    }

    public boolean canExtractBottomShell(int slot) {
        return slot == 0 ? slot0.canExtractBottomShell() : (slot == 1 && slot1.canExtractBottomShell());
    }

    public int extractBottomEmptyShell(int slot) {
        return slot == 0 ? slot0.extractBottomEmptyShell() : (slot == 1 ? slot1.extractBottomEmptyShell() : -1);
    }

    public ReleasePedestalRule slot(int idx) {
        return idx == 0 ? slot0 : slot1;
    }

    public int totalStoneQi() {
        return slot0.stoneQi() + slot1.stoneQi();
    }

    public Snapshot toSnapshot() {
        return new Snapshot(slot0.hasStone(), slot0.stoneQi(), slot1.hasStone(), slot1.stoneQi());
    }

    public static DualReleasePedestalRule fromSnapshot(Snapshot s) {
        return new DualReleasePedestalRule(
                new ReleasePedestalRule(s.hasSlot0(), s.qi0(), 0L),
                new ReleasePedestalRule(s.hasSlot1(), s.qi1(), 0L)
        );
    }
}
