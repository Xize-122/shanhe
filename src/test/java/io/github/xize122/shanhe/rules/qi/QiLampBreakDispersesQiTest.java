package io.github.xize122.shanhe.rules.qi;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class QiLampBreakDispersesQiTest {
    @Test
    void breakingLampDispersesUnfinishedTeachingQiAndBlocksRepeatedExploit() {
        EarthQiColumnRule column = new EarthQiColumnRule();
        QiLampRule lamp = new QiLampRule();
        lamp.startGathering();

        for (long r = 1; r <= 4; r++) {
            column.beginRound(r);
            lamp.stepRound(column.drawNormal(lamp.neededThisRound()), true);
        }
        assertEquals(8, lamp.accumulatedTeachingQi());

        // True block break (onRemove) disperses unfinished qi
        lamp.disperseOnBreak();
        assertEquals(0, lamp.accumulatedTeachingQi());
        assertFalse(lamp.gathering());
        assertFalse(lamp.isReadyToComplete());
        assertEquals(0, lamp.comparatorSignal());

        // Re-placing fresh lamp starts from 0 (drop carries no unfinished qi)
        QiLampRule rePlaced = new QiLampRule();
        assertEquals(0, rePlaced.accumulatedTeachingQi());
        assertEquals(0, rePlaced.tryCompleteInduction().grantedPersonalResidual());
    }
}
