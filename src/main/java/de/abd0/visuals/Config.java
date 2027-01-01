package de.abd0.visuals;

import net.fabricmc.loader.api.FabricLoader;
import java.awt.Color;
import java.io.*;
import java.nio.file.*;
import java.util.Properties;

public class Config {
    public enum Design {
        D0("Neon", 0xFF00E5, 0x00F0FF, 0x2A0A4A),
        D1("Eis", 0xBFEFFF, 0x3FA9FF, 0x7FC8FF),
        D2("Feuer", 0xFF3B00, 0xFFC400, 0x5A1200),
        D3("Toxic", 0x39FF14, 0xB6FF00, 0x0B3D1A),
        D4("Galaxy", 0x8A2BE2, 0xFF69B4, 0x0B0626),
        D5("Schwarz-Rot", 0xFF1030, 0xFF6070, 0x120004),
        D6("Gold", 0xFFD700, 0xFFF3A0, 0x3A2A00),
        D7("Ozean", 0x0070FF, 0x00E0C0, 0x001838),
        D8("Sakura", 0xFF80B0, 0xFFD0E0, 0x4A1830),
        D9("Wald", 0x30A040, 0xB0E060, 0x08200C),
        D10("Lava", 0xFF5000, 0xFF9000, 0x300800),
        D11("Mitternacht", 0x3040A0, 0x8090FF, 0x050818),
        D12("Smaragd", 0x00C878, 0x80FFD0, 0x003020),
        D13("Amethyst", 0xA050E0, 0xE0B0FF, 0x200838),
        D14("Redstone", 0xE00000, 0xFF5050, 0x200000),
        D15("Diamant", 0x30E0E0, 0xC0FFFF, 0x083038),
        D16("Kupfer", 0xD07040, 0xFFB080, 0x301808),
        D17("Mono", 0xC0C0C0, 0xFFFFFF, 0x181818),
        D18("Candy", 0xFF50A0, 0x50D0FF, 0x301040),
        D19("Sonne", 0xFF9000, 0xFFE000, 0x402000);
        public final String label;
        public final int main, second, sky;
        Design(String label, int main, int second, int sky) {
            this.label = label; this.main = main; this.second = second; this.sky = sky;
        }
    }

    public static final String[] COLORS = {"Original", "Rot", "Orange", "Gelb", "Grün", "Türkis", "Blau", "Lila", "Pink", "Weiß", "Schwarz", "Regenbogen"};
    private static final int[] RGB = {0xFFFFFF, 0xFF2020, 0xFF8C00, 0xFFE600, 0x30E040, 0x00E5D0, 0x2060FF, 0x9030FF, 0xFF50B0, 0xFFFFFF, 0x101010, 0};
    public static final String[] SIZES = {"Klein", "Normal", "Groß", "Riesig"};
    public static final String[] SPEEDS = {"Langsam", "Normal", "Schnell", "Turbo"};

