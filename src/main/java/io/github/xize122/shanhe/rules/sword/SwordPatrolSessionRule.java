package io.github.xize122.shanhe.rules.sword;

import io.github.xize122.shanhe.rules.qi.Realm;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Pure stateful session rule for live round-by-round Sword Rack delegation & patrol (留山 / 托剑巡田).
 * Coordinates authorization (owner vs delegate), Jade Slip route binding, round-by-round qi spend,
 * obstacle/authority-revoke halts without cloning, and safe recovery or break settlement.
 */
public final class SwordPatrolSessionRule {
    public enum SessionState {
        IDLE,
        PATROLLING,
        HALTED_IN_FIELD
    }

    public enum BreakResolution {
        NONE,
        DROP_SINGLE_AT_FIELD,
        FROZEN_NO_DROP
    }

    public record DispatchResult(
            boolean started,
            int flightGeneration,
            int remainingBufferQi
    ) {}

    public record StepResult(
            SessionState state,
            SwordPathRule.Waypoint activeWaypoint,
            boolean harvestAllowed,
            boolean completedNow,
            boolean haltedNow,
            int newGeneration
    ) {}

    public record RecoverResult(
            boolean recovered,
            int newGeneration
    ) {}

    public record BreakOutcome(
            BreakResolution resolution,
            int newGeneration,
            SwordPathRule.Waypoint dropOffset
    ) {}

    public record Snapshot(
            String ownerId,
            int ownerRealmIndex,
            Set<String> delegates,
            List<SwordPathRule.Waypoint> boundRoute,
            SessionState sessionState,
            String activeDelegateId,
            int completedRounds,
            int targetRounds,
            int lastWaypointIndex,
            int activeFlightGen,
            int haltedDx,
            int haltedDy,
            int haltedDz
    ) {}

    private String ownerId = "";
    private Realm ownerRealm = Realm.MORTAL;
    private final Set<String> delegates = new LinkedHashSet<>();
    private final List<SwordPathRule.Waypoint> boundRoute = new ArrayList<>();
    private SessionState sessionState = SessionState.IDLE;
    private String activeDelegateId = "";
    private int completedRounds = 0;
    private int targetRounds = 0;
    private int lastWaypointIndex = 0;
    private int activeFlightGen = 0;
    private int haltedDx = 0;
    private int haltedDy = 0;
    private int haltedDz = 0;

    public void bindOwner(String actorId, Realm realm) {
        if (actorId != null && !actorId.isEmpty() && ownerId.isEmpty()) {
            this.ownerId = actorId;
        }
        if (realm != null && (actorId == null || ownerId.isEmpty() || ownerId.equals(actorId))) {
            this.ownerRealm = realm;
        }
    }

    public void updateOwnerRealmIfOwner(String actorId, Realm realm) {
        if (realm != null && canManage(actorId)) {
            this.ownerRealm = realm;
        }
    }

    public boolean canTakeSword(String actorId) {
        if (ownerId.isEmpty()) {
            return true;
        }
        return actorId != null && ownerId.equals(actorId);
    }

    public boolean canManage(String actorId) {
        if (ownerId.isEmpty()) {
            return true;
        }
        return actorId != null && ownerId.equals(actorId);
    }

    public boolean canDispatch(String actorId) {
        if (canManage(actorId)) {
            return true;
        }
        return actorId != null && delegates.contains(actorId);
    }

    public boolean grantDelegate(String actorId, String delegateId) {
        if (!canManage(actorId) || delegateId == null || delegateId.isEmpty()) {
            return false;
        }
        return delegates.add(delegateId);
    }

    public boolean revokeDelegate(String actorId, String delegateId) {
        if (!canManage(actorId) || delegateId == null || delegateId.isEmpty()) {
            return false;
        }
        return delegates.remove(delegateId);
    }

    public boolean bindRoute(String actorId, List<SwordPathRule.Waypoint> route) {
        if (!canManage(actorId) || route == null || route.isEmpty() || route.size() > 8) {
            return false;
        }
        boundRoute.clear();
        boundRoute.addAll(route);
        return true;
    }

    public boolean isActiveAuthorityValid() {
        if (activeDelegateId == null || activeDelegateId.isEmpty()) {
            return true;
        }
        if (ownerId.isEmpty() || ownerId.equals(activeDelegateId)) {
            return true;
        }
        return delegates.contains(activeDelegateId);
    }

