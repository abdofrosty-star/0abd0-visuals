package de.abd0.visuals;

import de.abd0.visuals.Config.Fx;

/** Formen aller Effekte. Dieselbe Rechnung wird im Spiel und in der Vorschau benutzt. */
public class Effects {
    /** x = rechts, y = oben, z = vorne (Bloecke). */
    public interface Sink {
        void put(String sprite, double x, double y, double z, double size, int color);
    }

    private static final double TAU = Math.PI * 2;

    private static double rnd(int i, int k) {
        double v = Math.sin(i * 127.1 + k * 311.7) * 43758.5453;
        return v - Math.floor(v);
    }

    private static double frac(double v) {
        return v - Math.floor(v);
    }

    private static void put(Sink out, Fx f, int style, int i, double x, double y, double z, double size) {
        String sprite = f.sprite(style);
        double now = (System.currentTimeMillis() % 3600000L) / 1000.0, k = 1 + 0.15 * Math.sin(now * 5 + i);
        if (sprite.equals("flame") || sprite.equals("spark") || sprite.equals("bolt")) {
            k = 0.75 + 0.5 * rnd(i + (int) (now * 14), 21);
            y += 0.04 * Math.sin(now * 17 + i * 2);
        } else if (sprite.equals("star") || sprite.equals("gem") || sprite.equals("dot")) {
            k = 0.8 + 0.5 * Math.pow(Math.abs(Math.sin(now * 3 + i * 1.7)), 3);
        } else if (sprite.equals("heart")) {
            k = 1 + 0.3 * Math.pow(Math.abs(Math.sin(now * 4 + i * 0.4)), 6);
        }
        out.put(sprite, x, y, z, size * k * f.scale(), f.rgb(style, i));
    }

    /** Dauerhafte Effekte um den Spieler. */
    public static void around(Fx f, int style, double seconds, Sink out) {
        int m = f.motion(style);
        double t = seconds * f.rate();
        if (f == Fx.AURA) {
            for (int i = 0; i < 28; i++) {
                double u = i / 28.0, a = u * TAU + t * 1.4, r = 1.1, y = 0.15;
                if (m == 1) { y = i % 2 == 0 ? 0.15 : 1.1; r = i % 2 == 0 ? 1.1 : 0.8; }
                if (m == 2) y = 0.6 + Math.sin(a * 3 + t * 2) * 0.4;
                if (m == 3) { y = frac(u + t * 0.25) * 2.2; a = y * 4 + (i % 2) * Math.PI + t * 2; r = 0.8; }
                if (m == 4) { y = frac(rnd(i, 1) + t * 0.5) * 2.5; a = rnd(i, 2) * TAU; r = 0.9; }
                if (m == 5) { y = 1 + (u * 2 - 1); r = Math.sqrt(Math.max(0, 1 - Math.pow(u * 2 - 1, 2))) * 1.2; a = i * 2.4 + t; }
                if (m == 6) r = 0.4 + frac(t * 0.6) * 1.4;
                if (m == 7) { y = frac(rnd(i, 3) + t * 0.35) * 2.4; r = 0.5 + rnd(i, 4) * 0.7; a = rnd(i, 5) * TAU; }
                if (m == 8) { r = 0.5 + u * 1.2; a = (i % 3) * TAU / 3 + u * 4 + t * 1.5; y = 0.3; }
                r *= 1 + 0.08 * Math.sin(t * 3);
                put(out, f, style, i, Math.cos(a) * r, y, Math.sin(a) * r, 0.22);
                for (int g = 1; g <= 3; g++) {
                    put(out, f, style, i, Math.cos(a - g * 0.07) * r, y - g * 0.02, Math.sin(a - g * 0.07) * r, 0.2 - g * 0.045);
                }
                if (i % 3 == 0) {
                    double life = frac(t * 0.7 + rnd(i, 12));
                    put(out, f, style, i, Math.cos(a) * r, y + life * 1.3, Math.sin(a) * r, 0.14 * (1 - life));
                }
            }
        } else if (f == Fx.PARTICLES) {
            for (int i = 0; i < 18; i++) {
                double life = frac(rnd(i, 1) + t * 0.3), a = rnd(i, 2) * TAU, r = 0.5 + rnd(i, 3) * 1.3;
                double x = Math.cos(a) * r, y = rnd(i, 4) * 2.4 + life * 0.4, z = Math.sin(a) * r, s = 0.22 * Math.sin(life * Math.PI);
                if (m == 1 || m == 5) {
                    int arms = m == 1 ? 2 : 4;
                    y = frac(i / 18.0 + t * 0.3) * 2.3;
                    a = y * 3 + (i % arms) * TAU / arms + t * 2;
                    x = Math.cos(a); z = Math.sin(a); s = 0.2;
                }
                if (m == 2) y = life * 2.8;
                if (m == 3) { x = Math.cos(a) * life * 1.2; z = Math.sin(a) * life * 1.2; y = 2.2 + 2.4 * life - 4 * life * life; s = 0.18; }
                if (m == 4) {
                    x += Math.sin(t * 1.3 + i) * 0.4; y = 0.4 + rnd(i, 4) * 2 + Math.sin(t + i * 2) * 0.3; z += Math.cos(t + i) * 0.4;
                    s = 0.1 + 0.12 * Math.abs(Math.sin(t * 2 + i));
                }
                put(out, f, style, i, x, y, z, s * 1.15);
                put(out, f, style, i, x - 0.06 * Math.sin(t * 2 + i), y - 0.1, z - 0.06 * Math.cos(t * 2 + i), s * 0.6);
            }
        } else if (f == Fx.COSMETIC) {
            cosmetic(style, m, t, out);
        }
    }

