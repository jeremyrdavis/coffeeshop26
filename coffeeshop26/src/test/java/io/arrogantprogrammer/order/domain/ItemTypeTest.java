package io.arrogantprogrammer.order.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * Unit tests for the ItemType enum.
 */
class ItemTypeTest {

    @Test
    void testItemTypeEnumValuesExist() {
        // Verify both item type values exist
        ItemType[] types = ItemType.values();
        assertEquals(2, types.length, "ItemType enum should have exactly 2 values");

        // Verify each specific value exists and can be retrieved
        assertNotNull(ItemType.valueOf("DRINK"), "DRINK type should exist");
        assertNotNull(ItemType.valueOf("PASTRY"), "PASTRY type should exist");
    }

    @Test
    void testItemTypeEnumOrder() {
        // Verify the ordinal order of enum values
        assertEquals(0, ItemType.DRINK.ordinal(), "DRINK should be first");
        assertEquals(1, ItemType.PASTRY.ordinal(), "PASTRY should be second");
    }
}
