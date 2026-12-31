package dev.nova.visuals;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class NovaConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("nova-visuals.json");
    private static NovaConfig INSTANCE = new NovaConfig();

    public boolean hudEnabled = true;
    public boolean showFps = true;
    public boolean hitParticles = true;
    public boolean targetHud = false;
    public boolean playerTrails = false;
    public boolean jumpCircles = false;
    public boolean lowFire = true;
    public boolean keystrokes = false;
    public boolean armorHud = true;
    public boolean totemCounter = true;
    public double particleSize = 1.0;
    public double hudScale = 1.0;
    public String accent = "Purple";

    public static NovaConfig get() { return INSTANCE; }

    public static void load() {
        try {
            if (Files.exists(FILE)) {
                NovaConfig loaded = GSON.fromJson(Files.readString(FILE), NovaConfig.class);
                if (loaded != null) INSTANCE = loaded;
            } else {
                save();
            }
        } catch (Exception ignored) {
            INSTANCE = new NovaConfig();
        }
    }

    public static void save() {
        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, GSON.toJson(INSTANCE));
        } catch (IOException e) {
            System.err.println("[Nova Visuals] Could not save config: " + e.getMessage());
        }
    }
}
