package io.github.xize122.shanhe.rules.qi;

import io.github.xize122.shanhe.api.ShanheConstants;

/**
 * Pure rule for a Small Vein Node + Flow Valve (小脉心 + 调息阀):
 * - Storage cap 360, initial 180, normal output 6/round.
 * - Normal recovery 6/round when below cap and no net drain exceeds it; or vein natural rate 6/round.
 * - Forced overdrive (authorized): outputs 12/round, depleting reserve by 6/round.
 * - Hard reserve lock at <= 25% (90) stops forced draw; requires recovery >= 50% (180) to re-arm.
 */
public final class VeinAndValveRule {
    public record Snapshot(int storage, boolean forcedLockout) {}

    private int storage;
    private boolean forcedLockout;

    public VeinAndValveRule() {
        this(ShanheConstants.SMALL_VEIN_INITIAL_STORAGE, false);
    }

    public VeinAndValveRule(int storage, boolean forcedLockout) {
        this.storage = Math.max(0, Math.min(ShanheConstants.SMALL_VEIN_MAX_STORAGE, storage));
        this.forcedLockout = forcedLockout;
    }

    public int reserveLockFloor() {
        return (ShanheConstants.SMALL_VEIN_MAX_STORAGE * ShanheConstants.SMALL_VEIN_LOCK_FLOOR_PERCENT) / 100; // 90
    }

    public int rearmThreshold() {
        return (ShanheConstants.SMALL_VEIN_MAX_STORAGE * ShanheConstants.SMALL_VEIN_REARM_PERCENT) / 100; // 180
    }

    public int stepRound(int requested, boolean forcedAuthorized) {
        boolean canForce = forcedAuthorized && !forcedLockout && storage > reserveLockFloor();
        if (canForce) {
            int maxDraw = Math.min(ShanheConstants.SMALL_VEIN_FORCED_OUTPUT, requested);
            // Natural vein provides 6/round; remainder draws from reserve storage
            int extraNeeded = Math.max(0, maxDraw - ShanheConstants.SMALL_VEIN_NORMAL_OUTPUT);
            int actualExtra = Math.min(extraNeeded, Math.max(0, storage - reserveLockFloor()));
            storage -= actualExtra;
            if (storage <= reserveLockFloor()) {
                forcedLockout = true;
            }
            return Math.min(maxDraw, ShanheConstants.SMALL_VEIN_NORMAL_OUTPUT + actualExtra);
        }

        // Normal draw up to 6/round; unused 6/round recovers vein reserve toward 360
        int normalGranted = Math.min(Math.max(0, requested), ShanheConstants.SMALL_VEIN_NORMAL_OUTPUT);
        int recovery = ShanheConstants.SMALL_VEIN_NORMAL_OUTPUT - normalGranted;
        if (recovery > 0) {
            storage = Math.min(ShanheConstants.SMALL_VEIN_MAX_STORAGE, storage + recovery);
            if (forcedLockout && storage >= rearmThreshold()) {
                forcedLockout = false;
            }
        }
        return normalGranted;
    }

    public int storage() { return storage; }
    public boolean isForcedLockout() { return forcedLockout; }

    public Snapshot toSnapshot() {
        return new Snapshot(storage, forcedLockout);
    }

    public static VeinAndValveRule fromSnapshot(Snapshot s) {
        return new VeinAndValveRule(s.storage(), s.forcedLockout());
    }
}
