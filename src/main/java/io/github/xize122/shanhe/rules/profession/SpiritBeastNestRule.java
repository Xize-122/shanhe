package io.github.xize122.shanhe.rules.profession;

public final class SpiritBeastNestRule {
    public static final int FEED_ROUNDS = 60;
    public static final int STAMINA_PER_FEED = 1;
    public static final int DEFAULT_MAX_STAMINA = 4;
    public static final int HARD_CAP_STAMINA = 6;

    private int stamina = 0;
    private int maxStamina = DEFAULT_MAX_STAMINA;
    private boolean feeding = false;
    private int feedProgress = 0;

    public int stamina() { return stamina; }
    public int maxStamina() { return maxStamina; }
    public boolean isFeeding() { return feeding; }
    public int feedProgress() { return feedProgress; }

    public void setMaxStamina(int max) {
        this.maxStamina = Math.max(1, Math.min(HARD_CAP_STAMINA, max));
        if (stamina > this.maxStamina) {
            stamina = this.maxStamina;
        }
    }

    public boolean feedGrainCake(boolean hasGrainCake) {
        if (!hasGrainCake || feeding || stamina >= maxStamina) {
            return false;
        }
        feeding = true;
        feedProgress = 0;
        return true;
    }

    public boolean tickRound() {
        if (!feeding) {
            return false;
        }
        feedProgress++;
        if (feedProgress >= FEED_ROUNDS) {
            feeding = false;
            feedProgress = 0;
            stamina = Math.min(maxStamina, stamina + STAMINA_PER_FEED);
            return true;
        }
        return false;
    }

    public void load(int stamina, int maxStamina, boolean feeding, int feedProgress) {
        setMaxStamina(maxStamina);
        this.stamina = Math.max(0, Math.min(this.maxStamina, stamina));
        this.feeding = feeding;
        this.feedProgress = Math.max(0, feedProgress);
    }
}
