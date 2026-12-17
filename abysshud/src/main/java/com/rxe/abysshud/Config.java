package com.rxe.abysshud;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import net.fabricmc.loader.api.FabricLoader;

/** Persistent settings, saved as config/abysshud.json. */
public class Config {
  public static class Mod {
    public boolean on = true;
    public int x, y, color = Theme.WHITE;
    public float scale = 1f, opacity = 0.55f;
  }
  public Map<String, Mod> mods = new LinkedHashMap<>();
  public boolean animations = true, snap = true, clock24 = true, lowPower = false;
  public int accent = Theme.CYAN, refreshMs = 100;
  public float animSpeed = 0.3f, lookSpeed = 150f;
  public boolean keyLook = true;

  public static Config data = new Config();
  private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
  private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("abysshud.json");

  static boolean anim() { return data.animations && !data.lowPower; }
  static Mod fresh(int i) { Mod m = new Mod(); m.x = 4; m.y = i == 5 ? 108 : 4 + i * 20; return m; }

  static void load() {
    try { if (Files.exists(FILE)) data = GSON.fromJson(Files.readString(FILE), Config.class); }
    catch (Exception e) { System.err.println("AbyssHUD: bad config, using defaults: " + e); }
    if (data == null || data.mods == null) data = new Config();
    for (int i = 0; i < Hud.NAMES.length; i++) data.mods.putIfAbsent(Hud.NAMES[i], fresh(i));
  }
  static void save() {
    try { Files.writeString(FILE, GSON.toJson(data)); } catch (Exception e) { System.err.println("AbyssHUD: save failed: " + e); }
  }
  static void resetAll() { data = new Config(); load(); save(); }
  static void resetMod(int i) { data.mods.put(Hud.NAMES[i], fresh(i)); }
  static void resetLayout() {
    for (int i = 0; i < Hud.NAMES.length; i++) { Mod m = data.mods.get(Hud.NAMES[i]), f = fresh(i); m.x = f.x; m.y = f.y; m.scale = 1f; }
  }
}
