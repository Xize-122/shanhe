package io.github.xize122.shanhe.rules.furnace;

import io.github.xize122.shanhe.api.ShanheConstants;

/**
 * Pure rule state machine for the Alchemy Furnace (炼丹炉芯).
 * Supports single-block Tier 1 (maxTemp=7), Sancai Tier 2 (maxTemp=11), Bagua Tier 3 (maxTemp=15).
 * Enforces closed in-progress slot, warm hold (30 cumulative rounds, +2 rewarm heat),
 * 3-round overheat ruin, and immediate refusal if recipe requiredTemp > maxSupportedTemp.
 */
public final class AlchemyFurnaceRule {
    public enum State {
        IDLE,
        BREWING,
        WARM_HOLD,
        OUTPUT_CLOGGED
    }

    public enum StartResult {
        STARTED,
        REFUSED_TEMP_LIMIT,
        REFUSED_BACK_REDSTONE,
        REFUSED_OUTPUT_CLOGGED,
        REFUSED_ALREADY_RUNNING,
        REFUSED_INSUFFICIENT_MATERIALS
    }

    public record Snapshot(
            State state,
            String activeRecipeId,
            int furnaceTier,
            int damperTargetTemp,
            int currentTemp,
            int remainingHeat,
            int roundProgress,
            int warmHoldUsedRounds,
            int overheatRounds,
            boolean needRewarmFee,
            int experienceCount,
            boolean outputReadyProduct,
            boolean outputReadyBottle,
            boolean outputReadyDregs
    ) {}

    private State state = State.IDLE;
    private AlchemyRecipeDef activeRecipe;
    private int furnaceTier = 1;
    private int damperTargetTemp = 6;
    private int currentTemp = 0;
    private int remainingHeat = 0;
    private int roundProgress = 0;
    private int warmHoldUsedRounds = 0;
    private int overheatRounds = 0;
    private boolean needRewarmFee = false;
    private int experienceCount = 0;
    private boolean outputReadyProduct = false;
    private boolean outputReadyBottle = false;
    private boolean outputReadyDregs = false;

    public int maxSupportedTemp() {
        return switch (furnaceTier) {
            case 1 -> ShanheConstants.ALCHEMY_TIER1_MAX_TEMP;
            case 2 -> ShanheConstants.ALCHEMY_TIER2_MAX_TEMP;
            default -> ShanheConstants.ALCHEMY_TIER3_MAX_TEMP;
        };
    }

    public void setFurnaceTier(int tier) {
        this.furnaceTier = Math.max(1, Math.min(3, tier));
        if (this.damperTargetTemp > maxSupportedTemp()) {
            this.damperTargetTemp = maxSupportedTemp();
        }
        // Smooth downgrade: if currently running a recipe requiring higher temp than new tier,
        // halt progress gracefully into warm hold or cancel? Per 17-multiblocks: higher-tier recipe pauses,
        // ordinary recipes within new temp limit keep running!
        if (state == State.BREWING && activeRecipe != null && activeRecipe.requiredTemp() > maxSupportedTemp()) {
            state = State.WARM_HOLD;
            needRewarmFee = true;
        }
    }

    public void adjustDamper(int targetTemp) {
        this.damperTargetTemp = Math.max(0, Math.min(maxSupportedTemp(), targetTemp));
    }

    public void addFuel(int heatUnits) {
        if (heatUnits > 0) {
            this.remainingHeat += heatUnits;
        }
    }

    public StartResult canStart(AlchemyRecipeDef recipe, boolean backRedstoneLocked, boolean hasAllMaterials) {
        if (backRedstoneLocked) {
            return StartResult.REFUSED_BACK_REDSTONE;
        }
        if (outputReadyProduct || outputReadyBottle || outputReadyDregs || state == State.OUTPUT_CLOGGED) {
            return StartResult.REFUSED_OUTPUT_CLOGGED;
        }
        if (state != State.IDLE || activeRecipe != null) {
            return StartResult.REFUSED_ALREADY_RUNNING;
        }
        if (recipe.requiredTemp() > maxSupportedTemp()) {
            return StartResult.REFUSED_TEMP_LIMIT;
        }
        if (!hasAllMaterials) {
            return StartResult.REFUSED_INSUFFICIENT_MATERIALS;
        }
        return StartResult.STARTED;
    }

