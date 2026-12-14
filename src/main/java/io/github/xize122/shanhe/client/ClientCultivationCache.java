package io.github.xize122.shanhe.client;

import io.github.xize122.shanhe.rules.qi.CultivationSnapshot;

public final class ClientCultivationCache {
    private static CultivationSnapshot latest = new CultivationSnapshot(0, 0, 0, 0, 0, false, false, 0);

    private ClientCultivationCache() {}

    public static void update(CultivationSnapshot snapshot) {
        latest = snapshot;
    }

    public static CultivationSnapshot latest() {
        return latest;
    }
}
