package io.github.xize122.shanhe.rules.profession;

import java.util.List;

public final class StarlightObservatoryRule {
    public static final int MAX_HOPS = 3;
    public static final int MAX_HOP_DISTANCE = 16;
    public static final int REQUIRED_SKY_LIGHT = 15;

    private StarlightObservatoryRule() {}

    public record HopSegment(int distance, boolean opaqueBlocked) {}

    public record BeamResult(boolean reached, int finalStrength, int hopsUsed) {}

    public static boolean isValidCondition(int skyLight, boolean isNight) {
        return skyLight == REQUIRED_SKY_LIGHT && isNight;
    }

    public static BeamResult traceLensBeam(int initialStrength, List<HopSegment> segments) {
        if (initialStrength <= 0 || segments == null || segments.isEmpty()) {
            return new BeamResult(false, 0, 0);
        }
        int strength = initialStrength;
        int hops = 0;
        for (HopSegment segment : segments) {
            hops++;
            if (hops > MAX_HOPS) {
                return new BeamResult(false, 0, hops - 1);
            }
            if (segment.opaqueBlocked() || segment.distance() <= 0 || segment.distance() > MAX_HOP_DISTANCE) {
                return new BeamResult(false, 0, hops);
            }
            int loss = (int) Math.floor(strength * 0.10);
            strength = Math.max(0, strength - loss);
            if (strength == 0) {
                return new BeamResult(false, 0, hops);
            }
        }
        return new BeamResult(true, strength, hops);
    }

    public static int observeTick(int skyLight, boolean isNight, int incomingBeamStrength) {
        if (!isValidCondition(skyLight, isNight) || incomingBeamStrength <= 0) {
            return 0;
        }
        return incomingBeamStrength;
    }
}
