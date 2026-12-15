package io.github.xize122.shanhe.rules.world;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public final class WorldSourceLedger {
    public enum SourceState {
        ACTIVE,
        DEPLETED,
        REMOVED
    }

    public record SourceEntry(String sourceId, String dimensionId, SourceState state, int remainingUnits) {}

    private final Map<String, SourceEntry> entries = new LinkedHashMap<>();

    public boolean registerSource(String sourceId, String dimensionId, int initialUnits) {
        if (sourceId == null || sourceId.isBlank() || dimensionId == null || dimensionId.isBlank() || initialUnits <= 0) {
            return false;
        }
        if (entries.containsKey(sourceId)) {
            return false;
        }
        entries.put(sourceId, new SourceEntry(sourceId, dimensionId, SourceState.ACTIVE, initialUnits));
        return true;
    }

    public int draw(String sourceId, int requested) {
        SourceEntry entry = entries.get(sourceId);
        if (entry == null || entry.state() != SourceState.ACTIVE || requested <= 0) {
            return 0;
        }
        int taken = Math.min(entry.remainingUnits(), requested);
        int left = entry.remainingUnits() - taken;
        SourceState nextState = left == 0 ? SourceState.DEPLETED : SourceState.ACTIVE;
        entries.put(sourceId, new SourceEntry(entry.sourceId(), entry.dimensionId(), nextState, left));
        return taken;
    }

    public boolean markRemoved(String sourceId) {
        SourceEntry entry = entries.get(sourceId);
        if (entry == null) {
            return false;
        }
        entries.put(sourceId, new SourceEntry(entry.sourceId(), entry.dimensionId(), SourceState.REMOVED, 0));
        return true;
    }

    public boolean canRespawn(String sourceId) {
        SourceEntry entry = entries.get(sourceId);
        return entry == null;
    }

    public SourceEntry get(String sourceId) {
        return entries.get(sourceId);
    }

    public Map<String, SourceEntry> allEntries() {
        return Collections.unmodifiableMap(entries);
    }

    public void restoreEntry(SourceEntry entry) {
        if (entry != null && entry.sourceId() != null && !entry.sourceId().isBlank()) {
            entries.put(entry.sourceId(), entry);
        }
    }
}
