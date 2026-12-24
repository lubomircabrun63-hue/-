package handtweaks;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public class Config {
    public static class Hand {
        public float x, y, z, rotX, rotY, rotZ;
        public float scale = 1f;
    }

    public enum Anim { VANILLA, SMOOTH, SWIPE, DOWN, PUSH, SPIN, BLOCK }

    public Hand main = new Hand();
    public Hand off = new Hand();
    public Anim anim = Anim.SMOOTH;
    public float duration = 6f;   // длительность удара в тиках (ваниль = 6)
    public float strength = 1f;

    public static Config INSTANCE = new Config();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("handtweaks.json");
    }

    public static void load() {
        try {
            if (Files.exists(file())) {
                Config c = GSON.fromJson(Files.readString(file()), Config.class);
                if (c != null && c.main != null && c.off != null && c.anim != null) INSTANCE = c;
            }
        } catch (Exception e) {
            System.err.println("[HandTweaks] load failed: " + e);
        }
    }

    public static void save() {
        try {
            Files.writeString(file(), GSON.toJson(INSTANCE));
        } catch (Exception e) {
            System.err.println("[HandTweaks] save failed: " + e);
        }
    }
}
