package io.github.xize122.shanhe.rules.sword;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Global five-state unique artifact ledger:
 * IN_HAND, ON_RACK, IN_FLIGHT, ENTRUSTED, TOMB.
 * Every state transition checks expectedGeneration and increments generation atomically,
 * preventing duplication across disconnect, death, or rack breaking.
 */
public final class UniqueArtifactLedger {
    public enum State {
        IN_HAND(0),
        ON_RACK(1),
        IN_FLIGHT(2),
        ENTRUSTED(3),
        TOMB(4),
        FROZEN_AUDIT(5);

        private final int code;

        State(int code) { this.code = code; }
        public int code() { return code; }
    }

    public record ArtifactEntry(String uid, int generation, State state, String holderId) {}

    private final Map<String, ArtifactEntry> entries = new LinkedHashMap<>();

    public ArtifactEntry registerNew(String uid, String holderId) {
        if (uid == null || uid.isEmpty() || entries.containsKey(uid)) {
            return null;
        }
        ArtifactEntry created = new ArtifactEntry(uid, 1, State.IN_HAND, holderId == null ? "" : holderId);
        entries.put(uid, created);
        return created;
    }

    public ArtifactEntry transition(String uid, int expectedGeneration, State newState, String newHolderId) {
        ArtifactEntry current = entries.get(uid);
        if (current == null || current.generation() != expectedGeneration || newState == null) {
            return null;
        }
        ArtifactEntry updated = new ArtifactEntry(
                uid,
                current.generation() + 1,
                newState,
                newHolderId == null ? "" : newHolderId
        );
        entries.put(uid, updated);
        return updated;
    }

    public ArtifactEntry get(String uid) {
        return entries.get(uid);
    }

    public void restoreEntry(ArtifactEntry entry) {
        if (entry != null && entry.uid() != null && !entry.uid().isEmpty()) {
            entries.put(entry.uid(), entry);
        }
    }

    public Map<String, ArtifactEntry> allEntries() {
        return Collections.unmodifiableMap(entries);
    }
}