    private static void cosmetic(int style, int m, double t, Sink out) {
        Fx f = Fx.COSMETIC;
        if (m == 0 || m == 1) {
            for (int i = 0; i < 16; i++) {
                double a = i / 16.0 * TAU + t * 1.6, bob = Math.sin(t * 2) * 0.06;
                if (i % 4 == 0) {
                    double life = frac(t + i / 16.0);
                    put(out, f, style, i, Math.cos(a) * 0.38, 2.15 + bob - life * 0.5, Math.sin(a) * 0.38, 0.09 * (1 - life));
                }
                put(out, f, style, i, Math.cos(a) * 0.38, 2.15 + bob + (m == 1 && i % 2 == 0 ? 0.18 : 0), Math.sin(a) * 0.38, 0.13);
            }
        } else if (m >= 2 && m <= 4) {
            double flap = Math.sin(t * 5) * 0.6;
            for (int side = -1; side <= 1; side += 2) {
                for (int i = 1; i <= 11; i++) {
                    for (int k = 0; k < 4; k++) {
                        double out1 = i * 0.11, up = 1.25 + Math.sin(i * 0.27) * 0.75 - k * 0.17;
                        if (m == 3) up = 1.35 + Math.sin(i * 0.3) * 0.65 - k * (i % 4 == 0 ? 0.24 : 0.1);
                        if (m == 4) up = 1.15 + Math.sin(i * 0.28) * (k - 1.5) * 0.55;
                        double lift = Math.sin(t * 5 - i * 0.25) * 0.035 * i;
                        put(out, f, style, i + k, side * (0.15 + out1), up + lift, -0.3 - out1 * (0.25 + flap), 0.17);
                        if (k == 3 && i % 3 == 0) {
                            double life = frac(t * 0.8 + rnd(i, 13));
                            put(out, f, style, i, side * (0.15 + out1), up + lift - life, -0.35 - out1 * 0.25, 0.1 * (1 - life));
                        }
                    }
                }
            }
        } else if (m == 5) {
            for (int i = 0; i < 6; i++) {
                double a = i / 6.0 * TAU + t * 1.6;
                put(out, f, style, i, Math.cos(a) * 1.3, 1.2 + Math.sin(t * 2 + i) * 0.25, Math.sin(a) * 1.3, 0.35);
            }
        } else if (m == 6 || m == 9) {
            for (int side = -1; side <= 1; side += 2) {
                for (int i = 0; i < 5; i++) {
                    double x = m == 6 ? 0.2 + i * 0.05 : 0.15 + i * 0.05;
                    double y = m == 6 ? 1.95 + i * 0.09 : 1.95 + (2 - Math.abs(i - 2)) * 0.1;
                    put(out, f, style, i, side * x, y, 0, m == 6 ? 0.15 - i * 0.015 : 0.12);
                }
            }
        } else if (m == 7) {
            for (int i = 0; i < 9; i++) {
                for (int k = -3; k <= 3; k++) {
                    double wave = Math.sin(t * 3 - i * 0.5) * 0.04 * i;
                    put(out, f, style, i, k * 0.09, 1.4 - i * 0.14, -0.28 - i * 0.05 - wave, 0.15);
                }
            }
        } else {
            for (int i = 0; i < 12; i++) {
                put(out, f, style, i, Math.sin(t * 3 - i * 0.4) * i * 0.035, 0.75 + i * i * 0.005, -0.25 - i * 0.09, 0.17);
            }
        }
    }

    /** Wetter: faellt von weit oben. ox/oz = Spielerposition, damit es in der Welt stehen bleibt. */
    public static void weather(int style, double seconds, double ox, double oz, double radius, double height, int count, Sink out) {
        Fx f = Fx.WEATHER;
        int m = f.motion(style);
        double t = seconds * f.rate();
        double fall = m == 1 ? 12 : m == 3 ? -0.7 : 2.2;
        for (int i = 0; i < count; i++) {
            double drift = m == 2 ? t * 2.5 : Math.sin(t + i) * (m == 1 ? 0 : 0.4);
            double x = frac(rnd(i, 1) + (drift - ox) / (radius * 2)) * radius * 2 - radius;
            double z = frac(rnd(i, 2) - oz / (radius * 2)) * radius * 2 - radius;
            double y = frac(rnd(i, 3) - t * fall / height) * height - 1;
            if (m == 3) { x += Math.sin(t * 0.8 + i) * 0.6; y += Math.sin(t + i * 3) * 0.3; }
            if (m == 0 || m == 2) x += Math.sin(t * 0.6 + y * 0.5) * 0.7;
            if (m == 1 && y < 0.4) {
                for (int side = -1; side <= 1; side += 2) put(out, f, style, i, x + side * (0.4 - y) * 0.3, 0.15, z, 0.1);
            }
            double size = f.sprite(style).equals("smoke") ? 1.4 : m == 1 ? 0.45 : 0.18;
            put(out, f, style, i, x, y, z, size);
        }
    }

