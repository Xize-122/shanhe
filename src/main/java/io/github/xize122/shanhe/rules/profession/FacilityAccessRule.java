package io.github.xize122.shanhe.rules.profession;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Pure access & authority control policy shared by Teleport Pad and Puppet Workbench.
 */
public final class FacilityAccessRule {
    public record Snapshot(
            String ownerId,
            boolean publicAccess,
            boolean authorityEnabled,
            Set<String> allowedPlayers
    ) {}

    private String ownerId = "";
    private boolean publicAccess = false;
    private boolean authorityEnabled = true;
    private final Set<String> allowedPlayers = new LinkedHashSet<>();

    public void bindOwner(String playerId) {
        if (playerId != null && !playerId.isEmpty() && ownerId.isEmpty()) {
            this.ownerId = playerId;
        }
    }

    public void forceBindOwner(String playerId) {
        this.ownerId = playerId == null ? "" : playerId;
    }

    public boolean canManage(String actorId) {
        if (ownerId.isEmpty()) {
            return true;
        }
        return actorId != null && ownerId.equals(actorId);
    }

    public boolean canUse(String actorId) {
        if (ownerId.isEmpty() || publicAccess) {
            return true;
        }
        if (actorId == null || actorId.isEmpty()) {
            return false;
        }
        return ownerId.equals(actorId) || allowedPlayers.contains(actorId);
    }

    public boolean grant(String actorId, String playerId) {
        if (!canManage(actorId) || playerId == null || playerId.isEmpty()) {
            return false;
        }
        return allowedPlayers.add(playerId);
    }

    public boolean revoke(String actorId, String playerId) {
        if (!canManage(actorId) || playerId == null || playerId.isEmpty()) {
            return false;
        }
        return allowedPlayers.remove(playerId);
    }

    public boolean setPublicAccess(String actorId, boolean enabled) {
        if (!canManage(actorId)) {
            return false;
        }
        this.publicAccess = enabled;
        return true;
    }

    public boolean setAuthorityEnabled(String actorId, boolean enabled) {
        if (!canManage(actorId)) {
            return false;
        }
        this.authorityEnabled = enabled;
        return true;
    }

    public String ownerId() { return ownerId; }
    public boolean publicAccess() { return publicAccess; }
    public boolean isWorkAuthorized() { return authorityEnabled; }
    public Set<String> allowedPlayers() { return Collections.unmodifiableSet(allowedPlayers); }

    public Snapshot toSnapshot() {
        return new Snapshot(ownerId, publicAccess, authorityEnabled, new LinkedHashSet<>(allowedPlayers));
    }

    public static FacilityAccessRule fromSnapshot(Snapshot s) {
        FacilityAccessRule r = new FacilityAccessRule();
        if (s == null) {
            return r;
        }
        r.ownerId = s.ownerId() == null ? "" : s.ownerId();
        r.publicAccess = s.publicAccess();
        r.authorityEnabled = s.authorityEnabled();
        if (s.allowedPlayers() != null) {
            r.allowedPlayers.addAll(s.allowedPlayers());
        }
        return r;
    }
}
