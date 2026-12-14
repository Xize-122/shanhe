package io.github.xize122.shanhe.rules.qi;

import io.github.xize122.shanhe.api.ShanheConstants;

/**
 * Pure rule for the Qi Storage Pillar (储灵晶柱):
 * - Capacity 320, max single-direction rate 8 qi/round (charge OR discharge, never both in 1 round).
 * - Comparator output: 0 if empty, else 1 + floor(14 * storage / 320).
 */
public final class QiPillarRule {
    public record Snapshot(int storage) {}

    private int storage;
    private long lastActivityRound = -1L;
    private boolean lastWasCharge = false;

    public QiPillarRule() {
        this(0);
    }

    public QiPillarRule(int initialStorage) {
        this.storage = Math.max(0, Math.min(ShanheConstants.QI_PILLAR_CAPACITY, initialStorage));
    }

    public int charge(int available, long roundIndex) {
        if (available <= 0 || storage >= ShanheConstants.QI_PILLAR_CAPACITY) {
            return 0;
        }
        if (roundIndex >= 0 && lastActivityRound == roundIndex && !lastWasCharge) {
            return 0; // single direction per round
        }
        int room = ShanheConstants.QI_PILLAR_CAPACITY - storage;
        int added = Math.min(available, Math.min(ShanheConstants.QI_PILLAR_MAX_RATE_PER_ROUND, room));
        storage += added;
        if (roundIndex >= 0 && added > 0) {
            lastActivityRound = roundIndex;
            lastWasCharge = true;
        }
        return added;
    }

    public int discharge(int requested, long roundIndex) {
        if (requested <= 0 || storage <= 0) {
            return 0;
        }
        if (roundIndex >= 0 && lastActivityRound == roundIndex && lastWasCharge) {
            return 0; // single direction per round
        }
        int taken = Math.min(requested, Math.min(ShanheConstants.QI_PILLAR_MAX_RATE_PER_ROUND, storage));
        storage -= taken;
        if (roundIndex >= 0 && taken > 0) {
            lastActivityRound = roundIndex;
            lastWasCharge = false;
        }
        return taken;
    }

    public int storage() {
        return storage;
    }

    public int comparatorOutput() {
        if (storage <= 0) {
            return 0;
        }
        return 1 + Math.floorDiv(14 * storage, ShanheConstants.QI_PILLAR_CAPACITY);
    }

    public Snapshot toSnapshot() {
        return new Snapshot(storage);
    }

    public static QiPillarRule fromSnapshot(Snapshot s) {
        return new QiPillarRule(s.storage());
    }
}
