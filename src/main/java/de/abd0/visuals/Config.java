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
        GALAXY("Galaxy", 0x8A2BE2, 0xFF69B4, 0x0B0626);

        public final String label;
        public final int main, second, sky;
        Design(String label, int main, int second, int sky) {
            this.label = label; this.main = main; this.second = second; this.sky = sky;
        }
    }

    public static Design design = Design.NEON;
    public static boolean sky = true, aura = true, crystals = true, jump = true, trail = false, hud = true;

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("0abd0visuals.properties");
    }

    public static void save() {
        Properties p = new Properties();
        p.setProperty("design", design.name());
        p.setProperty("sky", "" + sky);
        p.setProperty("aura", "" + aura);
        p.setProperty("crystals", "" + crystals);
        p.setProperty("jump", "" + jump);
        p.setProperty("trail", "" + trail);
        p.setProperty("hud", "" + hud);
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
            design = Design.valueOf(p.getProperty("design", "NEON"));
        } catch (IOException | IllegalArgumentException e) {
            e.printStackTrace();
        }
        sky = Boolean.parseBoolean(p.getProperty("sky", "true"));
        aura = Boolean.parseBoolean(p.getProperty("aura", "true"));
        crystals = Boolean.parseBoolean(p.getProperty("crystals", "true"));
        jump = Boolean.parseBoolean(p.getProperty("jump", "true"));
        trail = Boolean.parseBoolean(p.getProperty("trail", "false"));
        hud = Boolean.parseBoolean(p.getProperty("hud", "true"));
    }
}
