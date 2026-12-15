package io.github.xize122.shanhe.rules.furnace;

import io.github.xize122.shanhe.api.ShanheConstants;

/**
 * Pure rule state machine for Forging Furnace Core (炼器炉芯).
 * Single-block Tier 1 supports up to temp 11 (allowing spirit copper @ 9, iron sword blank @ 9,
 * and heat-resistant spirit gold @ 11).
 */
public final class ForgingFurnaceRule {
    public enum State {
        IDLE,
        FORGING,
        COOLING_HOLD,
        OUTPUT_READY
    }

    public record Snapshot(
            State state,
            String activeRecipeId,
            int furnaceTier,
            int targetTemp,
            int currentTemp,
            int remainingHeat,
            int roundProgress,
            int experienceCount,
            boolean outputReady
    ) {}

    private State state = State.IDLE;
    private ForgingRecipeDef activeRecipe;
    private int furnaceTier = 1;
    private int targetTemp = 9;
    private int currentTemp = 0;
    private int remainingHeat = 0;
    private int roundProgress = 0;
    private int experienceCount = 0;
    private boolean outputReady = false;

    public int maxSupportedTemp() {
        return furnaceTier >= 3 ? ShanheConstants.FURNACE_TEMP_MAX : ShanheConstants.FORGING_TIER1_MAX_TEMP;
    }

    public void setFurnaceTier(int tier) {
        this.furnaceTier = Math.max(1, Math.min(3, tier));
        if (this.targetTemp > maxSupportedTemp()) {
            this.targetTemp = maxSupportedTemp();
        }
        if (state == State.FORGING && activeRecipe != null && activeRecipe.requiredTemp() > maxSupportedTemp()) {
            state = State.COOLING_HOLD;
        }
    }

    public void addFuel(int heatUnits) {
        if (heatUnits > 0) {
            this.remainingHeat += heatUnits;
        }
    }

    public void adjustTemp(int target) {
        this.targetTemp = Math.max(0, Math.min(maxSupportedTemp(), target));
    }

    public boolean startBatch(ForgingRecipeDef recipe, boolean backRedstoneLocked) {
        if (backRedstoneLocked || state != State.IDLE || outputReady || activeRecipe != null) {
            return false;
        }
        if (recipe.requiredTemp() > maxSupportedTemp()) {
            return false;
        }
        this.activeRecipe = recipe;
        this.state = State.FORGING;
        this.roundProgress = 0;
        if (this.targetTemp < recipe.requiredTemp()) {
            this.targetTemp = Math.min(maxSupportedTemp(), recipe.requiredTemp());
        }
        return true;
    }

    public int qiNeededThisRound() {
        if ((state == State.FORGING || state == State.COOLING_HOLD) && activeRecipe != null) {
            return activeRecipe.qiPerRound();
        }
        return 0;
    }

    public void stepRound(int qiGranted) {
        if ((state != State.FORGING && state != State.COOLING_HOLD) || activeRecipe == null) {
            if (remainingHeat <= 0) currentTemp = 0;
            return;
        }
        if (activeRecipe.requiredTemp() > maxSupportedTemp()
                || qiGranted < activeRecipe.qiPerRound()
                || remainingHeat < activeRecipe.heatPerRound()) {
            state = State.COOLING_HOLD;
            return;
        }
        state = State.FORGING;
        remainingHeat -= activeRecipe.heatPerRound();
        currentTemp = Math.min(maxSupportedTemp(), targetTemp);
        if (currentTemp >= activeRecipe.requiredTemp()) {
            roundProgress++;
            if (roundProgress >= activeRecipe.totalRounds()) {
                outputReady = true;
                state = State.OUTPUT_READY;
                roundProgress = 0;
                experienceCount++;
            }
        }
    }

    public String takeOutputRecipeId() {
        if (!outputReady || activeRecipe == null) {
            return null;
        }
        String id = activeRecipe.id();
        activeRecipe = null;
        outputReady = false;
        state = State.IDLE;
        return id;
    }

    public boolean onTrueBlockRemovedHasEmbryo() {
        boolean inProgress = (state == State.FORGING || state == State.COOLING_HOLD) && activeRecipe != null && !outputReady;
        activeRecipe = null;
        state = State.IDLE;
        roundProgress = 0;
        return inProgress;
    }

    public int comparatorSignal() {
        if (outputReady) return 15;
        if (state == State.IDLE || activeRecipe == null) return 0;
        return Math.max(1, Math.min(14, 1 + (roundProgress * 13 / activeRecipe.totalRounds())));
    }

    public State state() { return state; }
    public ForgingRecipeDef activeRecipe() { return activeRecipe; }
    public int furnaceTier() { return furnaceTier; }
    public int targetTemp() { return targetTemp; }
    public int currentTemp() { return currentTemp; }
    public int remainingHeat() { return remainingHeat; }
    public int roundProgress() { return roundProgress; }
    public int experienceCount() { return experienceCount; }
    public boolean outputReady() { return outputReady; }

    public Snapshot toSnapshot() {
        return new Snapshot(
                state,
                activeRecipe == null ? "" : activeRecipe.id(),
                furnaceTier,
                targetTemp,
                currentTemp,
                remainingHeat,
                roundProgress,
                experienceCount,
                outputReady
        );
    }

    public static ForgingFurnaceRule fromSnapshot(Snapshot s) {
        ForgingFurnaceRule r = new ForgingFurnaceRule();
        r.state = s.state();
        r.activeRecipe = s.activeRecipeId().isEmpty() ? null : ForgingRecipeDef.fromId(s.activeRecipeId());
        r.furnaceTier = Math.max(1, s.furnaceTier());
        r.targetTemp = s.targetTemp();
        r.currentTemp = s.currentTemp();
        r.remainingHeat = Math.max(0, s.remainingHeat());
        r.roundProgress = Math.max(0, s.roundProgress());
        r.experienceCount = Math.max(0, s.experienceCount());
        r.outputReady = s.outputReady();
        return r;
    }
}
