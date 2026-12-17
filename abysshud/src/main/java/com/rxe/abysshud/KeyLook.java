package com.rxe.abysshud;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

/** KeyLook: turn the camera with the keyboard (arrow keys by default, rebindable). Frame-rate independent. */
final class KeyLook {
  private static KeyBinding up, down, left, right;
  private static long last;

  static void register(KeyBinding.Category cat) {
    up = key("up", GLFW.GLFW_KEY_UP, cat);
    down = key("down", GLFW.GLFW_KEY_DOWN, cat);
    left = key("left", GLFW.GLFW_KEY_LEFT, cat);
    right = key("right", GLFW.GLFW_KEY_RIGHT, cat);
  }

  private static KeyBinding key(String name, int code, KeyBinding.Category cat) {
    return KeyBindingHelper.registerKeyBinding(new KeyBinding("key.abysshud.look_" + name, InputUtil.Type.KEYSYM, code, cat));
  }

  /** Called once per rendered frame. */
  static void update() {
    long now = System.nanoTime();
    float dt = Math.min(0.1f, (now - last) / 1e9f);
    last = now;
    MinecraftClient mc = MinecraftClient.getInstance();
    if (!Config.data.keyLook || mc.player == null || mc.currentScreen != null) return;
    int h = (right.isPressed() ? 1 : 0) - (left.isPressed() ? 1 : 0);
    int v = (down.isPressed() ? 1 : 0) - (up.isPressed() ? 1 : 0);
    if (h == 0 && v == 0) return;
    double step = Config.data.lookSpeed * dt / 0.15; // changeLookDirection scales input by 0.15 degrees
    mc.player.changeLookDirection(h * step, v * step);
  }
}
