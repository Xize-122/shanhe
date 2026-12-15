package io.github.xize122.shanhe.rules.qi;

import io.github.xize122.shanhe.api.ShanheConstants;
import io.github.xize122.shanhe.rules.formation.DualReleasePedestalRule;
import io.github.xize122.shanhe.rules.formation.ReleasePedestalRule;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Unified per-round Qi settlement across Earth Qi Column, attached Vein/Valve nodes,
 * Dual/Single Release Pedestals, and Qi Pillars.
 * Shared by both unit tests and {@code ShanheWorldEvents} so live world behavior matches spec math.
 */
public final class RoundQiSettlementRule {
    public static final class VeinHandle {
        public final long sourceKey;
        public final VeinAndValveRule rule;
        public final boolean forcedAuthorized;
        public boolean stepped;
        public int spareOutput;

        public VeinHandle(long sourceKey, VeinAndValveRule rule, boolean forcedAuthorized) {
            this.sourceKey = sourceKey;
            this.rule = rule;
            this.forcedAuthorized = forcedAuthorized;
        }
    }

    public static final class DualPedestalHandle {
        public final DualReleasePedestalRule rule;
        public int remainingBudget;

        public DualPedestalHandle(DualReleasePedestalRule rule, int remainingBudget) {
            this.rule = rule;
            this.remainingBudget = Math.max(0, remainingBudget);
        }
    }

    public static final class SinglePedestalHandle {
        public final ReleasePedestalRule rule;
        public int remainingBudget;

        public SinglePedestalHandle(ReleasePedestalRule rule, int remainingBudget) {
            this.rule = rule;
            this.remainingBudget = Math.max(0, remainingBudget);
        }
    }

    private RoundQiSettlementRule() {}

    public static void settleLocalProviders(
            EarthQiColumnRule column,
            List<EarthQiDistributor.ConsumerDemand> demands,
            Map<String, Integer> grants,
            List<VeinHandle> veins,
            List<DualPedestalHandle> dualPedestals,
            List<SinglePedestalHandle> singlePedestals,
            List<QiPillarRule> allEligiblePillars,
            List<QiPillarRule> chunkLocalPillars,
            long roundIndex
    ) {
        int pillarChargeRoom = 0;
        for (QiPillarRule p : chunkLocalPillars) {
            pillarChargeRoom += p.remainingChargeRoom(roundIndex);
        }

        // 1) Step attached unstepped veins once per vein source, feeding consumer deficits and reserving unused normal output
        int veinPool = 0;
        if (!veins.isEmpty()) {
            int remainingConsumerDeficit = sumDeficits(demands, grants);
            for (VeinHandle vh : veins) {
                if (vh.stepped) continue;
                int spareRoom = Math.max(0, pillarChargeRoom - veinPool);
                int normalWant = Math.min(ShanheConstants.SMALL_VEIN_NORMAL_OUTPUT, remainingConsumerDeficit + spareRoom);
                int want = vh.forcedAuthorized
                        ? Math.max(normalWant, remainingConsumerDeficit)
                        : normalWant;
                if (want <= 0 && remainingConsumerDeficit == 0 && spareRoom == 0) {
                    continue;
                }
                int drawn = vh.rule.stepRound(want, vh.forcedAuthorized);
                vh.stepped = true;
                int usedForConsumers = Math.min(drawn, remainingConsumerDeficit);
                remainingConsumerDeficit -= usedForConsumers;
                veinPool += drawn;
                if (remainingConsumerDeficit == 0 && Math.max(0, pillarChargeRoom - (veinPool - usedForConsumers)) == 0) {
                    break;
                }
            }
        }

        // Distribute veinPool round-robin/in-order to consumer deficits (non-GC first if any GC exists so non-GC isn't starved,
        // or proportionally; if GC later fails sufficiency, its unused natural share returns to non-GC anyway)
        if (veinPool > 0 && !demands.isEmpty()) {
            veinPool = allocatePoolToDeficits(demands, grants, veinPool, false);
        }

        // 2) Pre-check each GC demand atomically BEFORE draining pedestals or pillars
        List<EarthQiDistributor.ConsumerDemand> failingGcDemands = new ArrayList<>();
        List<EarthQiDistributor.ConsumerDemand> passingDemands = new ArrayList<>();
        int nonGcDeficit = 0;
        for (EarthQiDistributor.ConsumerDemand d : demands) {
            if (!isGoldenCoreDemand(d.key())) {
                passingDemands.add(d);
                nonGcDeficit += Math.max(0, d.requested() - grants.getOrDefault(d.key(), 0));
            }
        }
        int totalBackupCapacity = estimatePedestalAndPillarCapacity(dualPedestals, singlePedestals, allEligiblePillars, roundIndex);
        int backupAfterNonGc = Math.max(0, totalBackupCapacity - nonGcDeficit);

        int reclaimedNaturalFromFailingGc = 0;
        for (EarthQiDistributor.ConsumerDemand d : demands) {
            if (!isGoldenCoreDemand(d.key())) continue;
            int current = grants.getOrDefault(d.key(), 0);
            int deficit = Math.max(0, d.requested() - current);
            if (deficit > backupAfterNonGc) {
                // This GC challenge CANNOT meet full cost this round -> abort draining rescue sources for it
                failingGcDemands.add(d);
                reclaimedNaturalFromFailingGc += current;
                grants.put(d.key(), 0);
            } else {
                passingDemands.add(d);
                backupAfterNonGc -= deficit;
            }
        }

        if (reclaimedNaturalFromFailingGc > 0 && !passingDemands.isEmpty()) {
            reclaimedNaturalFromFailingGc = allocatePoolToDeficits(passingDemands, grants, reclaimedNaturalFromFailingGc, false);
            if (reclaimedNaturalFromFailingGc > 0) {
                veinPool += reclaimedNaturalFromFailingGc;
            }
        }

        // 3) Satisfy remaining deficits of viable demands in priority order: DualPedestals -> SinglePedestals -> QiPillars
        for (EarthQiDistributor.ConsumerDemand d : passingDemands) {
            int deficit = d.requested() - grants.getOrDefault(d.key(), 0);
            if (deficit <= 0) continue;

            for (DualPedestalHandle dual : dualPedestals) {
                if (deficit <= 0) break;
                if (dual.remainingBudget <= 0 || dual.rule.totalStoneQi() <= 0) continue;
                int released = dual.rule.stepRelease(Math.min(deficit, dual.remainingBudget));
                if (released > 0) {
                    dual.remainingBudget -= released;
                    grants.merge(d.key(), released, Integer::sum);
                    deficit -= released;
                }
            }

            for (SinglePedestalHandle single : singlePedestals) {
                if (deficit <= 0) break;
                if (single.remainingBudget <= 0 || !single.rule.hasStone() || single.rule.stoneQi() <= 0) continue;
                int released = single.rule.stepRelease(Math.min(deficit, single.remainingBudget));
                if (released > 0) {
                    single.remainingBudget -= released;
                    grants.merge(d.key(), released, Integer::sum);
                    deficit -= released;
                }
            }

            for (QiPillarRule pillar : allEligiblePillars) {
                if (deficit <= 0) break;
                if (pillar.storage() <= 0) continue;
                int drawn = pillar.discharge(deficit, roundIndex);
                if (drawn > 0) {
                    grants.merge(d.key(), drawn, Integer::sum);
                    deficit -= drawn;
                }
            }
        }

        // 4) Passively charge chunk-local QiPillars from unused veinPool first, then unused normal EarthQiColumn allowance
        if (veinPool > 0) {
            for (QiPillarRule pillar : chunkLocalPillars) {
                if (veinPool <= 0) break;
                int charged = pillar.charge(veinPool, roundIndex);
                if (charged > 0) {
                    veinPool -= charged;
                }
            }
        }

        int spareEarth = column.remainingNormalAllowance();
        if (spareEarth > 0) {
            for (QiPillarRule pillar : chunkLocalPillars) {
                if (spareEarth <= 0) break;
                if (pillar.storage() >= ShanheConstants.QI_PILLAR_CAPACITY) continue;
                int want = Math.min(spareEarth, ShanheConstants.QI_PILLAR_CAPACITY - pillar.storage());
                int pulled = column.drawNormal(want);
                if (pulled > 0) {
                    int charged = pillar.charge(pulled, roundIndex);
                    if (charged < pulled) {
                        column.returnQiToWorld(pulled - charged);
                    }
                    spareEarth = column.remainingNormalAllowance();
                }
            }
        }
    }

