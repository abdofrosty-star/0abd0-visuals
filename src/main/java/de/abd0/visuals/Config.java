package de.abd0.visuals;

import net.fabricmc.loader.api.FabricLoader;
import java.awt.Color;
import java.io.*;
import java.nio.file.*;
import java.util.Properties;

public class Config {
    public enum Design {
        NEON("Neon", 0xFF00E5, 0x00F0FF, 0x2A0A4A), ICE("Eis", 0xBFEFFF, 0x3FA9FF, 0x7FC8FF),
        FIRE("Feuer", 0xFF3B00, 0xFFC400, 0x5A1200), TOXIC("Toxic", 0x39FF14, 0xB6FF00, 0x0B3D1A),
        GALAXY("Galaxy", 0x8A2BE2, 0xFF69B4, 0x0B0626), BLOOD("Schwarz-Rot", 0xFF1030, 0xFF6070, 0x120004),
        GOLD("Gold", 0xFFD700, 0xFFF3A0, 0x3A2A00);
        public final String label;
        public final int main, second, sky;
        Design(String label, int main, int second, int sky) {
            this.label = label; this.main = main; this.second = second; this.sky = sky;
        }
    }

    public static final String[] COLORS = {"Design", "Rot", "Orange", "Gelb", "Grün", "Türkis", "Blau", "Lila", "Pink", "Weiß", "Schwarz", "Regenbogen"};
    private static final int[] RGB = {0, 0xFF2020, 0xFF8C00, 0xFFE600, 0x30E040, 0x00E5D0, 0x2060FF, 0x9030FF, 0xFF50B0, 0xFFFFFF, 0x101010, 0};
    public static final String[] SIZES = {"Klein", "Normal", "Groß", "Riesig"};
    public static final String[] SPEEDS = {"Langsam", "Normal", "Schnell", "Turbo"};
    public static final String[] BACKGROUNDS = {"Verlauf", "Dunkel", "Sterne", "Schnee", "Matrix", "Wellen", "Blasen", "Gitter", "Regenbogen", "Durchsichtig"};

    public enum Fx {
        SKY("Himmel", true, "Blauer Tag", "Wolkig", "Abendrot", "Nacht", "Galaxie", "Polarlicht", "Morgenrot", "Gewitter", "Regenbogen", "Blutmond"),
        AURA("Aura-Ring", true, "Ring", "Doppelring", "Welle", "Flammen", "Seelenfeuer"),
        CRYSTALS("Kristalle", true, "3 Stück", "5 Stück", "8 Stück", "12 Stück"),
        JUMP("Sprung-Kreis", true, "Funken", "Flammen", "Farbkreis", "Herzen"),
        TRAIL("Spur", false, "Staub", "Flammen", "Herzen", "Funken", "Seelenfeuer", "Noten", "Kirschblüten", "Elektro"),
        HUD("HUD", true, "Balken", "Rahmen", "Nur Text", "Info-Box"),
        HALO("Heiligenschein", false, "Ring", "Krone", "Flammenkranz"),
        WINGS("Flügel", false, "Engel", "Dämon", "Phönix"),
        SPIRAL("Spirale", false, "Doppelt", "Vierfach", "Sechsfach"),
        SNOW("Wetter", false, "Schnee", "Kirschblüten", "Asche"),
        HEARTS("Partikel um dich", false, "Herzen", "Noten", "Glück"),
        STARS("Glitzer", false, "Sterne", "Funken", "Farbstaub");

        public final String label;
        public final String[] styles;
        public boolean on;
        public int style = 0, color = 0, size = 1, speed = 1;
        Fx(String label, boolean on, String... styles) { this.label = label; this.on = on; this.styles = styles; }

        public int rgb(boolean second) {
            if (color == 0) {
                if (this == SKY) return 0xFFFFFF;
                return second ? design.second : design.main;
            }
            if (color == COLORS.length - 1) {
                float hue = (System.currentTimeMillis() % 4000) / 4000f + (second ? 0.15f : 0f);
                return Color.HSBtoRGB(hue, 0.9f, 1f) & 0xFFFFFF;
            }
            return RGB[color];
        }
        public float scale() { return new float[]{0.5f, 0.9f, 1.5f, 2.3f}[size]; }
        public double rate() { return new double[]{0.5, 1, 2, 3.5}[speed]; }
    }

    public static Design design = Design.NEON;
    public static int background = 0;

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("0abd0visuals.properties");
    }

    public static void save() {
        Properties p = new Properties();
        p.setProperty("design", design.name());
        p.setProperty("background", "" + background);
        for (Fx f : Fx.values()) p.setProperty(f.name(), f.on + "," + f.style + "," + f.color + "," + f.size + "," + f.speed);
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
            background = Math.floorMod(Integer.parseInt(p.getProperty("background", "0")), BACKGROUNDS.length);
            for (Fx f : Fx.values()) {
                String[] v = p.getProperty(f.name(), "").split(",");
                if (v.length != 5) continue;
                f.on = Boolean.parseBoolean(v[0]);
                f.style = Math.floorMod(Integer.parseInt(v[1]), f.styles.length);
                f.color = Math.floorMod(Integer.parseInt(v[2]), COLORS.length);
                f.size = Math.floorMod(Integer.parseInt(v[3]), SIZES.length);
                f.speed = Math.floorMod(Integer.parseInt(v[4]), SPEEDS.length);
            }
        } catch (IOException | IllegalArgumentException e) {
            e.printStackTrace();
        }
    }
}
