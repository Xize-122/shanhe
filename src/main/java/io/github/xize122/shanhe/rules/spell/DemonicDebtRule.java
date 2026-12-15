package io.github.xize122.shanhe.rules.spell;

public final class DemonicDebtRule {
    private DemonicDebtRule() {}

    public static int computeDebt(int drawnQi) {
        if (drawnQi <= 0) {
            return 0;
        }
        return (int) Math.ceil(drawnQi * 1.5);
    }

    public static boolean tryClearWithMilk() {
        return false;
    }

    public static int repayDebt(int currentDebt, int payment) {
        int clampedDebt = Math.max(0, currentDebt);
        int clampedPayment = Math.max(0, payment);
        return Math.max(0, clampedDebt - clampedPayment);
    }
}
