package com.rxe.abysshud;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import org.lwjgl.glfw.GLFW;

/** Draws all HUD modules. Text is cached and rebuilt every Config.refreshMs, so frames only draw. */
public final class Hud {
  static final String[] NAMES = {"FPS", "CPS", "Ping", "Coordinates", "Clock", "Keystrokes"};
  static final String[] DESC = {"Frames per second", "Clicks per second", "Server latency", "Position and facing", "Real-world time", "WASD, space, mouse"};
  /** Unscaled size of each module as last drawn (used by the editor for hit-testing). */
  static final int[] W = new int[6], H = new int[6];
  private static final String[] cache = new String[6];
  private static final int[] cacheCol = new int[6];
  private static final float[] anim = new float[7];
  private static final boolean[] state = new boolean[7], down = new boolean[2];
  private static final ArrayDeque<Long> LQ = new ArrayDeque<>(), RQ = new ArrayDeque<>();
  private static final DateTimeFormatter F24 = DateTimeFormatter.ofPattern("HH:mm"), F12 = DateTimeFormatter.ofPattern("h:mm a");
  private static final int[][] K = {{22, 0, 20, 20}, {0, 22, 20, 20}, {22, 22, 20, 20}, {44, 22, 20, 20}, {0, 44, 64, 14}, {0, 60, 31, 18}, {33, 60, 31, 18}};
  private static final String[] KL = {"W", "A", "S", "D", "SPACE", "LMB", "RMB"};
  private static long nextRefresh;

  private static int cps(ArrayDeque<Long> q, int i, boolean now, long t) {
    if (now && !down[i]) q.add(t);
    down[i] = now;
    while (!q.isEmpty() && t - q.peek() > 1000) q.poll();
    return q.size();
  }

  public static void render(DrawContext ctx, boolean editing) {
    MinecraftClient mc = MinecraftClient.getInstance();
    if (mc.player == null || (!editing && mc.options.hudHidden)) return;
    long now = System.currentTimeMillis(), win = mc.getWindow().getHandle();
    boolean play = mc.currentScreen == null;
    int l = cps(LQ, 0, play && GLFW.glfwGetMouseButton(win, 0) == 1, now);
    int r = cps(RQ, 1, play && GLFW.glfwGetMouseButton(win, 1) == 1, now);
    boolean refresh = now >= nextRefresh;
    if (refresh) nextRefresh = now + Config.data.refreshMs;
    for (int i = 0; i < NAMES.length; i++) {
      Config.Mod m = Config.data.mods.get(NAMES[i]);
      if (!m.on) { W[i] = 0; continue; }
      var mx = ctx.getMatrices();
      mx.pushMatrix();
      mx.translate(m.x, m.y);
      mx.scale(m.scale, m.scale);
      if (i == 5) keys(ctx, m, mc);
      else {
        if (refresh || cache[i] == null) update(i, mc, l, r);
        pill(ctx, i, m, cache[i], cacheCol[i] == 0 ? m.color : cacheCol[i]);
      }
      mx.popMatrix();
    }
  }

  private static void update(int i, MinecraftClient mc, int l, int r) {
    cacheCol[i] = 0;
    switch (i) {
      case 0 -> cache[i] = mc.getCurrentFps() + " FPS";
      case 1 -> cache[i] = l + " | " + r + " CPS";
      case 2 -> {
        if (mc.isInSingleplayer()) cache[i] = "Local";
        else {
          var h = mc.getNetworkHandler();
          var e = h == null ? null : h.getPlayerListEntry(mc.player.getUuid());
          int p = e == null ? 0 : e.getLatency();
          cache[i] = p + " ms";
          cacheCol[i] = p < 60 ? 0xFF55EE88 : p < 120 ? 0xFFFFD166 : 0xFFFF6B6B;
        }
      }
      case 3 -> cache[i] = "XYZ " + mc.player.getBlockX() + " " + mc.player.getBlockY() + " " + mc.player.getBlockZ()
          + "  " + mc.player.getHorizontalFacing().asString().substring(0, 1).toUpperCase();
      default -> cache[i] = LocalTime.now().format(Config.data.clock24 ? F24 : F12);
    }
  }

  private static void pill(DrawContext ctx, int i, Config.Mod m, String text, int col) {
    var f = MinecraftClient.getInstance().textRenderer;
    int w = f.getWidth(text) + 14;
    W[i] = w; H[i] = 16;
    Theme.panel(ctx, 0, 0, w, 16, Theme.alpha(Theme.NAVY, m.opacity), Theme.alpha(Config.data.accent, m.opacity * 0.6f));
    ctx.fill(3, 4, 4, 12, Config.data.accent);
    ctx.drawTextWithShadow(f, text, 8, 4, col);
  }

  private static void keys(DrawContext ctx, Config.Mod m, MinecraftClient mc) {
    var o = mc.options; var f = mc.textRenderer;
    state[0] = o.forwardKey.isPressed(); state[1] = o.leftKey.isPressed(); state[2] = o.backKey.isPressed();
    state[3] = o.rightKey.isPressed(); state[4] = o.jumpKey.isPressed(); state[5] = down[0]; state[6] = down[1];
    W[5] = 64; H[5] = 78;
    float speed = Config.anim() ? Config.data.animSpeed : 1f;
    for (int k = 0; k < 7; k++) {
      anim[k] += ((state[k] ? 1f : 0f) - anim[k]) * speed;
      int[] g = K[k];
      Theme.panel(ctx, g[0], g[1], g[2], g[3], Theme.mix(Theme.alpha(Theme.NAVY, m.opacity), Theme.alpha(Config.data.accent, 0.9f), anim[k]),
          Theme.alpha(Config.data.accent, m.opacity * 0.6f));
      ctx.drawTextWithShadow(f, KL[k], g[0] + (g[2] - f.getWidth(KL[k])) / 2, g[1] + (g[3] - 8) / 2, Theme.mix(m.color, Theme.NAVY, anim[k]));
    }
  }
}
