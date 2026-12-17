package com.rxe.abysshud;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleSupplier;
import java.util.function.IntSupplier;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

/** Settings menu: category sidebar, search, toggles, sliders and colour swatches. */
public class ConfigScreen extends Screen {
  private static final String[] CATS = {"General", "Appearance", "HUD Modules", "Animations", "Performance"};

  /** kind: 0 toggle, 1 slider, 2 colour, 3 section header. */
  private static class Row {
    String label; int kind; float anim, y, h = 22;
    BooleanSupplier on; Runnable act; DoubleSupplier val; DoubleConsumer put; double min, max; IntSupplier col;
  }
  private static Row row(int kind, String label) { Row r = new Row(); r.kind = kind; r.label = label; if (kind == 3) r.h = 18; return r; }
  private static Row head(String l) { return row(3, l); }
  private static Row toggle(String l, BooleanSupplier g, Runnable flip) { Row r = row(0, l); r.on = g; r.act = flip; r.anim = g.getAsBoolean() ? 1 : 0; return r; }
  private static Row color(String l, IntSupplier g, Runnable cycle) { Row r = row(2, l); r.col = g; r.act = cycle; return r; }
  private static Row slider(String l, double min, double max, DoubleSupplier g, DoubleConsumer s) {
    Row r = row(1, l); r.min = min; r.max = max; r.val = g; r.put = s; return r;
  }

  private final List<Row> rows = new ArrayList<>();
  private TextFieldWidget search;
  private Row dragging;
  private String query = "";
  private int cat, mx, my, wx, wy, ww, wh;
  private float scroll, total;

  public ConfigScreen() { super(Text.literal("Abyss HUD")); }

  @Override protected void init() {
    ww = Math.min(width - 20, 460); wh = Math.min(height - 20, 270);
    wx = (width - ww) / 2; wy = (height - wh) / 2;
    search = new TextFieldWidget(textRenderer, wx + ww - 128, wy + 11, 112, 12, Text.literal("Search"));
    search.setDrawsBackground(false);
    search.setPlaceholder(Text.literal("Search settings..."));
    search.setChangedListener(s -> { query = s.trim().toLowerCase(); scroll = 0; rebuild(); });
    addDrawableChild(search);
    rebuild();
  }

  private void build(int c, List<Row> out) {
    switch (c) {
      case 0 -> {
        out.add(head("Interface"));
        out.add(toggle("Snap HUD to screen edges", () -> Config.data.snap, () -> Config.data.snap = !Config.data.snap));
        out.add(toggle("24-hour clock", () -> Config.data.clock24, () -> Config.data.clock24 = !Config.data.clock24));
        out.add(head("Keyboard look  -  arrow keys turn the camera"));
        out.add(toggle("Enable keyboard look", () -> Config.data.keyLook, () -> Config.data.keyLook = !Config.data.keyLook));
        out.add(slider("Turn speed (deg/sec)", 30, 400, () -> Config.data.lookSpeed, v -> Config.data.lookSpeed = (float) v));
      }
      case 1 -> {
        out.add(head("Theme"));
        out.add(color("Accent color", () -> Config.data.accent, () -> Config.data.accent = Theme.next(Config.data.accent)));
      }
      case 2 -> {
        for (int i = 0; i < Hud.NAMES.length; i++) {
          String n = Hud.NAMES[i];
          out.add(head(n + "  -  " + Hud.DESC[i]));
          out.add(toggle("Enabled", () -> Config.data.mods.get(n).on, () -> Config.data.mods.get(n).on = !Config.data.mods.get(n).on));
          out.add(color("Color", () -> Config.data.mods.get(n).color, () -> Config.data.mods.get(n).color = Theme.next(Config.data.mods.get(n).color)));
          out.add(slider("Background opacity", 0, 1, () -> Config.data.mods.get(n).opacity, v -> Config.data.mods.get(n).opacity = (float) v));
          out.add(slider("Scale", 0.5, 2, () -> Config.data.mods.get(n).scale, v -> Config.data.mods.get(n).scale = (float) v));
        }
      }
      case 3 -> {
        out.add(head("Motion"));
        out.add(toggle("Smooth animations", () -> Config.data.animations, () -> Config.data.animations = !Config.data.animations));
        out.add(slider("Animation speed", 0.1, 0.6, () -> Config.data.animSpeed, v -> Config.data.animSpeed = (float) v));
      }
      default -> {
        out.add(head("Low-end PC"));
        out.add(toggle("Low-power mode (no animations or gradients)", () -> Config.data.lowPower, () -> Config.data.lowPower = !Config.data.lowPower));
        out.add(slider("Text refresh interval (ms)", 0, 500, () -> Config.data.refreshMs, v -> Config.data.refreshMs = (int) v));
      }
    }
  }

