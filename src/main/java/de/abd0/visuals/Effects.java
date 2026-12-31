package de.abd0.visuals;

import de.abd0.visuals.Config.Fx;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;

/** Nur Partikel auf dem eigenen Bildschirm, kein Eingriff ins Spielgeschehen. */
public class Effects {
    private static int age;
    private static boolean wasOnGround = true;
    private static MinecraftClient mc;

    public static void tick(MinecraftClient client) {
        mc = client;
        ClientPlayerEntity p = mc.player;
        if (p == null || mc.world == null || mc.isPaused()) return;
        age++;
        double x = p.getX(), y = p.getY(), z = p.getZ();

        if (Fx.AURA.on && age % 2 == 0) {
            double t = age * 0.05 * Fx.AURA.rate();
            for (int i = 0; i < 24; i++) {
                double a = Math.PI * 2 * i / 24 + t;
                double h = Fx.AURA.style == 2 ? 0.5 + Math.sin(a * 3 + t * 3) * 0.4 : 0.1;
                if (Fx.AURA.style < 3) dust(Fx.AURA, i % 2 == 0, x + Math.cos(a) * 1.2, y + h, z + Math.sin(a) * 1.2);
                else if (i % 2 == 0) accent(Fx.AURA, Fx.AURA.style == 3 ? ParticleTypes.FLAME : ParticleTypes.SOUL_FIRE_FLAME,
                        x + Math.cos(a) * 1.2, y + 0.1, z + Math.sin(a) * 1.2);
                if (Fx.AURA.style == 1) dust(Fx.AURA, true, x + Math.cos(a) * 0.8, y + 1, z + Math.sin(a) * 0.8);
            }
        }
        if (Fx.CRYSTALS.on && age % 2 == 0) {
            int n = new int[]{3, 5, 8, 12}[Fx.CRYSTALS.style];
            double s = 0.12 * Fx.CRYSTALS.scale();
            for (int c = 0; c < n; c++) {
                double a = age * 0.08 * Fx.CRYSTALS.rate() + Math.PI * 2 * c / n;
                double cx = x + Math.cos(a) * 1.5, cz = z + Math.sin(a) * 1.5;
                double cy = y + 1.2 + Math.sin(age * 0.1 + c) * 0.25;
                dust(Fx.CRYSTALS, true, cx, cy + s * 2.5, cz);
                dust(Fx.CRYSTALS, true, cx, cy - s * 2.5, cz);
                dust(Fx.CRYSTALS, false, cx + s, cy, cz);
                dust(Fx.CRYSTALS, false, cx - s, cy, cz);
                dust(Fx.CRYSTALS, false, cx, cy, cz + s);
                dust(Fx.CRYSTALS, false, cx, cy, cz - s);
            }
        }
        boolean onGround = p.isOnGround();
        if (Fx.JUMP.on && wasOnGround && !onGround && p.getVelocity().y > 0) {
            double v = 0.1 * Fx.JUMP.rate();
            for (int i = 0; i < 40; i++) {
                double a = Math.PI * 2 * i / 40, cos = Math.cos(a), sin = Math.sin(a);
                if (Fx.JUMP.style == 3) {
                    if (i % 4 == 0) accent(Fx.JUMP, ParticleTypes.HEART, x + cos, y + 0.3, z + sin);
                } else if (Fx.JUMP.style == 2) {
                    dust(Fx.JUMP, i % 2 == 0, x + cos, y + 0.05, z + sin);
                } else {
                    mc.world.addParticleClient(Fx.JUMP.style == 0 ? ParticleTypes.END_ROD : ParticleTypes.FLAME,
                            x, y + 0.05, z, cos * v, 0, sin * v);
                }
            }
        }
        wasOnGround = onGround;
        if (Fx.TRAIL.on && p.getVelocity().horizontalLengthSquared() > 0.005) {
            switch (Fx.TRAIL.style) {
                case 0 -> { dust(Fx.TRAIL, false, x, y + 0.3, z); dust(Fx.TRAIL, true, x, y + 0.6, z); }
                case 1 -> accent(Fx.TRAIL, ParticleTypes.FLAME, x, y + 0.2, z);
                case 2 -> { if (age % 4 == 0) accent(Fx.TRAIL, ParticleTypes.HEART, x, y + 0.5, z); }
                case 3 -> accent(Fx.TRAIL, ParticleTypes.END_ROD, x, y + 0.3, z);
                case 4 -> accent(Fx.TRAIL, ParticleTypes.SOUL_FIRE_FLAME, x, y + 0.2, z);
                case 6 -> around(ParticleTypes.CHERRY_LEAVES, x, y + 0.5, z, 0.8);
                case 7 -> around(ParticleTypes.ELECTRIC_SPARK, x, y + 0.5, z, 0.8);
                default -> { if (age % 3 == 0) spawn(ParticleTypes.NOTE, x, y + 0.8, z); }
            }
        }
        if (Fx.HALO.on && age % 2 == 0) {
            for (int i = 0; i < 16; i++) {
                double a = Math.PI * 2 * i / 16 + age * 0.03 * Fx.HALO.rate();
                double h = Fx.HALO.style == 1 && i % 2 == 0 ? 2.45 : 2.25;
                if (Fx.HALO.style == 2) accent(Fx.HALO, ParticleTypes.SMALL_FLAME, x + Math.cos(a) * 0.4, y + h, z + Math.sin(a) * 0.4);
                else dust(Fx.HALO, true, x + Math.cos(a) * 0.4, y + h, z + Math.sin(a) * 0.4);
            }
        }
        if (Fx.WINGS.on && age % 3 == 0) {
            double r = Math.toRadians(p.getYaw()), k = 0.08 + 0.04 * Fx.WINGS.scale();
            double sx = Math.cos(r), sz = Math.sin(r);
            double bx = Math.sin(r) * 0.35, bz = -Math.cos(r) * 0.35;
            double flap = Math.sin(age * 0.15 * Fx.WINGS.rate()) * 0.03;
            for (int i = 1; i <= 10; i++) {
                double out = i * k;
                double up = 1.1 + Math.sin(i * 0.3) * 0.6 + flap * i;
                double down = Fx.WINGS.style == 0 ? 0.05 * i : (i % 3) * 0.2;
                for (int side = -1; side <= 1; side += 2) {
                    double px = x + bx + sx * out * side, pz = z + bz + sz * out * side;
                    dust(Fx.WINGS, false, px, y + up, pz);
                    dust(Fx.WINGS, true, px, y + up - down, pz);
                    if (Fx.WINGS.style == 2 && i > 7) spawn(ParticleTypes.SMALL_FLAME, px, y + up - down - 0.1, pz);
                }
            }
        }
        if (Fx.SPIRAL.on) {
            int arms = 2 + Fx.SPIRAL.style * 2;
            double h = (age * Fx.SPIRAL.rate() % 40) * 0.05;
            for (int i = 0; i < arms; i++) {
                double a = age * 0.3 * Fx.SPIRAL.rate() + Math.PI * 2 * i / arms;
                dust(Fx.SPIRAL, i % 2 == 0, x + Math.cos(a), y + h, z + Math.sin(a));
            }
        }
        if (Fx.SNOW.on) {
            ParticleEffect e = switch (Fx.SNOW.style) {
                case 0 -> ParticleTypes.SNOWFLAKE;
                case 1 -> ParticleTypes.CHERRY_LEAVES;
                default -> ParticleTypes.WHITE_ASH;
            };
            for (int i = 0; i < Fx.SNOW.rate() * 3; i++) around(e, x, y + 3, z, 10);
        }
        if (Fx.HEARTS.on && age % Math.max(1, (int) (10 / Fx.HEARTS.rate())) == 0) {
            ParticleEffect e = switch (Fx.HEARTS.style) {
                case 0 -> ParticleTypes.HEART;
                case 1 -> ParticleTypes.NOTE;
                default -> ParticleTypes.HAPPY_VILLAGER;
            };
            around(e, x, y + 1.2, z, 2);
        }
        if (Fx.STARS.on) {
            for (int i = 0; i < Fx.STARS.rate() * 2; i++) {
                if (Fx.STARS.style == 2) {
                    dust(Fx.STARS, i % 2 == 0, x + (Math.random() - 0.5) * 5, y + Math.random() * 3, z + (Math.random() - 0.5) * 5);
                } else {
                    around(Fx.STARS.style == 0 ? ParticleTypes.END_ROD : ParticleTypes.ELECTRIC_SPARK, x, y + 1.5, z, 5);
                }
            }
        }
    }

    /** Spiel-Partikel; bei eigener Farbe kommt farbiger Staub dazu, damit die Farbe sichtbar ist. */
    private static void accent(Fx f, ParticleEffect e, double x, double y, double z) {
        spawn(e, x, y, z);
        if (f.color != 0) dust(f, false, x, y + 0.1, z);
    }

    private static void dust(Fx f, boolean second, double x, double y, double z) {
        spawn(new DustParticleEffect(f.rgb(second), f.scale()), x, y, z);
    }

    private static void spawn(ParticleEffect e, double x, double y, double z) {
        mc.world.addParticleClient(e, x, y, z, 0, 0, 0);
    }

    private static void around(ParticleEffect e, double x, double y, double z, double range) {
        spawn(e, x + (Math.random() - 0.5) * range, y + Math.random(), z + (Math.random() - 0.5) * range);
    }
}
