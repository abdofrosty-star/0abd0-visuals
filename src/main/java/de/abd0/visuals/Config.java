package de.abd0.visuals;

import net.fabricmc.loader.api.FabricLoader;
import java.io.*;
import java.nio.file.*;
import java.util.Properties;

public class Config {
    public enum Design {
        NEON("Neon", 0xFF00E5, 0x00F0FF, 0x2A0A4A),
        ICE("Eis", 0xBFEFFF, 0x3FA9FF, 0x7FC8FF),
        FIRE("Feuer", 0xFF3B00, 0xFFC400, 0x5A1200),
        TOXIC("Toxic", 0x39FF14, 0xB6FF00, 0x0B3D1A),
        GALAXY("Galaxy", 0x8A2BE2, 0xFF69B4, 0x0B0626),
        BLOOD("Schwarz-Rot", 0xFF1030, 0xFF6070, 0x120004),
        GOLD("Gold", 0xFFD700, 0xFFF3A0, 0x3A2A00);

        public final String label;
        public final int main, second, sky;
        Design(String label, int main, int second, int sky) {
            this.label = label; this.main = main; this.second = second; this.sky = sky;
        }
    }

    public enum Fx {
        SKY("Himmel", true), AURA("Aura-Ring", true), CRYSTALS("Kristalle", true),
        JUMP("Sprung-Kreis", true), TRAIL("Spur", false), HUD("HUD", true),
        HALO("Heiligenschein", false), WINGS("Flügel", false), SPIRAL("Spirale", false),
        SNOW("Schnee", false), HEARTS("Herzen", false), STARS("Glitzer", false);

        public final String label;
        public boolean on;
        Fx(String label, boolean on) { this.label = label; this.on = on; }
    }

    public enum Background {
        DARK("Dunkel"), GRADIENT("Farbverlauf"), STARS("Sterne"), CLEAR("Durchsichtig");

        public final String label;
        Background(String label) { this.label = label; }
    }

    public static Design design = Design.NEON;
    public static Background background = Background.GRADIENT;

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("0abd0visuals.properties");
    }

    public static void save() {
        Properties p = new Properties();
        p.setProperty("design", design.name());
        p.setProperty("background", background.name());
        for (Fx f : Fx.values()) p.setProperty(f.name(), "" + f.on);
        try (Writer w = Files.newBufferedWriter(file())) {
            p.store(w, null);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void load() {
        if (!Files.exists(file())) return;
        Properties p = new Properties();
        try (Reader r = Files.newBufferedReader(file())) {
            p.load(r);
            design = Design.valueOf(p.getProperty("design", design.name()));
            background = Background.valueOf(p.getProperty("background", background.name()));
        } catch (IOException | IllegalArgumentException e) {
            e.printStackTrace();
        }
        for (Fx f : Fx.values()) f.on = Boolean.parseBoolean(p.getProperty(f.name(), "" + f.on));
    }
}