    public DispatchResult startPatrol(
            String actorId,
            Realm fallbackOwnerRealm,
            SwordRackRule rack,
            UniqueArtifactLedger ledger,
            int requestedRounds
    ) {
        if (!canDispatch(actorId) || rack == null || ledger == null
                || !rack.hasSword() || rack.outOnPatrol()
                || boundRoute.isEmpty()
                || sessionState != SessionState.IDLE) {
            return new DispatchResult(false, 0, rack == null ? 0 : rack.qiBuffer());
        }
        Realm effectiveRealm = ownerRealm.index() >= Realm.GOLDEN_CORE.index()
                ? ownerRealm
                : (fallbackOwnerRealm == null ? Realm.MORTAL : fallbackOwnerRealm);
        if (effectiveRealm.index() < Realm.GOLDEN_CORE.index()) {
            return new DispatchResult(false, 0, rack.qiBuffer());
        }
        if (ownerRealm.index() < effectiveRealm.index()) {
            ownerRealm = effectiveRealm;
        }
        if (rack.qiBuffer() < SwordDelegationRule.dispatchBaseCost()) {
            return new DispatchResult(false, 0, rack.qiBuffer());
        }

        UniqueArtifactLedger.ArtifactEntry flightEntry = ledger.transition(
                rack.artifactUid(),
                rack.generation(),
                UniqueArtifactLedger.State.IN_FLIGHT,
                "patrol:" + (actorId == null ? ownerId : actorId)
        );
        if (flightEntry == null) {
            return new DispatchResult(false, 0, rack.qiBuffer());
        }

        rack.markOutOnPatrol();
        rack.spendBufferQi(SwordDelegationRule.dispatchBaseCost());
        this.sessionState = SessionState.PATROLLING;
        this.activeDelegateId = actorId == null ? "" : actorId;
        this.completedRounds = 0;
        this.targetRounds = Math.max(1, requestedRounds);
        this.lastWaypointIndex = 0;
        this.activeFlightGen = flightEntry.generation();
        SwordPathRule.Waypoint first = boundRoute.get(0);
        this.haltedDx = first.dx();
        this.haltedDy = first.dy();
        this.haltedDz = first.dz();
        return new DispatchResult(true, flightEntry.generation(), rack.qiBuffer());
    }

    public StepResult stepRound(
            SwordRackRule rack,
            UniqueArtifactLedger ledger,
            boolean chunkLoaded,
            boolean waypointBlocked
    ) {
        if (sessionState != SessionState.PATROLLING || rack == null || ledger == null || boundRoute.isEmpty()) {
            SwordPathRule.Waypoint wp = new SwordPathRule.Waypoint(haltedDx, haltedDy, haltedDz);
            return new StepResult(sessionState, wp, false, false, false, rack == null ? 0 : rack.generation());
        }

        int nextIdx = completedRounds % boundRoute.size();
        SwordPathRule.Waypoint nextWp = boundRoute.get(nextIdx);
        if (!chunkLoaded || !isActiveAuthorityValid() || waypointBlocked
                || !rack.spendBufferQi(SwordDelegationRule.costPerPatrolRound())) {
            this.sessionState = SessionState.HALTED_IN_FIELD;
            this.haltedDx = nextWp.dx();
            this.haltedDy = nextWp.dy();
            this.haltedDz = nextWp.dz();
            return new StepResult(SessionState.HALTED_IN_FIELD, nextWp, false, false, true, activeFlightGen);
        }

        this.lastWaypointIndex = nextIdx;
        this.haltedDx = nextWp.dx();
        this.haltedDy = nextWp.dy();
        this.haltedDz = nextWp.dz();
        this.completedRounds++;

        if (this.completedRounds >= this.targetRounds) {
            int expectedGen = activeFlightGen > 0 ? activeFlightGen : ledger.get(rack.artifactUid()).generation();
            UniqueArtifactLedger.ArtifactEntry returned = ledger.transition(
                    rack.artifactUid(),
                    expectedGen,
                    UniqueArtifactLedger.State.ON_RACK,
                    "rack"
            );
            if (returned == null) {
                this.sessionState = SessionState.HALTED_IN_FIELD;
                return new StepResult(SessionState.HALTED_IN_FIELD, nextWp, true, false, true, expectedGen);
            }
            rack.returnFromPatrol(rack.artifactUid(), returned.generation());
            this.sessionState = SessionState.IDLE;
            this.activeDelegateId = "";
            this.activeFlightGen = 0;
            return new StepResult(SessionState.IDLE, nextWp, true, true, false, returned.generation());
        }

        return new StepResult(SessionState.PATROLLING, nextWp, true, false, false, activeFlightGen);
    }

    public boolean requestRecall(String actorId) {
        if (!canManage(actorId) || sessionState != SessionState.PATROLLING) {
            return false;
        }
        this.sessionState = SessionState.HALTED_IN_FIELD;
        return true;
    }

