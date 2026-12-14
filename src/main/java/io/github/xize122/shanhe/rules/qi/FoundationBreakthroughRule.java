package io.github.xize122.shanhe.rules.qi;

import io.github.xize122.shanhe.api.ShanheConstants;

/**
 * Pure rule for Qi-Condensation -> Foundation Breakthrough (筑基·撤援):
 * - Requires QI_CONDENSATION at peak bottleneck, cooldown == 0, and >= 60 personal qi (3x20 streams).
 * - Unconditionally consumes 60 personal qi AND any consumed foundation pill mark on attempt (no refund on failure).
 * - When return flow holds after withdrawing external aid, promotes cleanly to FOUNDATION.
 * - On broken return flow (external interference / miscontrol), stays QI_CONDENSATION peak with a 30-round cooldown.
 */
public final class FoundationBreakthroughRule {
    public enum Status {
        SUCCEEDED,
        FAILED_NOT_QI_CONDENSATION,
        FAILED_NOT_AT_BOTTLENECK,
        FAILED_COOLDOWN_ACTIVE,
        FAILED_INSUFFICIENT_PERSONAL_QI,
        FAILED_BROKEN_RETURN_FLOW
    }

    public record Outcome(
            Status status,
            int qiSpent,
            boolean pillConsumed,
            Realm resultingRealm
    ) {}

    private FoundationBreakthroughRule() {}

    public static Outcome attempt(CultivationLedger ledger, boolean returnFlowIntact, boolean withdrawExternalAid) {
        if (ledger == null || ledger.realm() != Realm.QI_CONDENSATION) {
            return new Outcome(Status.FAILED_NOT_QI_CONDENSATION, 0, false,
                    ledger == null ? Realm.MORTAL : ledger.realm());
        }
        if (!ledger.isAtSegmentBottleneck()) {
            return new Outcome(Status.FAILED_NOT_AT_BOTTLENECK, 0, false, ledger.realm());
        }
        if (ledger.breakthroughCooldownRounds() > 0) {
            return new Outcome(Status.FAILED_COOLDOWN_ACTIVE, 0, false, ledger.realm());
        }
        if (ledger.personalQi() < ShanheConstants.FOUNDATION_BREAKTHROUGH_QI) {
            return new Outcome(Status.FAILED_INSUFFICIENT_PERSONAL_QI, 0, false, ledger.realm());
        }

        // Spend 60 qi and consume any active pill mark up front (never refunded on failure)
        boolean hadPill = ledger.foundationPillConsumed();
        ledger.setPersonalQi(ledger.personalQi() - ShanheConstants.FOUNDATION_BREAKTHROUGH_QI);
        ledger.clearFoundationPillConsumed();

        if (!returnFlowIntact || !withdrawExternalAid) {
            ledger.setBreakthroughCooldownRounds(ShanheConstants.FOUNDATION_BREAKTHROUGH_COOLDOWN_ROUNDS);
            return new Outcome(Status.FAILED_BROKEN_RETURN_FLOW, ShanheConstants.FOUNDATION_BREAKTHROUGH_QI, hadPill, Realm.QI_CONDENSATION);
        }

        ledger.promoteToFoundation();
        return new Outcome(Status.SUCCEEDED, ShanheConstants.FOUNDATION_BREAKTHROUGH_QI, hadPill, Realm.FOUNDATION);
    }
}