    public StartResult startBatch(AlchemyRecipeDef recipe, boolean backRedstoneLocked, boolean hasAllMaterials) {
        StartResult check = canStart(recipe, backRedstoneLocked, hasAllMaterials);
        if (check != StartResult.STARTED) {
            return check;
        }
        this.activeRecipe = recipe;
        this.state = State.BREWING;
        this.roundProgress = 0;
        this.warmHoldUsedRounds = 0;
        this.overheatRounds = 0;
        this.needRewarmFee = false;
        if (this.damperTargetTemp < recipe.requiredTemp()) {
            this.damperTargetTemp = Math.min(maxSupportedTemp(), recipe.requiredTemp());
        }
        return StartResult.STARTED;
    }

    public int qiNeededThisRound(boolean sideWarmHoldSignal) {
        if (state == State.BREWING && activeRecipe != null && !sideWarmHoldSignal) {
            if (activeRecipe.requiredTemp() > maxSupportedTemp()) {
                return 0;
            }
            return activeRecipe.qiPerRound();
        }
        return 0;
    }

    public void stepRound(int qiGranted, boolean hasCampfireBottomHeat, boolean sideWarmHoldSignal) {
        if (state == State.IDLE || state == State.OUTPUT_CLOGGED || activeRecipe == null) {
            if (!hasCampfireBottomHeat && remainingHeat <= 0) {
                currentTemp = 0;
            } else if (hasCampfireBottomHeat) {
                currentTemp = Math.min(3, damperTargetTemp);
            }
            return;
        }

        // Handle tier downgrade pause if recipe exceeds current structure limit
        if (activeRecipe.requiredTemp() > maxSupportedTemp()) {
            enterOrStepWarmHold(hasCampfireBottomHeat);
            return;
        }

        // Determine if we can actively brew this round
        int extraRewarm = needRewarmFee ? ShanheConstants.REWARM_HEAT_COST : 0;
        int totalHeatNeeded = activeRecipe.heatPerRound() + extraRewarm;
        boolean enoughQi = qiGranted >= activeRecipe.qiPerRound();
        boolean enoughHeat = remainingHeat >= totalHeatNeeded;

        if (sideWarmHoldSignal || !enoughQi || !enoughHeat) {
            enterOrStepWarmHold(hasCampfireBottomHeat);
            return;
        }

        // Resume or continue active brewing
        remainingHeat -= totalHeatNeeded;
        needRewarmFee = false;
        state = State.BREWING;
        currentTemp = Math.min(maxSupportedTemp(), damperTargetTemp);

        // Overheat check: furnace temp >= 15 OR > recipe.requiredTemp() + 2
        boolean overheated = currentTemp >= ShanheConstants.FURNACE_TEMP_MAX
                || currentTemp > activeRecipe.requiredTemp() + 2;
        if (overheated) {
            overheatRounds++;
            if (overheatRounds >= ShanheConstants.OVERHEAT_RUIN_ROUNDS) {
                ruinToDregs();
                return;
            }
        } else {
            overheatRounds = 0;
        }

        // Advance progress if temperature is at least recipe requirement (or within -1 tolerance? Exact >= requiredTemp)
        if (currentTemp >= activeRecipe.requiredTemp()) {
            roundProgress++;
            if (roundProgress >= activeRecipe.totalRounds()) {
                completeBatch();
            }
        }
    }

    private void enterOrStepWarmHold(boolean hasCampfireBottomHeat) {
        if (!hasCampfireBottomHeat) {
            // No bottom heat to hold temperature: fails immediately to dregs
            ruinToDregs();
            return;
        }
        state = State.WARM_HOLD;
        needRewarmFee = true;
        currentTemp = 3;
        warmHoldUsedRounds++;
        if (warmHoldUsedRounds > ShanheConstants.WARM_HOLD_MAX_ROUNDS) {
            ruinToDregs();
        }
    }

    private void completeBatch() {
        this.outputReadyProduct = true;
        this.outputReadyBottle = true;
        this.outputReadyDregs = false;
        this.activeRecipe = null;
        this.state = State.OUTPUT_CLOGGED;
        this.roundProgress = 0;
        this.overheatRounds = 0;
        this.needRewarmFee = false;
        this.experienceCount++;
    }

    private void ruinToDregs() {
        this.outputReadyProduct = false;
        this.outputReadyBottle = this.activeRecipe != null;
        this.outputReadyDregs = true;
        this.activeRecipe = null;
        this.state = State.OUTPUT_CLOGGED;
        this.roundProgress = 0;
        this.overheatRounds = 0;
        this.needRewarmFee = false;
    }

