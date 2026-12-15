package io.github.xize122.shanhe.rules.tribulation;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

/**
 * Pure zero-MC-dependency authoritative rule for the Nine-Heaven Thunder Tribulation (九霄雷劫 1–9 重),
 * governing server warning window progress (no real strike before T=100%), Tier 8 supply cut & recovery,
 * and disconnect-freeze / rejoin snapshot validation without replaying passed tiers or re-granting rewards.
 */
public final class HeavenlyTribulationRule {
    public enum Tier {
        TIER_1_SINGLE_BOLT(1, false),
        TIER_2_CHAIN_BOLTS(2, false),
        TIER_3_SHOCKWAVE(3, false),
        TIER_4_SUSTAINED_ARC(4, false),
        TIER_5_MULTI_DIRECTION(5, false),
        TIER_6_THUNDER_POOL(6, false),
        TIER_7_ARTIFACT_RESONANCE(7, false),
        TIER_8_SUPPLY_CUT(8, true),
        TIER_9_CLOUD_DRAGON(9, false);

        private final int level;
        private final boolean startsSupplyCut;

        Tier(int level, boolean startsSupplyCut) {
            this.level = level;
            this.startsSupplyCut = startsSupplyCut;
        }

        public int level() { return level; }
        public boolean startsSupplyCut() { return startsSupplyCut; }

        public static Tier byLevel(int level) {
            for (Tier t : values()) {
                if (t.level == level) return t;
            }
            throw new IllegalArgumentException("Invalid tribulation tier level: " + level);
        }
    }

    public enum ResumeOutcome {
        NOT_FROZEN,
        RESUMED_AT_NEXT_TIER,
        ABORTED_PRESERVING_PASSED_TIERS
    }

    private Tier currentTier = Tier.TIER_1_SINGLE_BOLT;
    private int telegraphPercent = 0;
    private boolean strikeReleased = false;
    private boolean supplyCutActive = false;
    private boolean frozenOnDisconnect = false;
    private boolean allTiersCompleted = false;
    private final EnumSet<Tier> passedTiers = EnumSet.noneOf(Tier.class);

    public Tier currentTier() { return currentTier; }
    public int telegraphPercent() { return telegraphPercent; }
    public boolean strikeReleased() { return strikeReleased; }
    public boolean supplyCutActive() { return supplyCutActive; }
    public boolean frozenOnDisconnect() { return frozenOnDisconnect; }
    public boolean allTiersCompleted() { return allTiersCompleted; }
    public Set<Tier> passedTiers() { return Collections.unmodifiableSet(passedTiers); }

    public void beginTier(Tier tier) {
        if (tier == null) throw new IllegalArgumentException("tier must not be null");
        this.currentTier = tier;
        this.telegraphPercent = 0;
        this.strikeReleased = false;
        this.supplyCutActive = tier.startsSupplyCut();
        this.frozenOnDisconnect = false;
    }

    /**
     * Advances warning telegraph inside [0..100].
     * Strictly guarantees NO strike is released before telegraphPercent reaches 100 (T).
     */
    public boolean advanceTelegraph(int deltaPercent) {
        if (frozenOnDisconnect || allTiersCompleted) {
            return false;
        }
        telegraphPercent = Math.max(0, Math.min(100, telegraphPercent + Math.max(0, deltaPercent)));
        if (telegraphPercent >= 100) {
            strikeReleased = true;
            return true;
        }
        strikeReleased = false;
        return false;
    }

    public boolean restoreSupplyLine() {
        if (!supplyCutActive) {
            return false;
        }
        supplyCutActive = false;
        return true;
    }

    public boolean completeCurrentTier(boolean survived) {
        if (!strikeReleased || frozenOnDisconnect) {
            return false;
        }
        if (survived) {
            passedTiers.add(currentTier);
            if (currentTier == Tier.TIER_9_CLOUD_DRAGON) {
                allTiersCompleted = true;
            } else {
                beginTier(Tier.byLevel(currentTier.level() + 1));
            }
            return true;
        }
        strikeReleased = false;
        telegraphPercent = 0;
        return false;
    }

    public void freezeOnDisconnect() {
        if (!allTiersCompleted) {
            this.frozenOnDisconnect = true;
            this.strikeReleased = false;
        }
    }

    /**
     * Rejoin snapshot verification: never replays already passed tiers and aborts cleanly if
     * arena, structure integrity, ownership, authorization, or supply checks fail.
     */
    public ResumeOutcome resumeAfterRejoin(
            boolean sameOwner,
            boolean sameArena,
            boolean structuresIntact,
            boolean authorized,
            boolean supplyReady
    ) {
        if (!frozenOnDisconnect) {
            return ResumeOutcome.NOT_FROZEN;
        }
        if (!sameOwner || !sameArena || !structuresIntact || !authorized || !supplyReady) {
            frozenOnDisconnect = false;
            telegraphPercent = 0;
            strikeReleased = false;
            return ResumeOutcome.ABORTED_PRESERVING_PASSED_TIERS;
        }
        int nextLevel = Math.min(9, passedTiers.size() + 1);
        beginTier(Tier.byLevel(nextLevel));
        return ResumeOutcome.RESUMED_AT_NEXT_TIER;
    }
}