    private static boolean isGoldenCoreDemand(String key) {
        return key != null && key.startsWith("GC:");
    }

    private static int sumDeficits(List<EarthQiDistributor.ConsumerDemand> demands, Map<String, Integer> grants) {
        int sum = 0;
        for (EarthQiDistributor.ConsumerDemand d : demands) {
            int def = d.requested() - grants.getOrDefault(d.key(), 0);
            if (def > 0) sum += def;
        }
        return sum;
    }

    private static int allocatePoolToDeficits(
            List<EarthQiDistributor.ConsumerDemand> demands,
            Map<String, Integer> grants,
            int pool,
            boolean skipGc
    ) {
        int remaining = pool;
        for (EarthQiDistributor.ConsumerDemand d : demands) {
            if (remaining <= 0) break;
            if (skipGc && isGoldenCoreDemand(d.key())) continue;
            int def = d.requested() - grants.getOrDefault(d.key(), 0);
            int give = Math.min(remaining, Math.max(0, def));
            if (give > 0) {
                grants.merge(d.key(), give, Integer::sum);
                remaining -= give;
            }
        }
        return remaining;
    }

    private static int estimatePedestalAndPillarCapacity(
            List<DualPedestalHandle> dualPedestals,
            List<SinglePedestalHandle> singlePedestals,
            List<QiPillarRule> pillars,
            long roundIndex
    ) {
        int cap = 0;
        for (DualPedestalHandle dual : dualPedestals) {
            cap += Math.min(dual.remainingBudget, dual.rule.totalStoneQi());
        }
        for (SinglePedestalHandle single : singlePedestals) {
            if (single.rule.hasStone()) {
                cap += Math.min(single.remainingBudget, single.rule.stoneQi());
            }
        }
        for (QiPillarRule p : pillars) {
            cap += p.remainingDischargeRoom(roundIndex);
        }
        return cap;
    }
}
