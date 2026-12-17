package com.rxe.abysshud;
import net.minecraft.client.gui.DrawContext;

/** Ocean palette and cheap rounded shapes (plain fills, no textures, no overlap so translucency stays even). */
final class Theme {
  static final int NAVY = 0xFF0A1A2E, PANEL = 0xFF16405F, TURQ = 0xFF2EC4B6, CYAN = 0xFF5CE1E6,
      WHITE = 0xFFFFFFFF, DIM = 0xFF8FB3C7, OFF = 0xFF2A4258, OCEAN = 0xFF1E6FA8;
  static final int[] PALETTE = {WHITE, CYAN, TURQ, 0xFF4DA3FF, 0xFFFFD166, 0xFFFF7B7B};

  static int alpha(int c, float a) { return ((int) (Math.max(0f, Math.min(1f, a)) * 255) << 24) | (c & 0xFFFFFF); }
  static int mix(int a, int b, float t) {
    int r = 0;
    for (int s = 0; s < 32; s += 8) { int x = (a >>> s) & 255, y = (b >>> s) & 255; r |= ((int) (x + (y - x) * t) & 255) << s; }
    return r;
  }
  static int next(int cur) {
    for (int i = 0; i < PALETTE.length; i++) if (PALETTE[i] == cur) return PALETTE[(i + 1) % PALETTE.length];
    return PALETTE[0];
  }
  static void round(DrawContext c, int x, int y, int w, int h, int col) {
    c.fill(x + 1, y, x + w - 1, y + 1, col);
    c.fill(x, y + 1, x + w, y + h - 1, col);
    c.fill(x + 1, y + h - 1, x + w - 1, y + h, col);
  }
  /** Rounded panel with a thin 1px border. */
  static void panel(DrawContext c, int x, int y, int w, int h, int fill, int border) {
    round(c, x + 1, y + 1, w - 2, h - 2, fill);
    c.fill(x + 2, y, x + w - 2, y + 1, border);
    c.fill(x + 2, y + h - 1, x + w - 2, y + h, border);
    c.fill(x, y + 2, x + 1, y + h - 2, border);
    c.fill(x + w - 1, y + 2, x + w, y + h - 2, border);
  }
}
