package de.abd0.visuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.particle.DustParticleEffect;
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

        if (Config.aura && age % 2 == 0) {
            for (int i = 0; i < 24; i++) {
                double a = Math.PI * 2 * i / 24 + age * 0.05;
                dust(mc, i % 2 == 0 ? main : second, x + Math.cos(a) * 1.2, y + 0.1, z + Math.sin(a) * 1.2);
            }
        }
        if (Config.crystals && age % 2 == 0) {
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
        boolean onGround = p.isOnGround();
        if (Config.jump && wasOnGround && !onGround && p.getVelocity().y > 0) {
            for (int i = 0; i < 40; i++) {
                double a = Math.PI * 2 * i / 40;
                mc.world.addParticleClient(ParticleTypes.END_ROD, x, y + 0.05, z,
                        Math.cos(a) * 0.15, 0, Math.sin(a) * 0.15);
            }
        }
        wasOnGround = onGround;
        if (Config.trail && p.getVelocity().horizontalLengthSquared() > 0.005) {
            dust(mc, main, x, y + 0.3, z);
            dust(mc, second, x, y + 0.6, z);
        }
    }

    private static void dust(MinecraftClient mc, DustParticleEffect d, double x, double y, double z) {
        mc.world.addParticleClient(d, x, y, z, 0, 0, 0);
    }
}
