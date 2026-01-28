package io.arrogantprogrammer.menu.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * Unit tests for the Size enum.
 */
class SizeTest {

    @Test
    void testSizeEnumValuesExist() {
        // Verify all three size values exist
        Size[] sizes = Size.values();
        assertEquals(3, sizes.length, "Size enum should have exactly 3 values");

        // Verify each specific value exists and can be retrieved
        assertNotNull(Size.valueOf("SMALL"), "SMALL size should exist");
        assertNotNull(Size.valueOf("MEDIUM"), "MEDIUM size should exist");
        assertNotNull(Size.valueOf("LARGE"), "LARGE size should exist");
    }

    @Test
    void testSizeEnumOrder() {
        // Verify the ordinal order of enum values
        assertEquals(0, Size.SMALL.ordinal(), "SMALL should be first");
        assertEquals(1, Size.MEDIUM.ordinal(), "MEDIUM should be second");
        assertEquals(2, Size.LARGE.ordinal(), "LARGE should be third");
    }
}