    public enum Fx {
        SKY("Himmel", true, "Blauer Tag", "Wolkig", "Abendrot", "Nacht", "Galaxie", "Polarlicht", "Morgenrot", "Gewitter", "Regenbogen", "Blutmond", "Rosa Himmel", "Smaragd", "Goldstunde", "Meeresabend", "Violette Nacht", "Blaue Stunde", "Roter Nebel", "Grüner Nebel", "Rosa Polarlicht", "Wüste"),
        WEATHER("Wetter", false, "Schnee,0,flake,FFFFFF", "Schneesturm,2,flake,E8F4FF", "Regen,1,drop,7FB0FF", "Starkregen,1,drop,4A7DE0", "Kirschblüten,0,petal,FFB0D0", "Asche,0,ash,B8B8B8", "Herbstlaub,2,leaf,E0801F", "Grüne Blätter,2,leaf,4FBF3F", "Glühwürmchen,3,dot,D8FF50", "Seifenblasen,3,bubble,BFE8FF", "Herzregen,0,heart,FF4060", "Sternschnuppen,1,star,FFF0A0", "Goldregen,0,coin,FFD030", "Diamantregen,0,gem,50E8F0", "Federn,0,feather,FFFFFF", "Glutfunken,3,spark,FF7020", "Musikregen,0,note,70FF90", "Konfetti,0,ash,RAINBOW", "Nebel,2,smoke,D0D8E0", "Blutregen,1,drop,C01018"),
        AURA("Aura", true, "Ring,0,dot,FF30D0", "Doppelring,1,dot,30E8FF", "Welle,2,dot,8A5CFF", "Flammen,0,flame,FF8A20", "Seelenfeuer,0,flame,30D8F0", "Flammenwelle,2,flame,FF5010", "Helix,3,dot,50FF90", "Feuerhelix,3,flame,FFB020", "Säule,4,spark,FFF0A0", "Kugel,5,dot,60A0FF", "Sternkugel,5,star,FFE860", "Puls,6,ring,FF4080", "Aufstieg,7,spark,80FFFF", "Herzring,0,heart,FF3060", "Sternring,1,star,FFD040", "Frost,2,flake,C0EEFF", "Galaxie,8,star,B070FF", "Schatten,7,smoke,402060", "Noten,2,note,60FF80", "Blütenkreis,8,petal,FFA8D0"),
        TRAIL("Spur", false, "Staub,0,dot,FF30D0", "Flammen,1,flame,FF8A20", "Seelenfeuer,1,flame,30D8F0", "Herzen,2,heart,FF3860", "Funken,1,spark,FFFFFF", "Noten,2,note,60FF80", "Kirschblüten,1,petal,FFB0D0", "Elektro,1,bolt,60D0FF", "Regenbogen,0,dot,RAINBOW", "Doppellinie,3,dot,30E8FF", "Helix,4,dot,B070FF", "Sterne,1,star,FFE860", "Schnee,1,flake,FFFFFF", "Rauch,2,smoke,909090", "Blasen,2,bubble,BFE8FF", "Münzen,1,coin,FFD030", "Diamanten,1,gem,50E8F0", "Federn,1,feather,FFFFFF", "Laub,1,leaf,E0801F", "Feuerhelix,4,flame,FF6010"),
        JUMP("Sprung", true, "Ring,0,dot,FFFFFF", "Flammenring,0,flame,FF8A20", "Herzring,0,heart,FF3860", "Sternring,0,star,FFE860", "Kugel,1,spark,80FFFF", "Feuerkugel,1,flame,FF5010", "Fontäne,2,drop,60A0FF", "Goldfontäne,2,coin,FFD030", "Säule,3,dot,B070FF", "Seelensäule,3,flame,30D8F0", "Spirale,4,star,FF60D0", "Blütenwirbel,4,petal,FFB0D0", "Doppelring,7,dot,30E8FF", "Frostring,7,flake,D0F0FF", "Implosion,8,spark,FF40FF", "Herzform,9,heart,FF2050", "Konfetti,2,ash,RAINBOW", "Schockwelle,0,ring,A0E0FF", "Blätter,1,leaf,50D040", "Musik,2,note,60FF80"),
        KILL("Kill-Effekt", true, "Blitz,6,bolt,A0D8FF", "Feuerwerk,1,star,RAINBOW", "Seele,3,smoke,A0F0FF", "Herzen,9,heart,FF3070", "Totenkopf,3,skull,E0E0E0", "Blutmond,1,dot,E01020", "Eisexplosion,1,flake,C0EEFF", "Flammentornado,4,flame,FF7010", "Galaxie,4,star,A060FF", "Kirschblüten,1,petal,FFB0D0", "Münzregen,5,coin,FFD030", "Diamantregen,5,gem,50E8F0", "Schockwelle,7,ring,60D0FF", "Konfetti,2,ash,RAINBOW", "Schwarzes Loch,8,dot,7030C0", "Seelenfeuer,4,flame,30D8F0", "Schädelring,0,skull,A0FFB0", "Gewitter,6,spark,FFF080", "Federsturm,5,feather,FFFFFF", "Kreuz,6,cross,FFE8A0"),
        COSMETIC("Kosmetik", false, "Heiligenschein,0,dot,FFE860", "Flammenkranz,0,flame,FF8A20", "Sternenkranz,0,star,FFF0A0", "Krone,1,gem,FFD030", "Eiskrone,1,gem,A0E8FF", "Engelsflügel,2,feather,FFFFFF", "Dämonenflügel,3,dot,B01030", "Phönixflügel,2,flame,FF7010", "Seelenflügel,2,flame,30D8F0", "Schmetterling,4,dot,RAINBOW", "Feenflügel,4,spark,C0FFE0", "Kristalle,5,gem,30E8FF", "Herzorbit,5,heart,FF3860", "Sternorbit,5,star,FFE860", "Teufelshörner,6,dot,E01020", "Umhang,7,dot,8020C0", "Regenbogenumhang,7,dot,RAINBOW", "Schwanz,8,dot,FF9030", "Katzenohren,9,dot,FF90C0", "Blumenkranz,0,petal,FF80B0"),
        PARTICLES("Partikel", false, "Herzen,0,heart,FF3860", "Noten,0,note,60FF80", "Sterne,0,star,FFE860", "Funkeln,0,spark,FFFFFF", "Blasen,2,bubble,BFE8FF", "Glühwürmchen,4,dot,D8FF50", "Spirale,1,dot,FF30D0", "Vierfachspirale,5,dot,30E8FF", "Feuerspirale,1,flame,FF8A20", "Seelenwirbel,5,flame,30D8F0", "Blüten,0,petal,FFB0D0", "Diamanten,0,gem,50E8F0", "Münzfontäne,3,coin,FFD030", "Wasserfontäne,3,drop,60A0FF", "Lavafontäne,3,flame,FF5010", "Rauch,2,smoke,A0A0A0", "Blitze,4,bolt,90D8FF", "Federn,0,feather,FFFFFF", "Schädel,4,skull,D0D0D0", "Konfetti,3,ash,RAINBOW"),
        HUD("Anzeige", true, "Balken Kompakt", "Rahmen Kompakt", "Text Kompakt", "Box Kompakt", "Regenbogen Kompakt", "Balken FPS", "Rahmen FPS", "Text FPS", "Box FPS", "Regenbogen FPS", "Balken Info", "Rahmen Info", "Text Info", "Box Info", "Regenbogen Info", "Balken Koordinaten", "Rahmen Koordinaten", "Text Koordinaten", "Box Koordinaten", "Regenbogen Koordinaten");

