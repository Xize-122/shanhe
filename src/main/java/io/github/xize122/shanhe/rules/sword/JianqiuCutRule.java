package io.github.xize122.shanhe.rules.sword;

import io.github.xize122.shanhe.api.ShanheConstants;
import io.github.xize122.shanhe.rules.qi.Realm;

import java.util.List;

/**
 * Pure rule for Qi-Condensation Jianqiu (剪秋) straight 3-block cut:
 * - Costs 6 personal qi on launch
 * - Stops immediately upon hitting a fence or solid obstacle
 * - Harvests ONLY the first valid mature crop (already harvested by another yields empty pass)
 */
public final class JianqiuCutRule {
    public record StepCell(boolean blocked, boolean matureCrop, boolean alreadyHarvestedByOther) {}

    public record CutOutcome(
            boolean executed,
            int qiSpent,
            int visitedCells,
            boolean stoppedByObstacle,
            int harvestedStepIndex
    ) {}

    private JianqiuCutRule() {}

    public static CutOutcome evaluate(Realm realm, int currentPersonalQi, List<StepCell> forwardCells) {
        if (realm == null || realm == Realm.MORTAL || currentPersonalQi < ShanheConstants.JIANQIU_QI_COST) {
            return new CutOutcome(false, 0, 0, false, -1);
        }

        int maxSteps = Math.min(ShanheConstants.JIANQIU_RANGE_QI_CONDENSATION, forwardCells == null ? 0 : forwardCells.size());
        int visited = 0;
        for (int i = 0; i < maxSteps; i++) {
            StepCell cell = forwardCells.get(i);
            if (cell.blocked()) {
                return new CutOutcome(true, ShanheConstants.JIANQIU_QI_COST, visited, true, -1);
            }
            visited++;
            if (cell.matureCrop() && !cell.alreadyHarvestedByOther()) {
                return new CutOutcome(true, ShanheConstants.JIANQIU_QI_COST, visited, false, i);
            }
        }
        return new CutOutcome(true, ShanheConstants.JIANQIU_QI_COST, visited, false, -1);
    }
}
