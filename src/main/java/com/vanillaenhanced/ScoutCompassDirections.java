package com.vanillaenhanced;

/** Converts world-space offsets into translation-key suffixes for the compass. */
final class ScoutCompassDirections {
    private static final double NEARBY_HORIZONTAL_DISTANCE_SQUARED = 0.25;
    private static final double VERTICAL_THRESHOLD = 3.0;
    private static final String[] HORIZONTAL_DIRECTIONS = {
            "south", "south_west", "west", "north_west", "north", "north_east", "east", "south_east"
    };

    static String horizontal(double dx, double dz) {
        if (dx * dx + dz * dz < NEARBY_HORIZONTAL_DISTANCE_SQUARED) {
            return "here";
        }
        int index = Math.floorMod((int) Math.round(Math.atan2(-dx, dz) / (Math.PI / 4)),
                HORIZONTAL_DIRECTIONS.length);
        return HORIZONTAL_DIRECTIONS[index];
    }

    /** Returns null when the target is roughly at the player's height. */
    static String vertical(double dy) {
        if (dy >= VERTICAL_THRESHOLD) return "above";
        if (dy <= -VERTICAL_THRESHOLD) return "below";
        return null;
    }

    private ScoutCompassDirections() {}
}
