package io.github.xize122.shanhe.rules.formation;

/**
 * Pure rule for Guardian Eye Barrier (护山阵眼):
 * - Emergency pool capacity: 0..48 qi.
 * - Maintenance cost formula: 1 + ceil(area / 16.0) + ceil(surface / 48.0).
 *   For example, a 4x4 courtyard with height 5 (open top, 4 walls = 80 surface): 1 + ceil(16/16) + ceil(80/48) = 4/round.
 * - Draws maintenance from incoming supply first, then emergency pool; collapses cleanly when insufficient.
 */
public final class GuardianBarrierRule {
    public static final int EMERGENCY_POOL_CAP = 48;

    public record Snapshot(int emergencyPool, boolean active, int area, int surface) {}

    private int emergencyPool;
    private boolean active;
    private int area;
    private int surface;

    public GuardianBarrierRule() {
        this(0, false, 16, 80);
    }

    public GuardianBarrierRule(int emergencyPool, boolean active, int area, int surface) {
        this.emergencyPool = Math.max(0, Math.min(EMERGENCY_POOL_CAP, emergencyPool));
        this.active = active;
        this.area = Math.max(1, area);
        this.surface = Math.max(1, surface);
    }

    public static int maintenanceCost(int area, int surface) {
        int a = Math.max(0, area);
        int s = Math.max(0, surface);
        return 1 + (int) Math.ceil(a / 16.0) + (int) Math.ceil(s / 48.0);
    }

    public int maintenanceCost() {
        return maintenanceCost(area, surface);
    }

    public void configureGeometry(int area, int surface) {
        this.area = Math.max(1, area);
        this.surface = Math.max(1, surface);
    }

    public int chargeEmergencyPool(int qi) {
        if (qi <= 0) return 0;
        int added = Math.min(qi, EMERGENCY_POOL_CAP - emergencyPool);
        emergencyPool += added;
        return added;
    }

    public boolean activate(int incomingQi) {
        int need = maintenanceCost();
        if (incomingQi + emergencyPool < need) {
            this.active = false;
            return false;
        }
        this.active = true;
        return true;
    }

    /**
     * Steps 1 round of barrier maintenance. Overflow beyond maintenance tops up the 48-qi emergency pool.
     * Returns true if barrier stays active.
     */
    public boolean stepRound(int incomingQi) {
        if (!active) {
            chargeEmergencyPool(incomingQi);
            return false;
        }
        int need = maintenanceCost();
        int in = Math.max(0, incomingQi);
        if (in >= need) {
            chargeEmergencyPool(in - need);
            return true;
        }
        int deficit = need - in;
        if (emergencyPool >= deficit) {
            emergencyPool -= deficit;
            return true;
        }
        active = false;
        return false;
    }

    public int emergencyPool() { return emergencyPool; }
    public boolean active() { return active; }
    public int area() { return area; }
    public int surface() { return surface; }

    public Snapshot toSnapshot() {
        return new Snapshot(emergencyPool, active, area, surface);
    }

    public static GuardianBarrierRule fromSnapshot(Snapshot s) {
        return new GuardianBarrierRule(s.emergencyPool(), s.active(), s.area(), s.surface());
    }
}
