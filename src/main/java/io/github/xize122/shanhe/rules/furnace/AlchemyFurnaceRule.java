package io.github.xize122.shanhe.rules.furnace;

import io.github.xize122.shanhe.api.ShanheConstants;

/**
 * Pure rule state machine for the Alchemy Furnace (炼丹炉芯).
 * Supports single-block Tier 1 (maxTemp=7), Sancai Tier 2 (maxTemp=11), Bagua Tier 3 (maxTemp=15).
 * Enforces closed in-progress slot, warm hold (30 cumulative rounds, +2 rewarm heat),
 * 3-round overheat ruin, container returns (empty bottles + empty spirit stone shells),
 * and immediate refusal if recipe requiredTemp > maxSupportedTemp.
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

    public enum EarlyOpenResult {
        NOT_RUNNING,
        DEGRADED_PRODUCT,
        WASTE_DREGS
    }

    public enum BottomHeatSource {
        NONE(0),
        CAMPFIRE(3),
        SOUL_CAMPFIRE(4),
        LAVA(9);

        private final int baseTemp;

        BottomHeatSource(int baseTemp) {
            this.baseTemp = baseTemp;
        }

        public int baseTemp() {
            return baseTemp;
        }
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
            boolean outputReadyDregs,
            int outputProductCount,
            int outputBottleCount,
            int outputEmptyShellCount,
            boolean activeUsedHoneyBottle
    ) {
        public Snapshot(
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
        ) {
            this(
                    state,
                    activeRecipeId,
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
                    outputReadyDregs,
                    outputReadyProduct ? 1 : 0,
                    outputReadyBottle ? 1 : 0,
                    0,
                    false
            );
        }
    }

    private State state = State.IDLE;
    private AlchemyRecipeDef activeRecipe;
    private int furnaceTier = 1;
    private int damperTargetTemp = 6;
    private int currentTemp = 0;
    private int remainingHeat = 0;
    private int roundProgress = 0;
    private int warmHoldUsedRounds = 0;
    private int overheatRounds = 0;
    private int extraOverheatGrace = 0;
    private boolean needRewarmFee = false;
    private int experienceCount = 0;
    private int outputProductCount = 0;
    private int outputBottleCount = 0;
    private int outputEmptyShellCount = 0;
    private boolean outputReadyDregs = false;
    private boolean outputDegraded = false;
    private boolean activeUsedHoneyBottle = false;
    private int coldLossRounds = 0;
    private int idleCoolCounter = 0;
    private int lavaParity = 0;

    public int maxSupportedTemp() {
        return switch (furnaceTier) {
            case 1 -> ShanheConstants.ALCHEMY_TIER1_MAX_TEMP;
            case 2 -> ShanheConstants.ALCHEMY_TIER2_MAX_TEMP;
            default -> ShanheConstants.ALCHEMY_TIER3_MAX_TEMP;
        };
    }

    public void setFurnaceTier(int tier) {
        this.furnaceTier = Math.max(1, Math.min(3, tier));
        if (this.furnaceTier < 3) {
            this.extraOverheatGrace = 0;
        }
        if (this.damperTargetTemp > maxSupportedTemp()) {
            this.damperTargetTemp = maxSupportedTemp();
        }
        if (state == State.BREWING && activeRecipe != null && activeRecipe.requiredTemp() > maxSupportedTemp()) {
            state = State.WARM_HOLD;
            needRewarmFee = true;
        }
    }

    public void setExtraOverheatGrace(int grace) {
        this.extraOverheatGrace = (this.furnaceTier >= 3 && grace > 0) ? 1 : 0;
    }

    public int extraOverheatGrace() {
        return extraOverheatGrace;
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
        if (hasAnyOutputs() || state == State.OUTPUT_CLOGGED) {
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
        return startBatch(recipe, backRedstoneLocked, hasAllMaterials, recipe.requiresTwoFullStones());
    }

    public StartResult startBatch(
            AlchemyRecipeDef recipe,
            boolean backRedstoneLocked,
            boolean hasAllMaterials,
            boolean usedHoneyBottle
    ) {
        StartResult check = canStart(recipe, backRedstoneLocked, hasAllMaterials);
        if (check != StartResult.STARTED) {
            return check;
        }
        this.activeRecipe = recipe;
        this.activeUsedHoneyBottle = recipe.requiresTwoFullStones() && usedHoneyBottle;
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
        if ((state == State.BREWING || state == State.WARM_HOLD) && activeRecipe != null && !sideWarmHoldSignal) {
            if (activeRecipe.requiredTemp() > maxSupportedTemp()) {
                return 0;
            }
            return activeRecipe.qiPerRound();
        }
        return 0;
    }

    public void stepRound(int qiGranted, boolean hasCampfireBottomHeat, boolean sideWarmHoldSignal) {
        stepRound(qiGranted, hasCampfireBottomHeat ? BottomHeatSource.CAMPFIRE : BottomHeatSource.NONE, sideWarmHoldSignal);
    }

    public void stepRound(int qiGranted, BottomHeatSource bottomHeat, boolean sideWarmHoldSignal) {
        BottomHeatSource heatSrc = bottomHeat == null ? BottomHeatSource.NONE : bottomHeat;
        if (state == State.IDLE || state == State.OUTPUT_CLOGGED || activeRecipe == null) {
            coldLossRounds = 0;
            switch (heatSrc) {
                case CAMPFIRE -> {
                    idleCoolCounter = 0;
                    currentTemp = Math.min(3, damperTargetTemp);
                }
                case SOUL_CAMPFIRE -> {
                    idleCoolCounter = 0;
                    currentTemp = Math.min(4, damperTargetTemp);
                }
                case LAVA -> {
                    idleCoolCounter = 0;
                    currentTemp = Math.min(ShanheConstants.FURNACE_TEMP_MAX, 8 + (lavaParity++ % 3));
                }
                case NONE -> {
                    if (currentTemp > 0) {
                        idleCoolCounter++;
                        if (idleCoolCounter >= 2) {
                            idleCoolCounter = 0;
                            currentTemp = Math.max(0, currentTemp - 1);
                        }
                    } else {
                        idleCoolCounter = 0;
                    }
                }
            }
            return;
        }

        if (activeRecipe.requiredTemp() > maxSupportedTemp()) {
            enterOrStepWarmHold(heatSrc);
            return;
        }

        int extraRewarm = needRewarmFee ? ShanheConstants.REWARM_HEAT_COST : 0;
        int totalHeatNeeded = activeRecipe.heatPerRound() + extraRewarm;
        boolean enoughQi = qiGranted >= activeRecipe.qiPerRound();
        boolean enoughHeat = remainingHeat >= totalHeatNeeded;

        if (sideWarmHoldSignal || !enoughQi || !enoughHeat) {
            enterOrStepWarmHold(heatSrc);
            return;
        }

        remainingHeat -= totalHeatNeeded;
        needRewarmFee = false;
        coldLossRounds = 0;
        idleCoolCounter = 0;
        state = State.BREWING;
        if (damperTargetTemp < activeRecipe.requiredTemp()) {
            damperTargetTemp = Math.min(maxSupportedTemp(), activeRecipe.requiredTemp());
        }
        int stageTarget = activeRecipe.stageTargetTemp(roundProgress);
        if (damperTargetTemp > activeRecipe.requiredTemp()) {
            currentTemp = Math.min(maxSupportedTemp(), damperTargetTemp);
        } else {
            currentTemp = Math.min(maxSupportedTemp(), stageTarget);
        }
        if (heatSrc == BottomHeatSource.LAVA) {
            int lavaTemp = 8 + (lavaParity++ % 3);
            currentTemp = Math.min(ShanheConstants.FURNACE_TEMP_MAX, Math.max(currentTemp, lavaTemp));
        }

        boolean overheated = currentTemp >= ShanheConstants.FURNACE_TEMP_MAX
                || currentTemp > activeRecipe.requiredTemp() + 2;
        if (overheated) {
            overheatRounds++;
            if (overheatRounds >= ShanheConstants.OVERHEAT_RUIN_ROUNDS + extraOverheatGrace) {
                ruinToDregs();
            }
            return;
        }
        overheatRounds = 0;

        if (currentTemp >= stageTarget) {
            roundProgress++;
            if (roundProgress >= activeRecipe.totalRounds()) {
                completeBatch();
            }
        }
    }

    private void enterOrStepWarmHold(BottomHeatSource bottomHeat) {
        if (bottomHeat == BottomHeatSource.NONE) {
            coldLossRounds++;
            currentTemp = Math.max(0, currentTemp - 1);
            if (coldLossRounds >= ShanheConstants.OVERHEAT_RUIN_ROUNDS) {
                forceFinishEarly();
                return;
            }
            state = State.WARM_HOLD;
            needRewarmFee = true;
            return;
        }
        coldLossRounds = 0;
        state = State.WARM_HOLD;
        needRewarmFee = true;
        currentTemp = (bottomHeat == BottomHeatSource.LAVA)
                ? Math.min(ShanheConstants.FURNACE_TEMP_MAX, 8 + (lavaParity++ % 3))
                : 3;
        warmHoldUsedRounds++;
        if (warmHoldUsedRounds > ShanheConstants.WARM_HOLD_MAX_ROUNDS) {
            ruinToDregs();
        }
    }

    private int expectedEmptyBottles(AlchemyRecipeDef recipe) {
        if (recipe == null) {
            return 0;
        }
        int bottles = recipe.requiresLiquid() ? 1 : 0;
        if (recipe.spiritGrainCost() > 0 && activeUsedHoneyBottle) {
            bottles += 1;
        }
        return bottles;
    }

    private void completeBatch() {
        this.outputProductCount = activeRecipe.outputCount();
        this.outputBottleCount = expectedEmptyBottles(activeRecipe);
        this.outputEmptyShellCount = activeRecipe.requiresTwoFullStones() ? 2 : 0;
        this.outputReadyDregs = false;
        this.outputDegraded = false;
        this.activeRecipe = null;
        this.activeUsedHoneyBottle = false;
        this.state = State.OUTPUT_CLOGGED;
        this.roundProgress = 0;
        this.overheatRounds = 0;
        this.coldLossRounds = 0;
        this.needRewarmFee = false;
        this.experienceCount++;
    }

    private void ruinToDregs() {
        this.outputProductCount = 0;
        this.outputBottleCount = expectedEmptyBottles(activeRecipe);
        this.outputEmptyShellCount = (activeRecipe != null && activeRecipe.requiresTwoFullStones()) ? 2 : 0;
        this.outputReadyDregs = true;
        this.outputDegraded = false;
        this.activeRecipe = null;
        this.activeUsedHoneyBottle = false;
        this.state = State.OUTPUT_CLOGGED;
        this.roundProgress = 0;
        this.overheatRounds = 0;
        this.coldLossRounds = 0;
        this.needRewarmFee = false;
    }

    /**
     * Forced early-open: only >= 70% progress (e.g. >= 38/54 on Huiling Powder) yields 1 degraded pack;
     * breakthrough pills (Foundation Aux Pill) refuse degraded output and become waste dregs.
     */
    public EarlyOpenResult forceFinishEarly() {
        if ((state != State.BREWING && state != State.WARM_HOLD) || activeRecipe == null) {
            return EarlyOpenResult.NOT_RUNNING;
        }
        int requiredMinRounds = (int) Math.ceil(activeRecipe.totalRounds() * 0.70);
        boolean allowsDegraded = activeRecipe == AlchemyRecipeDef.HUILING_POWDER;
        if (allowsDegraded && roundProgress >= requiredMinRounds) {
            this.outputProductCount = 1;
            this.outputBottleCount = expectedEmptyBottles(activeRecipe);
            this.outputEmptyShellCount = 0;
            this.outputReadyDregs = false;
            this.outputDegraded = true;
            this.activeRecipe = null;
            this.activeUsedHoneyBottle = false;
            this.state = State.OUTPUT_CLOGGED;
            this.roundProgress = 0;
            this.overheatRounds = 0;
            this.needRewarmFee = false;
            return EarlyOpenResult.DEGRADED_PRODUCT;
        }
        ruinToDregs();
        return EarlyOpenResult.WASTE_DREGS;
    }

    public boolean outputDegraded() {
        return outputDegraded;
    }

    public void restoreDegradedFlag(boolean degraded) {
        this.outputDegraded = degraded && this.outputProductCount > 0;
    }

    public boolean hasAnyOutputs() {
        return outputProductCount > 0 || outputBottleCount > 0 || outputEmptyShellCount > 0 || outputReadyDregs;
    }

    public void clearOutputsIfEmpty() {
        if (outputProductCount <= 0) {
            outputDegraded = false;
        }
        if (!hasAnyOutputs() && state == State.OUTPUT_CLOGGED) {
            state = State.IDLE;
        }
    }

    public int takeAllProducts() {
        int taken = outputProductCount;
        if (taken <= 0) {
            return 0;
        }
        outputProductCount = 0;
        clearOutputsIfEmpty();
        return taken;
    }

    public boolean takeProduct() {
        if (outputProductCount <= 0) {
            return false;
        }
        outputProductCount--;
        clearOutputsIfEmpty();
        return true;
    }

    public boolean takeBottle() {
        if (outputBottleCount <= 0) {
            return false;
        }
        outputBottleCount--;
        clearOutputsIfEmpty();
        return true;
    }

    public int takeAllBottles() {
        int taken = outputBottleCount;
        if (taken <= 0) {
            return 0;
        }
        outputBottleCount = 0;
        clearOutputsIfEmpty();
        return taken;
    }

    public boolean takeEmptyShell() {
        if (outputEmptyShellCount <= 0) {
            return false;
        }
        outputEmptyShellCount--;
        clearOutputsIfEmpty();
        return true;
    }

    public int takeAllEmptyShells() {
        int taken = outputEmptyShellCount;
        if (taken <= 0) {
            return 0;
        }
        outputEmptyShellCount = 0;
        clearOutputsIfEmpty();
        return taken;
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
        this.activeUsedHoneyBottle = false;
        this.state = State.IDLE;
        this.roundProgress = 0;
        this.warmHoldUsedRounds = 0;
        this.overheatRounds = 0;
        this.coldLossRounds = 0;
        this.needRewarmFee = false;
        return inProgress;
    }

    public int comparatorOutput(int mode) {
        return switch (Math.floorMod(mode, 4)) {
            case 0 -> {
                if (state == State.OUTPUT_CLOGGED) yield 15;
                if (state == State.IDLE || activeRecipe == null) yield 0;
                yield Math.max(1, Math.min(14, 1 + (roundProgress * 13 / activeRecipe.totalRounds())));
            }
            case 1 -> currentTemp;
            case 2 -> {
                if (state == State.OUTPUT_CLOGGED || overheatRounds > 0 || coldLossRounds > 0) yield 15;
                if (state == State.WARM_HOLD) yield 6;
                if (state == State.BREWING) yield 12;
                yield 0;
            }
            default -> hasAnyOutputs() ? 15 : 0;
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
    public boolean outputReadyProduct() { return outputProductCount > 0; }
    public boolean outputReadyBottle() { return outputBottleCount > 0; }
    public int outputProductCount() { return outputProductCount; }
    public int outputBottleCount() { return outputBottleCount; }
    public int outputEmptyShellCount() { return outputEmptyShellCount; }
    public boolean outputReadyDregs() { return outputReadyDregs; }
    public int coldLossRounds() { return coldLossRounds; }
    public int idleCoolCounter() { return idleCoolCounter; }

    public void restoreThermalCounters(int coldLossRounds, int idleCoolCounter) {
        this.coldLossRounds = Math.max(0, coldLossRounds);
        this.idleCoolCounter = Math.max(0, idleCoolCounter);
    }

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
                outputProductCount > 0,
                outputBottleCount > 0,
                outputReadyDregs,
                outputProductCount,
                outputBottleCount,
                outputEmptyShellCount,
                activeUsedHoneyBottle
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
        r.outputProductCount = Math.max(0, s.outputProductCount());
        r.outputBottleCount = Math.max(0, s.outputBottleCount());
        r.outputEmptyShellCount = Math.max(0, s.outputEmptyShellCount());
        r.outputReadyDregs = s.outputReadyDregs();
        r.activeUsedHoneyBottle = s.activeUsedHoneyBottle();
        return r;
    }
}
