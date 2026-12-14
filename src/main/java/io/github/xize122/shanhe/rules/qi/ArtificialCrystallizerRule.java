package io.github.xize122.shanhe.rules.qi;

import io.github.xize122.shanhe.api.ShanheConstants;

/**
 * Pure rule for Artificial Crystallizer (人工结晶台):
 * - Consumes empty spirit stone shell (qi == 0), requires >= 5 qi/round for 20 rounds (100 paid).
 * - Produces 1 full Low Spirit Stone (80 storage; <= 80% strict conservation, 20 dispersed).
 * - Strictly refuses <= 4/round feed (e.g. a 4/round Single Release Pedestal cannot run it directly).
 */
public final class ArtificialCrystallizerRule {
    public record Snapshot(boolean hasShell, int progressRounds, int totalPaidQi, boolean outputFullStone) {}

    private boolean hasShell;
    private int progressRounds;
    private int totalPaidQi;
    private boolean outputFullStone;

    public boolean insertEmptyShell(int qi) {
        if (hasShell || outputFullStone || !SpiritStoneRule.isEmptyShell(qi)) {
            return false;
        }
        hasShell = true;
        progressRounds = 0;
        totalPaidQi = 0;
        return true;
    }

    public boolean stepRound(int suppliedQi) {
        if (!hasShell || outputFullStone) {
            return false;
        }
        if (suppliedQi < ShanheConstants.CRYSTALLIZER_INPUT_PER_ROUND) {
            return false; // refuses <= 4/round feed cleanly without partial consumption
        }
        totalPaidQi += ShanheConstants.CRYSTALLIZER_INPUT_PER_ROUND;
        progressRounds++;
        if (progressRounds >= ShanheConstants.CRYSTALLIZER_ROUNDS) {
            hasShell = false;
            outputFullStone = true;
            return true;
        }
        return false;
    }

    public boolean takeFullStone() {
        if (!outputFullStone) {
            return false;
        }
        outputFullStone = false;
        progressRounds = 0;
        return true;
    }

    public boolean hasShell() { return hasShell; }
    public int progressRounds() { return progressRounds; }
    public int totalPaidQi() { return totalPaidQi; }
    public boolean outputFullStone() { return outputFullStone; }

    public Snapshot toSnapshot() {
        return new Snapshot(hasShell, progressRounds, totalPaidQi, outputFullStone);
    }

    public static ArtificialCrystallizerRule fromSnapshot(Snapshot s) {
        ArtificialCrystallizerRule r = new ArtificialCrystallizerRule();
        r.hasShell = s.hasShell();
        r.progressRounds = Math.max(0, s.progressRounds());
        r.totalPaidQi = Math.max(0, s.totalPaidQi());
        r.outputFullStone = s.outputFullStone();
        return r;
    }
}
