package br.com.petrickfaria.stackpack.client;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SortButtonBoundsTest {
    @Test
    void usesExactlyThreeQuartersOfTheOldSizeForDrawingAndClicks() {
        var bounds = SortButtonBounds.above(152, 84, 0, 176, 200, List.of());
        assertEquals(9.75, SortButtonBounds.SIZE);
        assertEquals(160, bounds.x() + SortButtonBounds.SIZE / 2);
        assertEquals(81, bounds.y() + SortButtonBounds.SIZE);
        assertTrue(bounds.contains(bounds.x(), bounds.y()));
        assertTrue(bounds.contains(bounds.x() + 9.74, bounds.y() + 9.74));
        assertFalse(bounds.contains(bounds.x() + 9.75, bounds.y()));
        assertFalse(bounds.contains(bounds.x(), bounds.y() + 9.75));
    }

    @Test
    void avoidsControlsAndScreenEdgesByTheSmallestOffset() {
        var obstacle = new SortButtonBounds.Area(145, 16, 31, 13);
        var centered = SortButtonBounds.above(152, 33, 0, 176, 200, List.of());
        var clear = SortButtonBounds.above(152, 33, 0, 176, 200, List.of(obstacle));
        assertEquals(centered.x(), clear.x());
        assertEquals(centered.y() - 14, clear.y());
        assertNull(SortButtonBounds.above(152, 12, 0, 176, 200, List.of()));
    }
}
