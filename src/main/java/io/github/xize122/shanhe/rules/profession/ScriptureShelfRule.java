package io.github.xize122.shanhe.rules.profession;

import java.util.Arrays;

public final class ScriptureShelfRule {
    public static final int MAX_SLOTS = 6;
    public static final int READ_COPY_QI = 10;
    public static final int COPY_ROUNDS = 3;

    public enum ShelfAction {
        READ_COPY,
        TAKE_ORIGINAL
    }

    public enum AccessResult {
        GRANTED_READ_COPY,
        GRANTED_TAKE_ORIGINAL,
        DENIED_TAKING_FORBIDDEN,
        DENIED_EMPTY_SLOT,
        DENIED_INSUFFICIENT_QI,
        DENIED_INVALID_SLOT
    }

    private final String[] slots = new String[MAX_SLOTS];
    private String ownerId = "";

    public String ownerId() { return ownerId; }
    public void setOwnerId(String ownerId) { this.ownerId = ownerId == null ? "" : ownerId; }

    public boolean placeSlip(int slot, String slipTitle) {
        if (slot < 0 || slot >= MAX_SLOTS || slots[slot] != null || slipTitle == null || slipTitle.isBlank()) {
            return false;
        }
        slots[slot] = slipTitle;
        return true;
    }

    public String getSlip(int slot) {
        if (slot < 0 || slot >= MAX_SLOTS) return null;
        return slots[slot];
    }

    public int occupiedCount() {
        int c = 0;
        for (String s : slots) {
            if (s != null) c++;
        }
        return c;
    }

    public int comparatorOutput() {
        return occupiedCount();
    }

    public AccessResult requestAccess(String requesterId, boolean trustedMember, int slot, ShelfAction action, int requesterQi) {
        if (slot < 0 || slot >= MAX_SLOTS) {
            return AccessResult.DENIED_INVALID_SLOT;
        }
        if (slots[slot] == null) {
            return AccessResult.DENIED_EMPTY_SLOT;
        }
        if (action == ShelfAction.READ_COPY) {
            if (requesterQi < READ_COPY_QI) {
                return AccessResult.DENIED_INSUFFICIENT_QI;
            }
            return AccessResult.GRANTED_READ_COPY;
        }
        boolean isOwner = ownerId != null && !ownerId.isEmpty() && ownerId.equals(requesterId);
        if (!isOwner && !trustedMember) {
            return AccessResult.DENIED_TAKING_FORBIDDEN;
        }
        return AccessResult.GRANTED_TAKE_ORIGINAL;
    }

    public String takeOriginal(String requesterId, boolean trustedMember, int slot) {
        AccessResult res = requestAccess(requesterId, trustedMember, slot, ShelfAction.TAKE_ORIGINAL, READ_COPY_QI);
        if (res != AccessResult.GRANTED_TAKE_ORIGINAL) {
            return null;
        }
        String out = slots[slot];
        slots[slot] = null;
        return out;
    }

    public String[] snapshotSlots() {
        return Arrays.copyOf(slots, MAX_SLOTS);
    }

    public void load(String ownerId, String[] loadedSlots) {
        setOwnerId(ownerId);
        Arrays.fill(slots, null);
        if (loadedSlots != null) {
            for (int i = 0; i < Math.min(MAX_SLOTS, loadedSlots.length); i++) {
                if (loadedSlots[i] != null && !loadedSlots[i].isBlank()) {
                    slots[i] = loadedSlots[i];
                }
            }
        }
    }
}
