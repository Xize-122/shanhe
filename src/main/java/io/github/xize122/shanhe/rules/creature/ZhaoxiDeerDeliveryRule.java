package io.github.xize122.shanhe.rules.creature;

/**
 * Pure zero-MC-dependency authoritative rule for Zhaoxi Deer (照溪鹿) 85-block 3-segment herb delivery,
 * server-backed stamina eye extinguishment, broken-bridge halt without teleportation, and single deflation on arrival.
 */
public final class ZhaoxiDeerDeliveryRule {
    public static final int TOTAL_DISTANCE = 85;
    public static final int MAX_STAMINA_EYES = 4;

    public enum SegmentOutcome {
        ADVANCED,
        HALTED_BROKEN_BRIDGE,
        DELIVERED_ONCE,
        WAITING_FULL_CABINET,
        OUT_OF_STAMINA
    }

    private int distanceCovered = 0;
    private int staminaEyesRemaining = MAX_STAMINA_EYES;
    private boolean bagLoaded = true;
    private boolean haltedAtBrokenBridge = false;
    private boolean deliveredOnce = false;
    private int bellChimeCount = 0;

    public int distanceCovered() { return distanceCovered; }
    public int staminaEyesRemaining() { return staminaEyesRemaining; }
    public boolean bagLoaded() { return bagLoaded; }
    public boolean haltedAtBrokenBridge() { return haltedAtBrokenBridge; }
    public boolean deliveredOnce() { return deliveredOnce; }
    public int bellChimeCount() { return bellChimeCount; }

    public SegmentOutcome advanceSegment(int segmentBlocks, boolean bridgeIntact, boolean cabinetFull) {
        if (segmentBlocks <= 0) {
            throw new IllegalArgumentException("segmentBlocks must be positive");
        }
        if (deliveredOnce) {
            return SegmentOutcome.WAITING_FULL_CABINET;
        }
        if (!bridgeIntact) {
            // Halt firmly on the last intact timber plank facing back toward origin; zero teleport/fade.
            haltedAtBrokenBridge = true;
            return SegmentOutcome.HALTED_BROKEN_BRIDGE;
        }
        if (staminaEyesRemaining <= 0) {
            return SegmentOutcome.OUT_OF_STAMINA;
        }
        haltedAtBrokenBridge = false;
        staminaEyesRemaining = Math.max(0, staminaEyesRemaining - 1);
        distanceCovered = Math.min(TOTAL_DISTANCE, distanceCovered + segmentBlocks);

        if (distanceCovered >= TOTAL_DISTANCE) {
            if (cabinetFull) {
                return SegmentOutcome.WAITING_FULL_CABINET;
            }
            bagLoaded = false;
            deliveredOnce = true;
            bellChimeCount++;
            return SegmentOutcome.DELIVERED_ONCE;
        }
        return SegmentOutcome.ADVANCED;
    }
}
