package com.rxe.abysshud;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

/** Entry point: config, HUD layer, keybinds and the pause-menu button. */
public class AbyssHud implements ClientModInitializer {
  @Override public void onInitializeClient() {
    Config.load();
    KeyBinding.Category cat = KeyBinding.Category.create(Identifier.of("abysshud", "main"));
    KeyBinding menu = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.abysshud.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, cat));
    KeyBinding editor = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.abysshud.editor", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_CONTROL, cat));
    KeyLook.register(cat);
    HudElementRegistry.addLast(Identifier.of("abysshud", "hud"), (ctx, tick) -> { KeyLook.update(); Hud.render(ctx, false); });
    ClientTickEvents.END_CLIENT_TICK.register(mc -> {
      while (menu.wasPressed()) mc.setScreen(new ConfigScreen());
      while (editor.wasPressed()) mc.setScreen(new EditorScreen());
    });
    ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
      if (screen instanceof GameMenuScreen)
        Screens.getButtons(screen).add(ButtonWidget.builder(Text.literal("Abyss HUD"), b -> client.setScreen(new ConfigScreen())).dimensions(6, 6, 80, 20).build());
    });
  }
}