    /** Einmalige Effekte (Sprung, Kill), p von 0 bis 1. */
    public static void burst(Fx f, int style, double p, Sink out) {
        double first = 1 - Math.pow(1 - p, 3);
        wave(f, style, first, 1, out);
        if (p > 0.18) wave(f, style, 1 - Math.pow(1 - (p - 0.18) / 0.82, 3), 0.65, out);
        if (p < 0.2) put(out, f, style, 0, 0, 1, 0, (f == Fx.KILL ? 3.5 : 1.6) * Math.sin(p / 0.2 * Math.PI));
        for (int i = 0; i < 20; i++) {
            double a = rnd(i, 14) * TAU, speed = 0.6 + rnd(i, 15) * 1.8;
            double y = 0.5 + p * (2 + rnd(i, 16) * 3) - p * p * 4;
            put(out, f, style, i, Math.cos(a) * speed * p, Math.max(0.05, y), Math.sin(a) * speed * p, 0.14 * (1 - p));
        }
    }

    private static void wave(Fx f, int style, double p, double strength, Sink out) {
        int m = f.motion(style);
        double big = f == Fx.KILL ? 1.6 : 1;
        double fade = 1 - p * p;
        for (int i = 0; i < 40; i++) {
            double a = i / 40.0 * TAU, q = rnd(i, 7), x, y, z;
            double r = p * 2;
            x = Math.cos(a) * r; z = Math.sin(a) * r; y = 0.15;
            if (m == 1) { double v = rnd(i, 8) * 2 - 1, h = Math.sqrt(1 - v * v); x *= h; z *= h; y = 1 + v * r; }
            if (m == 2) { x *= q * 0.8; z *= q * 0.8; y = p * (3 + q * 2) - p * p * 4; }
            if (m == 3) { x = Math.cos(a * 5) * 0.35; z = Math.sin(a * 5) * 0.35; y = p * 3 + q * 1.2; }
            if (m == 4) { double w = i * 0.35 + p * 8; r = 0.2 + i / 40.0; x = Math.cos(w) * r; z = Math.sin(w) * r; y = i / 40.0 * 3 * Math.min(1, p * 2); }
            if (m == 5) { x = (q - 0.5) * 3; z = (rnd(i, 9) - 0.5) * 3; y = 3.5 - frac(p + rnd(i, 10) * 0.3) * 3.5; }
            if (m == 6) { y = i / 40.0 * 6; x = (rnd(i / 3, 11) - 0.5) * 0.7; z = 0; if (i % 5 == 0) x += Math.cos(a * 9) * p; }
            if (m == 7) { r = p * (i % 2 == 0 ? 2.6 : 1.4); x = Math.cos(a) * r; z = Math.sin(a) * r; y = i % 2 == 0 ? 0.15 : 1; }
            if (m == 8) { r = (1 - p) * 2.5; x = Math.cos(a + p * 5) * r; z = Math.sin(a + p * 5) * r; y = 1 + Math.sin(a * 3) * r * 0.3; }
            if (m == 9) {
                x = Math.pow(Math.sin(a), 3) * 1.2 * (0.4 + p);
                y = 1.3 + (13 * Math.cos(a) - 5 * Math.cos(2 * a) - 2 * Math.cos(3 * a) - Math.cos(4 * a)) / 14.0 * (0.4 + p);
                z = 0;
            }
            put(out, f, style, i, x * big, y, z * big, (m == 6 ? 0.45 : 0.28) * fade * big * strength);
        }
    }

    /** Ein Punkt der Spur; p = Alter von 0 bis 1. */
    public static void trail(int style, int i, double p, Sink out) {
        Fx f = Fx.TRAIL;
        int m = f.motion(style);
        double x = 0, y = 0.35, z = 0, s = 0.25 * (1 - p);
        if (m == 1) { x = (rnd(i, 1) - 0.5) * 0.6; y = 0.15 + rnd(i, 2) * 0.9; z = (rnd(i, 3) - 0.5) * 0.6; }
        if (m == 2) { x = (rnd(i, 1) - 0.5) * 0.4; y = 0.4 + p * 1.4; }
        if (m == 3) put(out, f, style, i, 0, 1.2, 0, s);
        if (m == 4) { x = Math.cos(i * 0.7) * 0.45; y = 0.8 + Math.sin(i * 0.7) * 0.45; }
        x += Math.sin(p * 9 + i) * 0.12 * p;
        y += Math.sin(p * 6 + i * 2) * 0.15;
        put(out, f, style, i, x, y, z, s * 1.2);
        put(out, f, style, i, x + (rnd(i, 17) - 0.5) * p, y + p * 0.5 * rnd(i, 18), z + (rnd(i, 19) - 0.5) * p, s * 0.5);
    }
}