        public final String label;
        private final String[] specs;
        public boolean on;
        public int style = 0, color = 0, size = 1, speed = 1;
        Fx(String label, boolean on, String... specs) { this.label = label; this.on = on; this.specs = specs; }

        public int count() { return specs.length; }
        public String name(int i) { return specs[i].split(",")[0]; }
        public int motion(int i) { return Integer.parseInt(specs[i].split(",")[1]); }
        public String sprite(int i) { return specs[i].split(",")[2]; }

        /** Farbe von Stil i; seed verteilt die Regenbogenfarben. */
        public int rgb(int i, double seed) {
            if (color > 0 && color < COLORS.length - 1) return RGB[color];
            String own = specs[i].contains(",") ? specs[i].split(",")[3] : "FFFFFF";
            if (color == COLORS.length - 1 || own.equals("RAINBOW")) {
                float hue = (float) (((System.currentTimeMillis() % 4000) / 4000.0 + seed * 0.07) % 1);
                return Color.HSBtoRGB(hue, 0.85f, 1f) & 0xFFFFFF;
            }
            return Integer.parseInt(own, 16);
        }
        public float scale() { return new float[]{0.6f, 1f, 1.5f, 2.2f}[size]; }
        public double rate() { return new double[]{0.5, 1, 1.8, 3}[speed]; }
    }

    public static final String[] BACKGROUNDS = {"Ebene", "Nacht", "Sonnenuntergang", "Schneeland", "Wüste", "Nether", "End", "Strand", "Kirschhain", "Dschungel",
            "Pilzland", "Höhle", "Berge", "Mesa", "Polarnacht", "Herbstwald", "Zauberwald", "Regentag", "Goldmeer", "Mondsee"};
    public static Design design = Design.D0;
    public static int background = 0;

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("0abd0visuals2.properties");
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
            design = Design.valueOf(p.getProperty("design", "D0"));
            background = Math.floorMod(Integer.parseInt(p.getProperty("background", "0")), BACKGROUNDS.length);
            for (Fx f : Fx.values()) {
                String[] v = p.getProperty(f.name(), "").split(",");
                if (v.length != 5) continue;
                f.on = Boolean.parseBoolean(v[0]);
                f.style = Math.floorMod(Integer.parseInt(v[1]), f.count());
                f.color = Math.floorMod(Integer.parseInt(v[2]), COLORS.length);
                f.size = Math.floorMod(Integer.parseInt(v[3]), SIZES.length);
                f.speed = Math.floorMod(Integer.parseInt(v[4]), SPEEDS.length);
            }
        } catch (IOException | IllegalArgumentException e) {
            e.printStackTrace();
        }
    }
}
