package com.rxe.abysshud;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

/** HUD layout editor: drag to move, scroll to resize, R resets the hovered module, chips toggle modules. */
public class EditorScreen extends Screen {
  private int mx, my, hover = -1, drag = -1;
  private float fx, fy;
  private boolean rWas;
  public EditorScreen() { super(Text.literal("Abyss HUD editor")); }

  @Override public void renderBackground(DrawContext ctx, int a, int b, float c) {}

  @Override public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
    mx = mouseX; my = mouseY;
    ctx.fill(0, 0, width, height, 0x55000814);
    Hud.render(ctx, true);
    hover = hit();
    for (int i = 0; i < Hud.NAMES.length; i++) {
      var m = Config.data.mods.get(Hud.NAMES[i]);
      if (!m.on || Hud.W[i] == 0) continue;
      ctx.drawStrokedRectangle(m.x - 1, m.y - 1, (int) (Hud.W[i] * m.scale) + 2, (int) (Hud.H[i] * m.scale) + 2, Theme.alpha(Theme.CYAN, i == hover ? 1f : 0.4f));
    }
    int x = 8;
    for (int i = 0; i < Hud.NAMES.length; i++) {
      int w = textRenderer.getWidth(Hud.NAMES[i]) + 12;
      boolean on = Config.data.mods.get(Hud.NAMES[i]).on;
      Theme.panel(ctx, x, 6, w, 14, on ? Theme.alpha(Theme.TURQ, 0.6f) : Theme.alpha(Theme.NAVY, 0.8f), Theme.alpha(Theme.CYAN, 0.5f));
      ctx.drawTextWithShadow(textRenderer, Hud.NAMES[i], x + 6, 10, on ? Theme.WHITE : Theme.DIM);
      x += w + 4;
    }
    String hint = "Drag: move   Scroll: size   R: reset element   Esc: done";
    int hw = textRenderer.getWidth(hint) + 16;
    Theme.panel(ctx, (width - hw) / 2, height - 44, hw, 16, Theme.alpha(Theme.NAVY, 0.85f), Theme.alpha(Theme.CYAN, 0.5f));
    ctx.drawTextWithShadow(textRenderer, hint, (width - hw) / 2 + 8, height - 40, Theme.WHITE);
    Theme.panel(ctx, width / 2 - 70, height - 24, 68, 16, Theme.alpha(Theme.OCEAN, 0.9f), Theme.alpha(Theme.CYAN, 0.5f));
    ctx.drawTextWithShadow(textRenderer, "Reset layout", width / 2 - 64, height - 20, Theme.WHITE);
    Theme.panel(ctx, width / 2 + 2, height - 24, 68, 16, Theme.alpha(Theme.OCEAN, 0.9f), Theme.alpha(Theme.CYAN, 0.5f));
    ctx.drawTextWithShadow(textRenderer, "Settings", width / 2 + 16, height - 20, Theme.WHITE);
    boolean r = GLFW.glfwGetKey(client.getWindow().getHandle(), GLFW.GLFW_KEY_R) == 1;
    if (r && !rWas && hover >= 0) { Config.resetMod(hover); Config.save(); }
    rWas = r;
  }

  private int hit() {
    for (int i = Hud.NAMES.length - 1; i >= 0; i--) {
      var m = Config.data.mods.get(Hud.NAMES[i]);
      if (m.on && Hud.W[i] > 0 && mx >= m.x && my >= m.y && mx < m.x + Hud.W[i] * m.scale && my < m.y + Hud.H[i] * m.scale) return i;
    }
    return -1;
  }

  @Override public boolean mouseClicked(Click click, boolean doubled) {
    if (click.button() != 0) return false;
    if (my >= 6 && my < 20) {
      int x = 8;
      for (String n : Hud.NAMES) {
        int w = textRenderer.getWidth(n) + 12;
        if (mx >= x && mx < x + w) { var m = Config.data.mods.get(n); m.on = !m.on; Config.save(); return true; }
        x += w + 4;
      }
    }
    if (my >= height - 24 && my < height - 8) {
      if (mx >= width / 2 - 70 && mx < width / 2 - 2) { Config.resetLayout(); Config.save(); return true; }
      if (mx >= width / 2 + 2 && mx < width / 2 + 70) { client.setScreen(new ConfigScreen()); return true; }
    }
    drag = hover;
    if (drag >= 0) { var m = Config.data.mods.get(Hud.NAMES[drag]); fx = m.x; fy = m.y; }
    return drag >= 0;
  }

  @Override public boolean mouseDragged(Click click, double dx, double dy) {
    if (drag < 0) return false;
    var m = Config.data.mods.get(Hud.NAMES[drag]);
    fx += (float) dx; fy += (float) dy;
    int w = (int) (Hud.W[drag] * m.scale), h = (int) (Hud.H[drag] * m.scale);
    int nx = (int) fx, ny = (int) fy;
    if (Config.data.snap) {
      if (nx < 8) nx = 0;
      if (ny < 8) ny = 0;
      if (nx + w > width - 8) nx = width - w;
      if (ny + h > height - 8) ny = height - h;
    }
    m.x = Math.max(0, Math.min(nx, width - w));
    m.y = Math.max(0, Math.min(ny, height - h));
    return true;
  }

  @Override public boolean mouseReleased(Click click) {
    if (drag >= 0) { drag = -1; Config.save(); return true; }
    return false;
  }

  @Override public boolean mouseScrolled(double x, double y, double h, double v) {
    if (hover >= 0) { var m = Config.data.mods.get(Hud.NAMES[hover]); m.scale = Math.max(0.5f, Math.min(2f, m.scale + (float) v * 0.1f)); }
    return true;
  }

  @Override public void removed() { Config.save(); }
  @Override public boolean shouldPause() { return false; }
}
