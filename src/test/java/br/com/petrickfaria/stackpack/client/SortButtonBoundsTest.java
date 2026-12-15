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

    @Test
    void findsTheNearestFreeSpaceInAFullHeightStorageScreen() {
        var title = new SortButtonBounds.Area(8, 6, 58, 9);
        var ipnControls = new SortButtonBounds.Area(102, 4, 43, 11);
        var storageControls = new SortButtonBounds.Area(146, 3, 28, 12);
        var clear = SortButtonBounds.above(158, 18, 0, 180, 240, List.of(title, ipnControls, storageControls));
        assertEquals(102 - SortButtonBounds.SIZE, clear.x());
        assertEquals(5.25, clear.y());
    }

    @Test
    void canUseTheSpaceBesideASaturatedHeaderAboveTheIngredientPanel() {
        var title = new SortButtonBounds.Area(8, 4, 96, 11);
        var controls = new SortButtonBounds.Area(105, 4, 72, 12);
        var settingsTab = new SortButtonBounds.Area(180, 4, 21, 22);
        var ingredients = new SortButtonBounds.Area(195, 28, 70, 200);
        var obstacles = List.of(title, controls, settingsTab, ingredients);
        assertNull(SortButtonBounds.above(158, 18, 0, 180, 240, obstacles));
        var clear = SortButtonBounds.above(158, 18, 0, 275, 240, obstacles);
        assertEquals(201, clear.x());
        assertEquals(5.25, clear.y());
    }
}
