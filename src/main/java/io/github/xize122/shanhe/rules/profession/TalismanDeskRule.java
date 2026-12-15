package io.github.xize122.shanhe.rules.profession;

public final class TalismanDeskRule {
    public static final int REQUIRED_ROUNDS = 2;
    public static final int QI_COST = 12;
    public static final int MAX_INK_RECOVERY_PERCENT = 20;

    public enum InkQuality {
        COARSE,
        BASIC
    }

    public enum ProductType {
        PRACTICE_TALISMAN,
        FORMATION_FLAG,
        SEALING_TALISMAN
    }

    public enum StartOutcome {
        STARTED,
        REJECTED_COARSE_INK,
        REJECTED_MISSING_PAPER,
        REJECTED_INSUFFICIENT_QI,
        REJECTED_BUSY
    }

    private boolean active = false;
    private int progressRounds = 0;
    private ProductType activeProduct = null;
    private boolean completedItemReady = false;

    public boolean isActive() { return active; }
    public int progressRounds() { return progressRounds; }
    public ProductType activeProduct() { return activeProduct; }
    public boolean isCompletedItemReady() { return completedItemReady; }

    public StartOutcome startCraft(boolean hasSpiritPaper, InkQuality ink, ProductType product, int personalQi) {
        if (active || completedItemReady) {
            return StartOutcome.REJECTED_BUSY;
        }
        if (!hasSpiritPaper || ink == null || product == null) {
            return StartOutcome.REJECTED_MISSING_PAPER;
        }
        if (ink == InkQuality.COARSE && product != ProductType.PRACTICE_TALISMAN) {
            return StartOutcome.REJECTED_COARSE_INK;
        }
        if (personalQi < QI_COST) {
            return StartOutcome.REJECTED_INSUFFICIENT_QI;
        }
        this.active = true;
        this.progressRounds = 0;
        this.activeProduct = product;
        return StartOutcome.STARTED;
    }

    public boolean advanceRound() {
        if (!active) {
            return false;
        }
        progressRounds++;
        if (progressRounds >= REQUIRED_ROUNDS) {
            active = false;
            completedItemReady = true;
            return true;
        }
        return false;
    }

    public ProductType collect() {
        if (!completedItemReady) {
            return null;
        }
        ProductType out = activeProduct;
        activeProduct = null;
        progressRounds = 0;
        completedItemReady = false;
        return out;
    }

    public static int burnToAshQiRefund() {
        return 0;
    }

    public void load(boolean active, int progressRounds, ProductType activeProduct, boolean completedItemReady) {
        this.active = active;
        this.progressRounds = Math.max(0, Math.min(REQUIRED_ROUNDS, progressRounds));
        this.activeProduct = activeProduct;
        this.completedItemReady = completedItemReady;
    }
}
