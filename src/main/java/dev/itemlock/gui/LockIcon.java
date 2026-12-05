package dev.itemlock.gui;

import net.minecraft.client.gui.DrawContext;

/** Kleines Pixel-Schloss oben links im Slot. Die Item-Anzahl (unten rechts) bleibt frei. */
public final class LockIcon {
    private static final int OUTLINE = 0xFF1A1205;
    private static final int SHACKLE = 0xFFD8DDE3;
    private static final int BODY = 0xFFFFC93C;
    private static final int SHINE = 0xFFFFE9A3;

    private LockIcon() {
    }

    /** Zeichnet das 7x8 Pixel große Symbol mit der linken oberen Ecke bei (x, y). */
    public static void draw(DrawContext context, int x, int y) {
        // Bügel
        context.fill(x + 1, y, x + 6, y + 4, OUTLINE);
        context.fill(x + 2, y + 1, x + 5, y + 2, SHACKLE);
        context.fill(x + 2, y + 2, x + 3, y + 4, SHACKLE);
        context.fill(x + 4, y + 2, x + 5, y + 4, SHACKLE);
        // Körper
        context.fill(x, y + 3, x + 7, y + 8, OUTLINE);
        context.fill(x + 1, y + 4, x + 6, y + 7, BODY);
        context.fill(x + 1, y + 4, x + 6, y + 5, SHINE);
        // Schlüsselloch
        context.fill(x + 3, y + 5, x + 4, y + 7, OUTLINE);
    }
}
