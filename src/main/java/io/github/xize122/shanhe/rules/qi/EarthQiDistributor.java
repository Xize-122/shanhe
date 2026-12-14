package io.github.xize122.shanhe.rules.qi;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Fair round-robin distributor within a single 16x16 earth qi column.
 * Total granted across all consumers never exceeds the column's remaining normal allowance (2/round).
 */
public final class EarthQiDistributor {
    public record ConsumerDemand(String key, int requested) {}

    private EarthQiDistributor() {}

    public static Map<String, Integer> distribute(
            EarthQiColumnRule column,
            List<ConsumerDemand> demands,
            long roundIndex
    ) {
        Map<String, Integer> allocations = new LinkedHashMap<>();
        if (demands == null || demands.isEmpty()) {
            return allocations;
        }

        List<ConsumerDemand> active = demands.stream()
                .filter(d -> d.requested() > 0)
                .sorted(Comparator.comparing(ConsumerDemand::key))
                .toList();

        if (active.isEmpty() || column.remainingNormalAllowance() <= 0) {
            return allocations;
        }

        int n = active.size();
        int start = (int) Math.floorMod(roundIndex, n);
        int[] granted = new int[n];
        int[] remainingNeed = new int[n];
        for (int i = 0; i < n; i++) {
            remainingNeed[i] = active.get(i).requested();
        }

        boolean progressed = true;
        while (column.remainingNormalAllowance() > 0 && progressed) {
            progressed = false;
            for (int offset = 0; offset < n && column.remainingNormalAllowance() > 0; offset++) {
                int idx = (start + offset) % n;
                if (remainingNeed[idx] > 0) {
                    int took = column.drawNormal(1);
                    if (took > 0) {
                        granted[idx] += took;
                        remainingNeed[idx] -= took;
                        progressed = true;
                    }
                }
            }
        }

        for (int i = 0; i < n; i++) {
            if (granted[i] > 0) {
                allocations.put(active.get(i).key(), granted[i]);
            }
        }
        return allocations;
    }
}
