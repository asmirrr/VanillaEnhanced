package com.vanillaenhanced;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import org.junit.jupiter.api.Test;

class ScoutCompassDirectionsTest {
    @Test
    void reportsAllEightHorizontalDirections() {
        assertEquals("north", ScoutCompassDirections.horizontal(0, -10));
        assertEquals("north_east", ScoutCompassDirections.horizontal(10, -10));
        assertEquals("east", ScoutCompassDirections.horizontal(10, 0));
        assertEquals("south_east", ScoutCompassDirections.horizontal(10, 10));
        assertEquals("south", ScoutCompassDirections.horizontal(0, 10));
        assertEquals("south_west", ScoutCompassDirections.horizontal(-10, 10));
        assertEquals("west", ScoutCompassDirections.horizontal(-10, 0));
        assertEquals("north_west", ScoutCompassDirections.horizontal(-10, -10));
    }

    @Test
    void reportsNearbyOnlyForSmallHorizontalOffsets() {
        assertEquals("here", ScoutCompassDirections.horizontal(0, 0));
        assertEquals("here", ScoutCompassDirections.horizontal(0.49, 0));
        assertEquals("east", ScoutCompassDirections.horizontal(0.5, 0));
    }

    @Test
    void reportsVerticalDirectionAtThreeBlocksAndBeyond() {
        assertNull(ScoutCompassDirections.vertical(0));
        assertNull(ScoutCompassDirections.vertical(2.99));
        assertNull(ScoutCompassDirections.vertical(-2.99));
        assertEquals("above", ScoutCompassDirections.vertical(3));
        assertEquals("below", ScoutCompassDirections.vertical(-3));
    }
}