    public void clearOutputsIfEmpty() {
        if (!outputReadyProduct && !outputReadyBottle && !outputReadyDregs && state == State.OUTPUT_CLOGGED) {
            state = State.IDLE;
        }
    }

    public boolean takeProduct() {
        if (!outputReadyProduct) {
            return false;
        }
        outputReadyProduct = false;
        clearOutputsIfEmpty();
        return true;
    }

    public boolean takeBottle() {
        if (!outputReadyBottle) {
            return false;
        }
        outputReadyBottle = false;
        clearOutputsIfEmpty();
        return true;
    }

    public boolean takeDregs() {
        if (!outputReadyDregs) {
            return false;
        }
        outputReadyDregs = false;
        clearOutputsIfEmpty();
        return true;
    }

    /**
     * True block break while in-progress yields 1 irreversible interrupted embryo (no qi/heat refund).
     */
    public boolean onTrueBlockRemovedHasEmbryo() {
        boolean inProgress = (state == State.BREWING || state == State.WARM_HOLD) && activeRecipe != null;
        this.activeRecipe = null;
        this.state = State.IDLE;
        this.roundProgress = 0;
        this.warmHoldUsedRounds = 0;
        this.overheatRounds = 0;
        this.needRewarmFee = false;
        return inProgress;
    }

    public int comparatorOutput(int mode) {
        return switch (Math.floorMod(mode, 4)) {
            case 0 -> { // Process progress
                if (state == State.OUTPUT_CLOGGED) yield 15;
                if (state == State.IDLE || activeRecipe == null) yield 0;
                yield Math.max(1, Math.min(14, 1 + (roundProgress * 13 / activeRecipe.totalRounds())));
            }
            case 1 -> currentTemp; // Real-time 0..15 temp
            case 2 -> { // Fault / status code (0/2/4/6/8/12/15)
                if (state == State.OUTPUT_CLOGGED || overheatRounds > 0) yield 15;
                if (state == State.WARM_HOLD) yield 6;
                if (state == State.BREWING) yield 12;
                yield 0;
            }
            default -> (outputReadyProduct || outputReadyBottle || outputReadyDregs) ? 15 : 0;
        };
    }

    public State state() { return state; }
    public AlchemyRecipeDef activeRecipe() { return activeRecipe; }
    public int furnaceTier() { return furnaceTier; }
    public int damperTargetTemp() { return damperTargetTemp; }
    public int currentTemp() { return currentTemp; }
    public int remainingHeat() { return remainingHeat; }
    public int roundProgress() { return roundProgress; }
    public int warmHoldUsedRounds() { return warmHoldUsedRounds; }
    public int overheatRounds() { return overheatRounds; }
    public boolean needRewarmFee() { return needRewarmFee; }
    public int experienceCount() { return experienceCount; }
    public boolean outputReadyProduct() { return outputReadyProduct; }
    public boolean outputReadyBottle() { return outputReadyBottle; }
    public boolean outputReadyDregs() { return outputReadyDregs; }

    public Snapshot toSnapshot() {
        return new Snapshot(
                state,
                activeRecipe == null ? "" : activeRecipe.id(),
                furnaceTier,
                damperTargetTemp,
                currentTemp,
                remainingHeat,
                roundProgress,
                warmHoldUsedRounds,
                overheatRounds,
                needRewarmFee,
                experienceCount,
                outputReadyProduct,
                outputReadyBottle,
                outputReadyDregs
        );
    }

    public static AlchemyFurnaceRule fromSnapshot(Snapshot s) {
        AlchemyFurnaceRule r = new AlchemyFurnaceRule();
        r.state = s.state();
        r.activeRecipe = s.activeRecipeId().isEmpty() ? null : AlchemyRecipeDef.fromId(s.activeRecipeId());
        r.furnaceTier = Math.max(1, Math.min(3, s.furnaceTier()));
        r.damperTargetTemp = s.damperTargetTemp();
        r.currentTemp = s.currentTemp();
        r.remainingHeat = Math.max(0, s.remainingHeat());
        r.roundProgress = Math.max(0, s.roundProgress());
        r.warmHoldUsedRounds = Math.max(0, s.warmHoldUsedRounds());
        r.overheatRounds = Math.max(0, s.overheatRounds());
        r.needRewarmFee = s.needRewarmFee();
        r.experienceCount = Math.max(0, s.experienceCount());
        r.outputReadyProduct = s.outputReadyProduct();
        r.outputReadyBottle = s.outputReadyBottle();
        r.outputReadyDregs = s.outputReadyDregs();
        return r;
    }
}
