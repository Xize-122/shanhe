package io.github.xize122.shanhe.rules;

import io.github.xize122.shanhe.api.ShanheConstants;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BootstrapSmokeTest {
    @Test
    void modIdMatchesContract() {
        assertEquals("shanhe", ShanheConstants.MOD_ID);
    }
}
