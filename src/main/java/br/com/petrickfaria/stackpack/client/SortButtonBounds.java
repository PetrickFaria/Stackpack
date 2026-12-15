package br.com.petrickfaria.stackpack.client;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

record SortButtonBounds(double x, double y) {
    static final int ORIGINAL_SIZE = 13;
    static final float SCALE = 0.75F;
    static final double SIZE = ORIGINAL_SIZE * SCALE;
    private static final int SEARCH_RADIUS = 18;
    private static final List<Offset> OFFSETS = offsets();

    static SortButtonBounds above(int slotX, int slotY, int left, int right, int height, List<Area> obstacles) {
        double centered = slotX + 8 - SIZE / 2;
        double top = slotY - 1 - 2 - SIZE;
        for (Offset offset : OFFSETS) {
            var bounds = new SortButtonBounds(centered + offset.x, top - offset.up);
            if (bounds.x >= left && bounds.x + SIZE <= right && bounds.y >= 0 && bounds.y + SIZE <= height
                && obstacles.stream().noneMatch(bounds::overlaps)) {
                return bounds;
            }
        }
        return null;
    }

    boolean contains(double mouseX, double mouseY) {
        return mouseX >= x && mouseX < x + SIZE && mouseY >= y && mouseY < y + SIZE;
    }

    private boolean overlaps(Area area) {
        return x < area.x + area.width && x + SIZE > area.x && y < area.y + area.height && y + SIZE > area.y;
    }

    private static List<Offset> offsets() {
        var offsets = new ArrayList<Offset>();
        for (int up = 0; up <= SEARCH_RADIUS; up++) {
            for (int x = -SEARCH_RADIUS; x <= SEARCH_RADIUS; x++) {
                if (x * x + up * up <= SEARCH_RADIUS * SEARCH_RADIUS) {
                    offsets.add(new Offset(x, up));
                }
            }
        }
        offsets.sort(Comparator.comparingInt((Offset offset) -> offset.x * offset.x + offset.up * offset.up)
            .thenComparingInt(offset -> Math.abs(offset.x)).thenComparingInt(Offset::x));
        return List.copyOf(offsets);
    }

    record Area(int x, int y, int width, int height) {}
    private record Offset(int x, int up) {}
}
