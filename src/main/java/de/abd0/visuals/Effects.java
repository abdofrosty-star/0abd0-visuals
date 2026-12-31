package de.abd0.visuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;

/** Nur Partikel auf dem eigenen Bildschirm, kein Eingriff ins Spielgeschehen. */
public class Effects {
    private static int age;
    private static boolean wasOnGround = true;

    public static void tick(MinecraftClient mc) {
        ClientPlayerEntity p = mc.player;
        if (p == null || mc.world == null || mc.isPaused()) return;
        age++;
        double x = p.getX(), y = p.getY(), z = p.getZ();
        var main = new DustParticleEffect(Config.design.main, 0.8f);
        var second = new DustParticleEffect(Config.design.second, 0.6f);

        if (Config.Fx.AURA.on && age % 2 == 0) {
            for (int i = 0; i < 24; i++) {
                double a = Math.PI * 2 * i / 24 + age * 0.05;
                dust(mc, i % 2 == 0 ? main : second, x + Math.cos(a) * 1.2, y + 0.1, z + Math.sin(a) * 1.2);
            }
        }
        if (Config.Fx.CRYSTALS.on && age % 2 == 0) {
            for (int c = 0; c < 3; c++) {
                double a = age * 0.08 + Math.PI * 2 * c / 3;
                double cx = x + Math.cos(a) * 1.5;
                double cz = z + Math.sin(a) * 1.5;
                double cy = y + 1.2 + Math.sin(age * 0.1 + c) * 0.25;
                // Raute = Kristallform
                dust(mc, second, cx, cy + 0.3, cz);
                dust(mc, second, cx, cy - 0.3, cz);
                dust(mc, main, cx + 0.12, cy, cz);
                dust(mc, main, cx - 0.12, cy, cz);
                dust(mc, main, cx, cy, cz + 0.12);
                dust(mc, main, cx, cy, cz - 0.12);
            }
        }
        extras(mc, main, second, x, y, z, p.getYaw());
        boolean onGround = p.isOnGround();
        if (Config.Fx.JUMP.on && wasOnGround && !onGround && p.getVelocity().y > 0) {
            for (int i = 0; i < 40; i++) {
                double a = Math.PI * 2 * i / 40;
                mc.world.addParticleClient(ParticleTypes.END_ROD, x, y + 0.05, z,
                        Math.cos(a) * 0.15, 0, Math.sin(a) * 0.15);
            }
        }
        wasOnGround = onGround;
        if (Config.Fx.TRAIL.on && p.getVelocity().horizontalLengthSquared() > 0.005) {
            dust(mc, main, x, y + 0.3, z);
            dust(mc, second, x, y + 0.6, z);
        }
    }

    private static void extras(MinecraftClient mc, DustParticleEffect main, DustParticleEffect second,
                               double x, double y, double z, float yaw) {
        if (Config.Fx.HALO.on && age % 2 == 0) {
            for (int i = 0; i < 16; i++) {
                double a = Math.PI * 2 * i / 16;
                dust(mc, second, x + Math.cos(a) * 0.4, y + 2.25, z + Math.sin(a) * 0.4);
            }
        }
        if (Config.Fx.WINGS.on && age % 3 == 0) {
            double r = Math.toRadians(yaw);
            double sx = Math.cos(r), sz = Math.sin(r);       // seitlich
            double bx = Math.sin(r) * 0.35, bz = -Math.cos(r) * 0.35; // hinten
            for (int i = 1; i <= 10; i++) {
                double out = i * 0.12;
                double up = 1.1 + Math.sin(i * 0.3) * 0.6;
                for (int side = -1; side <= 1; side += 2) {
                    double px = x + bx + sx * out * side, pz = z + bz + sz * out * side;
                    dust(mc, main, px, y + up, pz);
                    dust(mc, second, px, y + up - 0.05 * i, pz);
                }
            }
        }
        if (Config.Fx.SPIRAL.on) {
            double a = age * 0.4, h = (age % 40) * 0.05;
            dust(mc, main, x + Math.cos(a), y + h, z + Math.sin(a));
            dust(mc, second, x - Math.cos(a), y + h, z - Math.sin(a));
        }
        if (Config.Fx.SNOW.on) around(mc, ParticleTypes.SNOWFLAKE, x, y + 3, z, 6);
        if (Config.Fx.HEARTS.on && age % 10 == 0) around(mc, ParticleTypes.HEART, x, y + 1.5, z, 1.5);
        if (Config.Fx.STARS.on) around(mc, ParticleTypes.END_ROD, x, y + 1.5, z, 5);
    }

    private static void around(MinecraftClient mc, ParticleEffect effect, double x, double y, double z, double range) {
        mc.world.addParticleClient(effect, x + (Math.random() - 0.5) * range, y + Math.random(),
                z + (Math.random() - 0.5) * range, 0, 0, 0);
    }

    private static void dust(MinecraftClient mc, DustParticleEffect d, double x, double y, double z) {
        mc.world.addParticleClient(d, x, y, z, 0, 0, 0);
    }
}
