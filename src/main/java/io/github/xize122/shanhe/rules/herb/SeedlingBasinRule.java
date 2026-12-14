package io.github.xize122.shanhe.rules.herb;

import io.github.xize122.shanhe.api.ShanheConstants;

/**
 * Pure rule state for Seedling Basin (育种盆):
 * Converts 1 base substrate + 6 earth qi over 3 rounds (2/round) on moist farmland into 1 spirit seed.
 * True block removal disperses unfinished qi via {@link #disperseOnBreak()};
 * chunk unload preserves progress via {@link #toSnapshot()} / {@link #fromSnapshot(Snapshot)}.
 */
public final class SeedlingBasinRule {
    public record Snapshot(String activeHerbId, int accumulatedQi, boolean outputReady) {}

    private HerbType activeHerb;
    private int accumulatedQi;
    private boolean outputReady;

    public SeedlingBasinRule() {
        this(null, 0, false);
    }

    public SeedlingBasinRule(HerbType activeHerb, int accumulatedQi, boolean outputReady) {
        this.activeHerb = activeHerb;
        this.accumulatedQi = Math.max(0, Math.min(ShanheConstants.SEEDLING_BASIN_QI_COST, accumulatedQi));
        this.outputReady = outputReady && activeHerb != null;
    }

    public boolean insertSubstrate(HerbType type) {
        if (type == null || activeHerb != null || outputReady) {
            return false;
        }
        this.activeHerb = type;
        this.accumulatedQi = 0;
        this.outputReady = false;
        return true;
    }

    public int neededThisRound(boolean onMoistFarmland) {
        if (!onMoistFarmland || activeHerb == null || outputReady) {
            return 0;
        }
        return Math.min(
                ShanheConstants.EARTH_QI_NORMAL_OUTPUT_PER_ROUND,
                ShanheConstants.SEEDLING_BASIN_QI_COST - accumulatedQi
        );
    }

    public boolean stepRound(int grantedQi, boolean onMoistFarmland) {
        if (!onMoistFarmland || activeHerb == null || outputReady || grantedQi <= 0) {
            return false;
        }
        int room = ShanheConstants.SEEDLING_BASIN_QI_COST - accumulatedQi;
        int added = Math.min(room, grantedQi);
        accumulatedQi += added;
        if (accumulatedQi >= ShanheConstants.SEEDLING_BASIN_QI_COST) {
            outputReady = true;
            return true;
        }
        return false;
    }

    public HerbType takeCompletedSeed() {
        if (!outputReady || activeHerb == null) {
            return null;
        }
        HerbType result = activeHerb;
        this.activeHerb = null;
        this.accumulatedQi = 0;
        this.outputReady = false;
        return result;
    }

    /**
     * MUST ONLY be called on true block removal. Disperses unfinished qi.
     */
    public void disperseOnBreak() {
        this.accumulatedQi = 0;
    }

    public HerbType activeHerb() { return activeHerb; }
    public int accumulatedQi() { return accumulatedQi; }
    public boolean outputReady() { return outputReady; }

    public int comparatorSignal() {
        if (outputReady) {
            return 15;
        }
        if (activeHerb == null) {
            return 0;
        }
        return 1 + (accumulatedQi * 13 / ShanheConstants.SEEDLING_BASIN_QI_COST);
    }

    public Snapshot toSnapshot() {
        return new Snapshot(activeHerb == null ? "" : activeHerb.id(), accumulatedQi, outputReady);
    }

    public static SeedlingBasinRule fromSnapshot(Snapshot snap) {
        HerbType type = snap.activeHerbId().isEmpty() ? null : HerbType.fromId(snap.activeHerbId());
        return new SeedlingBasinRule(type, snap.accumulatedQi(), snap.outputReady());
    }
}
