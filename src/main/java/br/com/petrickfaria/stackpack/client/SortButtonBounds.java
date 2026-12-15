package br.com.petrickfaria.stackpack.client;

import java.util.ArrayList;
import java.util.List;

record SortButtonBounds(double x, double y) {
    static final int ORIGINAL_SIZE = 13;
    static final float SCALE = 0.75F;
    static final double SIZE = ORIGINAL_SIZE * SCALE;
    private static final int MAX_RISE = 18;

    static SortButtonBounds above(int slotX, int slotY, int left, int right, int height, List<Area> obstacles) {
        double centered = slotX + 8 - SIZE / 2;
        double top = slotY - 1 - 2 - SIZE;
        double rightEdge = right - SIZE;
        double highest = Math.max(0, top - MAX_RISE);
        double lowest = Math.min(top, height - SIZE);
        if (rightEdge < left || lowest < highest) {
            return null;
        }

        var blockers = obstacles.stream().filter(area -> area.width > 0 && area.height > 0
            && area.x < right && area.x + area.width > left && area.y < lowest + SIZE && area.y + area.height > highest).toList();
        var columns = new ArrayList<Double>();
        var rows = new ArrayList<Double>();
        columns.add(Math.max(left, Math.min(centered, rightEdge)));
        rows.add(lowest);
        // A closest free rectangle is either centered or touching the edge of a control or the viewport.
        for (Area area : blockers) {
            addWithin(columns, area.x - SIZE, left, rightEdge);
            addWithin(columns, area.x + area.width, left, rightEdge);
            addWithin(rows, area.y - SIZE, highest, lowest);
            addWithin(rows, area.y + area.height, highest, lowest);
        }

        SortButtonBounds best = null;
        double closest = Double.POSITIVE_INFINITY;
        double sideways = Double.POSITIVE_INFINITY;
        for (double y : rows) {
            for (double x : columns) {
                double dx = Math.abs(x - centered);
                double dy = y - top;
                double distance = dx * dx + dy * dy;
                if (distance > closest || distance == closest && dx >= sideways) {
                    continue;
                }
                var candidate = new SortButtonBounds(x, y);
                if (blockers.stream().noneMatch(candidate::overlaps)) {
                    closest = distance;
                    sideways = dx;
                    best = candidate;
                }
            }
        }
        return best;
    }

    private static void addWithin(List<Double> positions, double position, double min, double max) {
        if (position >= min && position <= max) {
            positions.add(position);
        }
    }

    boolean contains(double mouseX, double mouseY) {
        return mouseX >= x && mouseX < x + SIZE && mouseY >= y && mouseY < y + SIZE;
    }

    private boolean overlaps(Area area) {
        return x < area.x + area.width && x + SIZE > area.x && y < area.y + area.height && y + SIZE > area.y;
    }

    record Area(int x, int y, int width, int height) {}
}