    public RecoverResult recoverToRack(String actorId, SwordRackRule rack, UniqueArtifactLedger ledger) {
        if (!canManage(actorId) || rack == null || ledger == null || !rack.hasSword() || !rack.outOnPatrol()) {
            return new RecoverResult(false, rack == null ? 0 : rack.generation());
        }
        UniqueArtifactLedger.ArtifactEntry cur = ledger.get(rack.artifactUid());
        int expectedGen = cur != null ? cur.generation() : activeFlightGen;
        UniqueArtifactLedger.ArtifactEntry returned = ledger.transition(
                rack.artifactUid(),
                expectedGen,
                UniqueArtifactLedger.State.ON_RACK,
                "rack"
        );
        if (returned == null || !rack.returnFromPatrol(rack.artifactUid(), returned.generation())) {
            return new RecoverResult(false, rack.generation());
        }
        this.sessionState = SessionState.IDLE;
        this.activeDelegateId = "";
        this.activeFlightGen = 0;
        return new RecoverResult(true, returned.generation());
    }

    public BreakOutcome resolveBreakWhileOut(
            SwordRackRule rack,
            UniqueArtifactLedger ledger,
            boolean fieldPosLoaded
    ) {
        if (rack == null || ledger == null || !rack.hasSword() || !rack.outOnPatrol()) {
            return new BreakOutcome(BreakResolution.NONE, 0, new SwordPathRule.Waypoint(0, 0, 0));
        }
        UniqueArtifactLedger.ArtifactEntry cur = ledger.get(rack.artifactUid());
        int expectedGen = cur != null ? cur.generation() : activeFlightGen;
        SwordPathRule.Waypoint dropWp = new SwordPathRule.Waypoint(haltedDx, haltedDy, haltedDz);
        if (fieldPosLoaded) {
            UniqueArtifactLedger.ArtifactEntry tomb = ledger.transition(
                    rack.artifactUid(),
                    expectedGen,
                    UniqueArtifactLedger.State.TOMB,
                    "field_tomb"
            );
            int nextGen = tomb != null ? tomb.generation() : expectedGen;
            clearPatrolState();
            return new BreakOutcome(BreakResolution.DROP_SINGLE_AT_FIELD, nextGen, dropWp);
        }
        UniqueArtifactLedger.ArtifactEntry frozen = ledger.transition(
                rack.artifactUid(),
                expectedGen,
                UniqueArtifactLedger.State.FROZEN_AUDIT,
                "frozen_audit"
        );
        int nextGen = frozen != null ? frozen.generation() : expectedGen;
        clearPatrolState();
        return new BreakOutcome(BreakResolution.FROZEN_NO_DROP, nextGen, dropWp);
    }

    private void clearPatrolState() {
        this.sessionState = SessionState.IDLE;
        this.activeDelegateId = "";
        this.completedRounds = 0;
        this.targetRounds = 0;
        this.activeFlightGen = 0;
    }

    public String ownerId() { return ownerId; }
    public Realm ownerRealm() { return ownerRealm; }
    public Set<String> delegates() { return Collections.unmodifiableSet(delegates); }
    public List<SwordPathRule.Waypoint> boundRoute() { return Collections.unmodifiableList(boundRoute); }
    public SessionState sessionState() { return sessionState; }
    public String activeDelegateId() { return activeDelegateId; }
    public int completedRounds() { return completedRounds; }
    public int targetRounds() { return targetRounds; }
    public int lastWaypointIndex() { return lastWaypointIndex; }
    public int activeFlightGen() { return activeFlightGen; }
    public SwordPathRule.Waypoint lastHaltedWaypoint() { return new SwordPathRule.Waypoint(haltedDx, haltedDy, haltedDz); }

    public void clearOwnerAndRouteOnTake() {
        clearPatrolState();
    }

    public Snapshot toSnapshot() {
        return new Snapshot(
                ownerId,
                ownerRealm.index(),
                new LinkedHashSet<>(delegates),
                new ArrayList<>(boundRoute),
                sessionState,
                activeDelegateId,
                completedRounds,
                targetRounds,
                lastWaypointIndex,
                activeFlightGen,
                haltedDx,
                haltedDy,
                haltedDz
        );
    }

    public static SwordPatrolSessionRule fromSnapshot(Snapshot s) {
        SwordPatrolSessionRule r = new SwordPatrolSessionRule();
        if (s == null) {
            return r;
        }
        r.ownerId = s.ownerId() == null ? "" : s.ownerId();
        r.ownerRealm = Realm.fromIndex(s.ownerRealmIndex());
        if (s.delegates() != null) {
            r.delegates.addAll(s.delegates());
        }
        if (s.boundRoute() != null) {
            r.boundRoute.addAll(s.boundRoute());
        }
        r.sessionState = s.sessionState() == null ? SessionState.IDLE : s.sessionState();
        r.activeDelegateId = s.activeDelegateId() == null ? "" : s.activeDelegateId();
        r.completedRounds = Math.max(0, s.completedRounds());
        r.targetRounds = Math.max(0, s.targetRounds());
        r.lastWaypointIndex = Math.max(0, s.lastWaypointIndex());
        r.activeFlightGen = Math.max(0, s.activeFlightGen());
        r.haltedDx = s.haltedDx();
        r.haltedDy = s.haltedDy();
        r.haltedDz = s.haltedDz();
        return r;
    }
}
