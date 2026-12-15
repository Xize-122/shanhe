package io.github.xize122.shanhe.content.capability;

import io.github.xize122.shanhe.rules.qi.CultivationLedger;
import io.github.xize122.shanhe.rules.qi.GoldenCoreBreakthroughRule;
import io.github.xize122.shanhe.rules.qi.Realm;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;

import javax.annotation.Nullable;

public final class CultivationData implements ICultivationData {
    private CultivationLedger ledger = new CultivationLedger();
    private GoldenCoreBreakthroughRule goldenCoreChallenge = new GoldenCoreBreakthroughRule();
    @Nullable
    private BlockPos meditationAnchor;

    @Override
    public CultivationLedger ledger() {
        return ledger;
    }

    @Override
    public GoldenCoreBreakthroughRule goldenCoreChallenge() {
        return goldenCoreChallenge;
    }

    @Override
    public void resetGoldenCoreChallenge() {
        this.goldenCoreChallenge = new GoldenCoreBreakthroughRule();
    }

    @Override
    @Nullable
    public BlockPos meditationAnchor() {
        return meditationAnchor;
    }

    @Override
    public void setMeditationAnchor(@Nullable BlockPos anchor) {
        this.meditationAnchor = anchor == null ? null : anchor.immutable();
    }

    @Override
    public CompoundTag serializeNBT() {
        CompoundTag tag = new CompoundTag();
        tag.putInt("realm", ledger.realm().index());
        tag.putInt("true_yuan", ledger.trueYuan());
        tag.putInt("progress_remainder", ledger.progressRemainder());
        tag.putInt("personal_qi", ledger.personalQi());
        tag.putInt("induction_residual_qi", ledger.inductionResidualQi());
        tag.putBoolean("has_completed_induction", ledger.hasCompletedInduction());
        tag.putBoolean("meditating", ledger.meditating());
        tag.putInt("settle_ticks", ledger.settleTickAccumulator());
        tag.putInt("cycle_earned_yuan", ledger.cycleEarnedYuan());
        tag.putInt("cycle_refined_qi", ledger.cycleExternalRefinedQi());
        tag.putInt("segment_cap", ledger.currentSegmentCap());
        tag.putBoolean("foundation_pill_consumed", ledger.foundationPillConsumed());
        tag.putInt("breakthrough_cooldown", ledger.breakthroughCooldownRounds());
        tag.putInt("spirit_root_count", ledger.spiritRootCount());
        tag.putBoolean("spirit_root_initialized", ledger.spiritRootInitialized());
        tag.putInt("demonic_debt", ledger.demonicDebt());
        tag.putInt("recovery_quiet_wait", ledger.recoveryQuietWaitRounds());
        tag.putString("focus_mode", ledger.focusMode().name());
        if (meditationAnchor != null) {
            tag.putLong("meditation_anchor", meditationAnchor.asLong());
        }
        return tag;
    }

    @Override
    public void deserializeNBT(CompoundTag tag) {
        Realm realm = Realm.fromIndex(tag.getInt("realm"));
        int rootCount = tag.contains("spirit_root_count") ? tag.getInt("spirit_root_count") : 3;
        ledger.restore(
                realm,
                tag.getInt("true_yuan"),
                tag.getInt("progress_remainder"),
                tag.getInt("personal_qi"),
                tag.getInt("induction_residual_qi"),
                tag.getBoolean("has_completed_induction"),
                tag.getBoolean("meditating"),
                tag.getInt("settle_ticks"),
                tag.getInt("cycle_earned_yuan"),
                tag.getInt("cycle_refined_qi"),
                tag.getInt("segment_cap"),
                tag.getBoolean("foundation_pill_consumed"),
                tag.getInt("breakthrough_cooldown"),
                rootCount,
                tag.getBoolean("spirit_root_initialized"),
                tag.getInt("demonic_debt")
        );
        if (tag.contains("recovery_quiet_wait")) {
            ledger.setRecoveryQuietWaitRounds(tag.getInt("recovery_quiet_wait"));
        }
        if (tag.contains("focus_mode")) {
            try {
                ledger.setFocusMode(CultivationLedger.FocusMode.valueOf(tag.getString("focus_mode")));
            } catch (IllegalArgumentException ignored) {}
        }
        this.meditationAnchor = tag.contains("meditation_anchor") ? BlockPos.of(tag.getLong("meditation_anchor")) : null;
    }

    @Override
    public void copyFrom(ICultivationData other, boolean isWasDeath) {
        this.ledger = other.ledger().copyForClone(isWasDeath);
        this.goldenCoreChallenge = new GoldenCoreBreakthroughRule();
        this.meditationAnchor = null;
    }
}
