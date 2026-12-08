package com.makrondx.ui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public final class Style {
    public static final int CYAN = 0xFF00E5FF, PURPLE = 0xFFB026FF, DARK = 0xC80B0B14;

    public static void frame(DrawContext c, int x, int y, int w, int h, int color) {
        c.fill(x, y, x + w, y + 1, color);
        c.fill(x, y + h - 1, x + w, y + h, color);
        c.fill(x, y, x + 1, y + h, color);
        c.fill(x + w - 1, y, x + w, y + h, color);
    }

    private static int mix(float t) {
        int r = (int) (0xB0 * t), g = (int) (0xE5 + (0x26 - 0xE5) * t);
        return 0xFF000000 | (r << 16) | (g << 8) | 0xFF;
    }

    /** percent below 0 draws a moving (unknown progress) bar. */
    public static void progress(DrawContext c, int sw, int sh, int percent, String title) {
        var font = MinecraftClient.getInstance().textRenderer;
        int w = Math.min(260, sw - 40), h = 12, x = (sw - w) / 2, y = sh / 2;
        long time = System.currentTimeMillis();

        c.drawCenteredTextWithShadow(font, title, sw / 2, y - 18, 0xFFFFFFFF);
        c.fill(x - 3, y - 3, x + w + 3, y + h + 3, DARK);
        frame(c, x - 3, y - 3, w + 6, h + 6, CYAN);

        int from = 0, to = w * Math.max(0, Math.min(100, percent)) / 100;
        if (percent < 0) {
            from = (int) (time / 5 % (w + 70)) - 70;
            to = Math.min(w, from + 70);
            from = Math.max(0, from);
        }
        for (int i = from; i < to; i++) {
            boolean shine = (i - time / 20) % 30 == 0;
            c.fill(x + i, y, x + i + 1, y + h, shine ? 0xFFFFFFFF : mix(i / (float) w));
        }
        if (percent >= 0)
            c.drawCenteredTextWithShadow(font, Math.min(100, percent) + "%", sw / 2, y + h + 10, CYAN);
    }
}
