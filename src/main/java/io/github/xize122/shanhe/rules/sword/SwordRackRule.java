package io.github.xize122.shanhe.rules.sword;

import io.github.xize122.shanhe.api.ShanheConstants;

/**
 * Pure rule for the Single-Slot Nurturing Sword Rack (温养剑架):
 * - Holds at most 1 unique bonded sword (artifactUid, generation, ownerId).
 * - Bottom hopper extraction is ALWAYS forbidden.
 * - External qi buffer [0..64] fuels patrol / nurturing.
 * - Comparator output: 0 (empty), 8 (sword out on patrol), 15 (sword resting on rack).
 */
public final class SwordRackRule {
    public record Snapshot(
            boolean hasSword,
            String artifactUid,
            int generation,
            String ownerId,
            boolean outOnPatrol,
            int qiBuffer
    ) {}

    private boolean hasSword;
    private String artifactUid = "";
    private int generation = 0;
    private String ownerId = "";
    private boolean outOnPatrol = false;
    private int qiBuffer = 0;

    public boolean placeSword(String uid, int gen, String owner) {
        if (hasSword || uid == null || uid.isEmpty() || gen <= 0) {
            return false;
        }
        this.hasSword = true;
        this.artifactUid = uid;
        this.generation = gen;
        this.ownerId = owner == null ? "" : owner;
        this.outOnPatrol = false;
        return true;
    }

    public boolean removeSword() {
        if (!hasSword || outOnPatrol) {
            return false;
        }
        this.hasSword = false;
        this.artifactUid = "";
        this.generation = 0;
        this.ownerId = "";
        return true;
    }

    public boolean markOutOnPatrol() {
        if (!hasSword || outOnPatrol) {
            return false;
        }
        this.outOnPatrol = true;
        return true;
    }

    public boolean returnFromPatrol(String uid, int newGen) {
        if (!hasSword || !outOnPatrol || !this.artifactUid.equals(uid) || newGen <= this.generation) {
            return false;
        }
        this.generation = newGen;
        this.outOnPatrol = false;
        return true;
    }

    public int chargeExternalQi(int available) {
        if (available <= 0 || qiBuffer >= ShanheConstants.SWORD_RACK_QI_BUFFER_CAP) {
            return 0;
        }
        int added = Math.min(available, ShanheConstants.SWORD_RACK_QI_BUFFER_CAP - qiBuffer);
        qiBuffer += added;
        return added;
    }

    public boolean spendBufferQi(int amount) {
        if (amount <= 0) {
            return true;
        }
        if (qiBuffer < amount) {
            return false;
        }
        qiBuffer -= amount;
        return true;
    }

    public boolean bottomHopperExtractAllowed() {
        return false;
    }

    public int comparatorOutput() {
        if (!hasSword) {
            return 0;
        }
        return outOnPatrol ? 8 : 15;
    }

    public boolean hasSword() { return hasSword; }
    public String artifactUid() { return artifactUid; }
    public int generation() { return generation; }
    public String ownerId() { return ownerId; }
    public boolean outOnPatrol() { return outOnPatrol; }
    public int qiBuffer() { return qiBuffer; }

    public Snapshot toSnapshot() {
        return new Snapshot(hasSword, artifactUid, generation, ownerId, outOnPatrol, qiBuffer);
    }

    public static SwordRackRule fromSnapshot(Snapshot s) {
        SwordRackRule r = new SwordRackRule();
        r.hasSword = s.hasSword();
        r.artifactUid = s.artifactUid() == null ? "" : s.artifactUid();
        r.generation = Math.max(0, s.generation());
        r.ownerId = s.ownerId() == null ? "" : s.ownerId();
        r.outOnPatrol = s.hasSword() && s.outOnPatrol();
        r.qiBuffer = Math.max(0, Math.min(ShanheConstants.SWORD_RACK_QI_BUFFER_CAP, s.qiBuffer()));
        return r;
    }
}
