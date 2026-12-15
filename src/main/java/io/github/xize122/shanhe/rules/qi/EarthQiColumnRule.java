package io.github.xize122.shanhe.rules.qi;

import io.github.xize122.shanhe.api.ShanheConstants;

/**
 * Pure rule state for a single 16x16 horizontal chunk column's ordinary earth qi.
 * Storage cap = 120, natural recovery = 2/round, normal output cap = 2/round.
 */
public final class EarthQiColumnRule {
    public record Snapshot(int storage, int issuedThisRound, long lastProcessedRound) {}

    private int storage;
    private int issuedThisRound;
    private long lastProcessedRound;

    public EarthQiColumnRule() {
        this(ShanheConstants.EARTH_QI_MAX_STORAGE, 0, -1L);
    }

    public EarthQiColumnRule(int storage, int issuedThisRound, long lastProcessedRound) {
        this.storage = Math.max(0, Math.min(ShanheConstants.EARTH_QI_MAX_STORAGE, storage));
        this.issuedThisRound = Math.max(0, Math.min(ShanheConstants.EARTH_QI_NORMAL_OUTPUT_PER_ROUND, issuedThisRound));
        this.lastProcessedRound = lastProcessedRound;
    }

    /**
     * Advances to the given global round. Recovery is applied BEFORE distribution,
     * and excess natural potential above max storage disperses (never banked).
     */
    public void beginRound(long roundIndex) {
        if (roundIndex <= lastProcessedRound) {
            return;
        }
        int room = ShanheConstants.EARTH_QI_MAX_STORAGE - storage;
        if (room > 0) {
            storage += Math.min(ShanheConstants.EARTH_QI_RECOVERY_PER_ROUND, room);
        }
        issuedThisRound = 0;
        lastProcessedRound = roundIndex;
    }

    /**
     * Draws up to requested points under normal mode (respecting storage and per-round cap).
     */
    public int drawNormal(int requested) {
        if (requested <= 0) {
            return 0;
        }
        int allowance = remainingNormalAllowance();
        int granted = Math.min(requested, allowance);
        storage -= granted;
        issuedThisRound += granted;
        return granted;
    }

    /**
     * Direct storage draw for discrete rituals (e.g. drawing 4 qi into a spirit spring water bottle).
     * Draws only when sufficient storage exists; does not inflate normal output allowance.
     */
    public int drawExactFromStorage(int amount) {
        if (amount <= 0 || storage < amount) {
            return 0;
        }
        storage -= amount;
        return amount;
    }

    /**
     * Returns dispersed/residual qi back to world storage (clamped to EARTH_QI_MAX_STORAGE).
     */
    public int returnQiToWorld(int amount) {
        if (amount <= 0) {
            return 0;
        }
        int room = ShanheConstants.EARTH_QI_MAX_STORAGE - storage;
        int added = Math.min(amount, Math.max(0, room));
        storage += added;
        return added;
    }

    public int remainingNormalAllowance() {
        int capRemaining = Math.max(0, ShanheConstants.EARTH_QI_NORMAL_OUTPUT_PER_ROUND - issuedThisRound);
        return Math.min(storage, capRemaining);
    }

    public int storage() {
        return storage;
    }

    public int issuedThisRound() {
        return issuedThisRound;
    }

    public long lastProcessedRound() {
        return lastProcessedRound;
    }

    public QiDensityTier densityTier() {
        return QiDensityTier.fromStorage(storage);
    }

    public Snapshot toSnapshot() {
        return new Snapshot(storage, issuedThisRound, lastProcessedRound);
    }

    public static EarthQiColumnRule fromSnapshot(Snapshot snapshot) {
        return new EarthQiColumnRule(snapshot.storage(), snapshot.issuedThisRound(), snapshot.lastProcessedRound());
    }
}
