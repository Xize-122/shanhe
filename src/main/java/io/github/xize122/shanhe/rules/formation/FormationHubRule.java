package io.github.xize122.shanhe.rules.formation;

/**
 * Pure rule for Formation Hub (阵枢):
 * - Coordinates multi-courtyard dispatch strategy (NORMAL, ECONOMY, WARTIME).
 * - Strictly stores ZERO qi (storedQi() == 0); never acts as an unphysical qi bank.
 * - When the hub's chunk sleeps/unloads, local courtyards immediately fall back to local strategy (pillar/warm-hold).
 */
public final class FormationHubRule {
    public enum Mode {
        NORMAL,
        ECONOMY,
        WARTIME
    }

    public record Snapshot(Mode mode) {}

    private Mode mode = Mode.NORMAL;

    public void setMode(Mode mode) {
        if (mode != null) {
            this.mode = mode;
        }
    }

    public Mode mode() {
        return mode;
    }

    public int storedQi() {
        return 0; // Hubs coordinate policy ONLY; zero internal qi storage
    }

    public Mode effectiveLocalStrategy(boolean hubChunkTicking) {
        if (!hubChunkTicking) {
            return Mode.ECONOMY; // local fallback preserves energy via local pillar / warm-hold
        }
        return mode;
    }

    public Snapshot toSnapshot() {
        return new Snapshot(mode);
    }

    public static FormationHubRule fromSnapshot(Snapshot s) {
        FormationHubRule r = new FormationHubRule();
        r.setMode(s.mode());
        return r;
    }
}
