package dev.itemlock.core;

/** Rechenlogik für eine scrollbare Liste oder ein Raster mit gleich großen Zellen. */
public record ScrollArea(int x, int y, int columns, int rows, int cellWidth, int cellHeight) {
    public int width() {
        return columns * cellWidth;
    }

    public int height() {
        return rows * cellHeight;
    }

    public boolean contains(double px, double py) {
        return px >= x && px < x + width() && py >= y && py < y + height();
    }

    public int maxScroll(int entries) {
        int totalRows = (entries + columns - 1) / columns;
        return Math.max(0, totalRows - rows);
    }

    public int clamp(int scroll, int entries) {
        return Math.max(0, Math.min(scroll, maxScroll(entries)));
    }

    /** Index des Eintrags unter dem Punkt, oder -1. */
    public int indexAt(double px, double py, int scroll, int entries) {
        if (!contains(px, py)) {
            return -1;
        }
        int column = (int) ((px - x) / cellWidth);
        int row = (int) ((py - y) / cellHeight) + scroll;
        int index = row * columns + column;
        return index < entries ? index : -1;
    }
}
