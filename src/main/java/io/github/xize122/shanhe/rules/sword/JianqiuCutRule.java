package io.github.xize122.shanhe.rules.sword;

import io.github.xize122.shanhe.api.ShanheConstants;
import io.github.xize122.shanhe.rules.qi.Realm;

import java.util.ArrayList;
import java.util.List;

/**
 * Pure rule for Qi-Condensation Jianqiu (剪秋) straight 3-block cut and Golden Core+ 4-block sweep:
 * - Costs 6 personal qi on launch
 * - Stops immediately upon hitting a fence or solid obstacle
 * - Qi Condensation/Foundation harvests ONLY the first valid mature crop (already harvested by another yields empty pass)
 * - Golden Core+ sweeps up to 4 blocks, harvesting every valid mature crop, skipping immature, and ignoring stolen ones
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

    public record MultiCutOutcome(
            boolean executed,
            int qiSpent,
            int visitedCells,
            boolean stoppedByObstacle,
            List<Integer> harvestedIndices,
            List<Integer> skippedImmatureIndices,
            List<Integer> emptyAlreadyHarvestedIndices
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

    public static MultiCutOutcome evaluateMulti(Realm realm, int currentPersonalQi, List<StepCell> forwardCells) {
        if (realm == null || realm == Realm.MORTAL || currentPersonalQi < ShanheConstants.JIANQIU_QI_COST) {
            return new MultiCutOutcome(false, 0, 0, false, List.of(), List.of(), List.of());
        }
        boolean multiTarget = realm.index() >= Realm.GOLDEN_CORE.index();
        int range = multiTarget ? 4 : ShanheConstants.JIANQIU_RANGE_QI_CONDENSATION;
        int maxSteps = Math.min(range, forwardCells == null ? 0 : forwardCells.size());
        int visited = 0;
        List<Integer> harvested = new ArrayList<>();
        List<Integer> skippedImmature = new ArrayList<>();
        List<Integer> emptyStolen = new ArrayList<>();

        for (int i = 0; i < maxSteps; i++) {
            StepCell cell = forwardCells.get(i);
            if (cell.blocked()) {
                return new MultiCutOutcome(
                        true,
                        ShanheConstants.JIANQIU_QI_COST,
                        visited,
                        true,
                        List.copyOf(harvested),
                        List.copyOf(skippedImmature),
                        List.copyOf(emptyStolen)
                );
            }
            visited++;
            if (cell.alreadyHarvestedByOther()) {
                emptyStolen.add(i);
            } else if (cell.matureCrop()) {
                harvested.add(i);
                if (!multiTarget) {
                    return new MultiCutOutcome(
                            true,
                            ShanheConstants.JIANQIU_QI_COST,
                            visited,
                            false,
                            List.copyOf(harvested),
                            List.copyOf(skippedImmature),
                            List.copyOf(emptyStolen)
                    );
                }
            } else {
                skippedImmature.add(i);
            }
        }

        return new MultiCutOutcome(
                true,
                ShanheConstants.JIANQIU_QI_COST,
                visited,
                false,
                List.copyOf(harvested),
                List.copyOf(skippedImmature),
                List.copyOf(emptyStolen)
        );
    }
}
