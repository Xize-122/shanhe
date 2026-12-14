package io.github.xize122.shanhe.rules.furnace;

import java.util.Collections;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Pure rule for Public Furnace Permissions & Atomic Output Commit (公炉分权与唯一交付):
 * - Separates VIEW, ADJUST_TEMP, INSERT_MATERIALS, and EXTRACT_OUTPUT permissions.
 * - Owner can grant/revoke visitor permissions at any time; revoking immediately blocks visitor temp/insert
 *   while letting the owner resume or complete already-paid batches.
 * - Output owner is designated before start; atomic commitOutputOnce guarantees single delivery across
 *   downstream hopper disconnects or breaks without rolling back or refunding.
 */
public final class FurnaceAccessPolicy {
    public enum Permission {
        VIEW,
        ADJUST_TEMP,
        INSERT_MATERIALS,
        EXTRACT_OUTPUT
    }

    public record Snapshot(
            String ownerId,
            String designatedOutputOwnerId,
            Map<String, EnumSet<Permission>> visitorGrants,
            Set<String> committedReceipts
    ) {}

    private String ownerId = "";
    private String designatedOutputOwnerId = "";
    private final Map<String, EnumSet<Permission>> visitorGrants = new HashMap<>();
    private final Set<String> committedReceipts = new HashSet<>();

    public void bindOwner(String ownerId) {
        if (this.ownerId.isEmpty() && ownerId != null && !ownerId.isEmpty()) {
            this.ownerId = ownerId;
        }
    }

    public String ownerId() {
        return ownerId;
    }

    public String designatedOutputOwnerId() {
        return designatedOutputOwnerId;
    }

    public void setDesignatedOutputOwner(String actorId) {
        this.designatedOutputOwnerId = actorId == null ? "" : actorId;
    }

    public void grantVisitor(String visitorId, EnumSet<Permission> permissions) {
        if (visitorId == null || visitorId.isEmpty() || permissions == null || permissions.isEmpty()) {
            return;
        }
        visitorGrants.put(visitorId, EnumSet.copyOf(permissions));
    }

    public void revokeVisitor(String visitorId) {
        if (visitorId != null) {
            visitorGrants.remove(visitorId);
        }
    }

    public boolean hasPermission(String actorId, Permission perm) {
        if (ownerId.isEmpty()) {
            return true; // unclaimed personal furnace follows baseline access
        }
        if (actorId != null && actorId.equals(ownerId)) {
            return true;
        }
        if (perm == Permission.EXTRACT_OUTPUT && !designatedOutputOwnerId.isEmpty() && designatedOutputOwnerId.equals(actorId)) {
            return true;
        }
        EnumSet<Permission> set = actorId == null ? null : visitorGrants.get(actorId);
        return set != null && set.contains(perm);
    }

    public boolean canExtractOutput(String actorId) {
        return hasPermission(actorId, Permission.EXTRACT_OUTPUT);
    }

    /**
     * Atomically commits output delivery for a finished batch receipt.
     * Returns true ONLY the first time; subsequent attempts (including after hopper removal/relog) return false.
     */
    public boolean commitOutputOnce(String receiptId, String targetContainerId) {
        if (receiptId == null || receiptId.isEmpty() || targetContainerId == null || targetContainerId.isEmpty()) {
            return false;
        }
        return committedReceipts.add(receiptId);
    }

    public boolean isReceiptCommitted(String receiptId) {
        return receiptId != null && committedReceipts.contains(receiptId);
    }

    public Map<String, EnumSet<Permission>> visitorGrants() {
        return Collections.unmodifiableMap(visitorGrants);
    }

    public Set<String> committedReceipts() {
        return Collections.unmodifiableSet(committedReceipts);
    }

    public Snapshot toSnapshot() {
        Map<String, EnumSet<Permission>> copyGrants = new HashMap<>();
        for (var e : visitorGrants.entrySet()) {
            copyGrants.put(e.getKey(), EnumSet.copyOf(e.getValue()));
        }
        return new Snapshot(ownerId, designatedOutputOwnerId, copyGrants, new HashSet<>(committedReceipts));
    }

    public static FurnaceAccessPolicy fromSnapshot(Snapshot s) {
        FurnaceAccessPolicy p = new FurnaceAccessPolicy();
        p.ownerId = s.ownerId() == null ? "" : s.ownerId();
        p.designatedOutputOwnerId = s.designatedOutputOwnerId() == null ? "" : s.designatedOutputOwnerId();
        if (s.visitorGrants() != null) {
            for (var e : s.visitorGrants().entrySet()) {
                p.grantVisitor(e.getKey(), e.getValue());
            }
        }
        if (s.committedReceipts() != null) {
            p.committedReceipts.addAll(s.committedReceipts());
        }
        return p;
    }
}