  private void rebuild() {
    rows.clear();
    if (query.isEmpty()) { build(cat, rows); return; }
    List<Row> all = new ArrayList<>();
    for (int c = 0; c < CATS.length; c++) build(c, all);
    Row head = null; boolean added = false;
    for (Row r : all) {
      if (r.kind == 3) { head = r; added = false; continue; }
      if (((head == null ? "" : head.label) + " " + r.label).toLowerCase().contains(query)) {
        if (!added && head != null) { rows.add(head); added = true; }
        rows.add(r);
      }
    }
  }

  @Override public void renderBackground(DrawContext ctx, int a, int b, float c) {}

  @Override public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
    mx = mouseX; my = mouseY;
    int acc = Config.data.accent;
    ctx.fill(0, 0, width, height, 0x80000814);
    Theme.panel(ctx, wx, wy, ww, wh, 0xF00B1E33, Theme.alpha(acc, 0.45f));
    if (!Config.data.lowPower) ctx.fillGradient(wx + 2, wy + 2, wx + ww - 2, wy + wh - 2, 0x200E4A6B, 0x40020810);
    ctx.fill(wx + 1, wy + 1, wx + 112, wy + wh - 1, 0x40000000);
    ctx.drawTextWithShadow(textRenderer, "ABYSS", wx + 12, wy + 12, Theme.WHITE);
    ctx.drawTextWithShadow(textRenderer, "HUD", wx + 12 + textRenderer.getWidth("ABYSS "), wy + 12, acc);
    for (int i = 0; i < CATS.length; i++) {
      int y = wy + 34 + i * 20;
      boolean on = i == cat && query.isEmpty();
      if (on) { Theme.round(ctx, wx + 8, y, 98, 18, Theme.alpha(acc, 0.18f)); ctx.fill(wx + 8, y + 3, wx + 10, y + 15, acc); }
      ctx.drawTextWithShadow(textRenderer, CATS[i], wx + 16, y + 5, on ? Theme.WHITE : Theme.DIM);
    }
    Theme.panel(ctx, wx + 8, wy + wh - 48, 98, 18, Theme.alpha(Theme.OCEAN, 0.95f), Theme.alpha(acc, 0.6f));
    ctx.drawTextWithShadow(textRenderer, "Edit HUD layout", wx + 18, wy + wh - 43, Theme.WHITE);
    ctx.drawTextWithShadow(textRenderer, "Reset all settings", wx + 16, wy + wh - 22, Theme.DIM);
    Theme.panel(ctx, wx + ww - 134, wy + 8, 124, 18, Theme.alpha(Theme.NAVY, 0.9f), Theme.alpha(acc, 0.35f));
    ctx.drawTextWithShadow(textRenderer, query.isEmpty() ? CATS[cat].toUpperCase() : "SEARCH", wx + 122, wy + 13, Theme.WHITE);
    super.render(ctx, mx, my, delta);

