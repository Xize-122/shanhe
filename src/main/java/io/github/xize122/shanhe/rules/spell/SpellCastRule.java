package io.github.xize122.shanhe.rules.spell;

import io.github.xize122.shanhe.rules.qi.CultivationLedger;
import io.github.xize122.shanhe.rules.qi.Realm;

/**
 * Pure spell casting cost, robe upkeep discount, anti-double-charge guard,
 * active breakthrough recovery lock, and demonic overdraft gate.
 */
public final class SpellCastRule {
    public enum CastFailure {
        NONE,
        MORTAL_OR_REALM_TOO_LOW,
        ACTIVE_BREAKTHROUGH_LOCKED,
        ALREADY_CHARGED,
        INSUFFICIENT_QI
    }

    public record CastOutcome(
            boolean succeeded,
            CastFailure failure,
            int totalCost,
            int qiPaidFromPool,
            int overdraftDrawn,
            int debtIncurred
    ) {}

    private SpellCastRule() {}

    public static Realm requiredRealm(SpellCostRule.CoreSpell spell) {
        if (spell == SpellCostRule.CoreSpell.THUNDER_STRIKE) {
            return Realm.FOUNDATION;
        }
        return Realm.QI_CONDENSATION;
    }

    public static CastOutcome attemptCast(
            CultivationLedger ledger,
            SpellCostRule.CoreSpell spell,
            RobeUpkeepRule.RobeTier robeTier,
            boolean inActiveBreakthrough,
            boolean allowDemonicOverdraft,
            SpellCostRule.ChargeContext chargeContext
    ) {
        if (ledger == null || spell == null || chargeContext == null) {
            return new CastOutcome(false, CastFailure.MORTAL_OR_REALM_TOO_LOW, 0, 0, 0, 0);
        }
        Realm minRealm = requiredRealm(spell);
        if (ledger.realm().index() < minRealm.index()) {
            return new CastOutcome(false, CastFailure.MORTAL_OR_REALM_TOO_LOW, 0, 0, 0, 0);
        }
        if (inActiveBreakthrough) {
            return new CastOutcome(false, CastFailure.ACTIVE_BREAKTHROUGH_LOCKED, 0, 0, 0, 0);
        }
        if (chargeContext.transferredOnce()) {
            return new CastOutcome(false, CastFailure.ALREADY_CHARGED, 0, 0, 0, 0);
        }

        int cost = spell.totalCost(robeTier);
        int currentQi = ledger.personalQi();
        if (currentQi >= cost) {
            int paid = chargeContext.chargeOnce(currentQi, cost);
            if (paid <= 0 && cost > 0) {
                return new CastOutcome(false, CastFailure.ALREADY_CHARGED, cost, 0, 0, 0);
            }
            ledger.setPersonalQi(currentQi - paid);
            ledger.interruptQiRecovery();
            return new CastOutcome(true, CastFailure.NONE, cost, paid, 0, 0);
        }

        if (allowDemonicOverdraft) {
            int paid = chargeContext.chargeOnce(cost, cost);
            if (paid <= 0 && cost > 0) {
                return new CastOutcome(false, CastFailure.ALREADY_CHARGED, cost, 0, 0, 0);
            }
            int fromPool = Math.max(0, currentQi);
            int shortfall = Math.max(0, cost - fromPool);
            ledger.setPersonalQi(0);
            int debt = ledger.incurDemonicDebt(shortfall);
            ledger.interruptQiRecovery();
            return new CastOutcome(true, CastFailure.NONE, cost, fromPool, shortfall, debt);
        }

        return new CastOutcome(false, CastFailure.INSUFFICIENT_QI, cost, 0, 0, 0);
    }
}
