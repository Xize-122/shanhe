package io.github.xize122.shanhe.rules.profession;

public final class LightningPillarRule {
    public static final int MAX_CHARGE = 72;
    public static final int NATURAL_LIGHTNING_CHARGE = 24;
    public static final int PAID_THUNDER_CHARGE = 16;

    public enum TriggerSource {
        NATURAL_LIGHTNING,
        PAID_THUNDER_SPELL,
        REDSTONE
    }

    private int storedCharge = 0;

    public int storedCharge() { return storedCharge; }

    public int addChargeAttempt(TriggerSource source) {
        if (source == null || source == TriggerSource.REDSTONE) {
            return 0;
        }
        int delta = source == TriggerSource.NATURAL_LIGHTNING
                ? NATURAL_LIGHTNING_CHARGE
                : PAID_THUNDER_CHARGE;
        int before = storedCharge;
        storedCharge = Math.min(MAX_CHARGE, storedCharge + delta);
        return storedCharge - before;
    }

    public int addRedstoneAttempt() {
        return addChargeAttempt(TriggerSource.REDSTONE);
    }

    public int consumeCharge(int amount) {
        if (amount <= 0) return 0;
        int used = Math.min(storedCharge, amount);
        storedCharge -= used;
        return used;
    }

    public void load(int storedCharge) {
        this.storedCharge = Math.max(0, Math.min(MAX_CHARGE, storedCharge));
    }
}