    int top = wy + 34, bot = wy + wh - 8, rx = wx + 118, rw = ww - 126;
    total = 0;
    for (Row r : rows) total += r.h;
    scroll = Math.max(0, Math.min(scroll, total - (bot - top)));
    float speed = Config.anim() ? Config.data.animSpeed : 1f;
    ctx.enableScissor(rx, top, rx + rw, bot);
    float y = top - scroll;
    for (Row r : rows) {
      r.y = y;
      if (y + r.h > top && y < bot) drawRow(ctx, r, rx, (int) y, rw, speed, acc);
      y += r.h;
    }
    ctx.disableScissor();
  }

  private void drawRow(DrawContext ctx, Row r, int rx, int y, int rw, float speed, int acc) {
    if (r.kind == 3) {
      ctx.drawTextWithShadow(textRenderer, r.label.toUpperCase(), rx + 4, y + 8, Theme.DIM);
      return;
    }
    boolean hot = mx >= rx && mx < rx + rw && my >= y && my < y + 20;
    Theme.round(ctx, rx, y, rw, 20, Theme.alpha(Theme.PANEL, hot ? 0.9f : 0.5f));
    ctx.drawTextWithShadow(textRenderer, r.label, rx + 10, y + 6, Theme.WHITE);
    int right = rx + rw - 12;
    switch (r.kind) {
      case 0 -> {
        r.anim += ((r.on.getAsBoolean() ? 1f : 0f) - r.anim) * speed;
        Theme.round(ctx, right - 28, y + 4, 28, 12, Theme.mix(Theme.OFF, Theme.TURQ, r.anim));
        Theme.round(ctx, right - 27 + (int) (r.anim * 16), y + 5, 10, 10, Theme.WHITE);
      }
      case 1 -> {
        double v = r.val.getAsDouble();
        float t = (float) ((v - r.min) / (r.max - r.min));
        int tx = right - 128;
        ctx.fill(tx, y + 9, tx + 100, y + 11, Theme.OFF);
        ctx.fill(tx, y + 9, tx + (int) (t * 100), y + 11, acc);
        Theme.round(ctx, tx + (int) (t * 100) - 3, y + 6, 7, 8, Theme.WHITE);
        ctx.drawTextWithShadow(textRenderer, String.valueOf(Math.round(v * 100) / 100.0), right - 22, y + 6, Theme.DIM);
      }
      default -> Theme.panel(ctx, right - 18, y + 4, 18, 12, r.col.getAsInt(), Theme.WHITE);
    }
  }

  @Override public boolean mouseClicked(Click click, boolean doubled) {
    if (super.mouseClicked(click, doubled)) return true;
    if (click.button() != 0) return false;
    if (mx >= wx + 8 && mx < wx + 106) {
      for (int i = 0; i < CATS.length; i++) {
        int y = wy + 34 + i * 20;
        if (my >= y && my < y + 18) { cat = i; scroll = 0; search.setText(""); query = ""; rebuild(); return true; }
      }
      if (my >= wy + wh - 48 && my < wy + wh - 30) { client.setScreen(new EditorScreen()); return true; }
      if (my >= wy + wh - 26 && my < wy + wh - 10) { Config.resetAll(); rebuild(); return true; }
    }
    int top = wy + 34, bot = wy + wh - 8, rx = wx + 118, rw = ww - 126;
    if (mx < rx || mx >= rx + rw || my < top || my >= bot) return false;
    for (Row r : rows) {
      if (r.kind == 3 || my < r.y || my >= r.y + 20) continue;
      if (r.kind == 1) { dragging = r; setFromMouse(r); } else { r.act.run(); Config.save(); }
      return true;
    }
    return false;
  }

  private void setFromMouse(Row r) {
    int tx = wx + 118 + ww - 126 - 12 - 128;
    float t = Math.max(0f, Math.min(1f, (mx - tx) / 100f));
    r.put.accept(r.min + t * (r.max - r.min));
  }

  @Override public boolean mouseDragged(Click click, double dx, double dy) {
    if (dragging == null) return super.mouseDragged(click, dx, dy);
    setFromMouse(dragging);
    return true;
  }

  @Override public boolean mouseReleased(Click click) {
    if (dragging == null) return super.mouseReleased(click);
    dragging = null; Config.save();
    return true;
  }

  @Override public boolean mouseScrolled(double x, double y, double h, double v) {
    scroll -= (float) v * 18;
    return true;
  }

  @Override public void removed() { Config.save(); }
  @Override public boolean shouldPause() { return false; }
}
