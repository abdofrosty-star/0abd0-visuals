package de.abd0.visuals;

import com.mojang.blaze3d.vertex.VertexFormat;
import de.abd0.visuals.Config.Fx;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Zeichnet die Effekte mit eigenen Bildern, unabhaengig von Resource Packs. */
public class World {
    private record Event(Vec3d pos, long start, int id) {}
    private record Quad(Vec3d pos, double size, int color) {}

    private static final List<Event> jumps = new ArrayList<>(), kills = new ArrayList<>(), trail = new ArrayList<>();
    private static final Map<Entity, Long> hit = new HashMap<>();
    private static final Map<String, List<Quad>> quads = new HashMap<>();
    private static final java.util.Set<String> SPIN = java.util.Set.of("petal", "leaf", "ash", "star", "flake", "coin", "feather", "skull", "cross", "ring");
    private static Vec3d last;
    private static boolean wasOnGround = true;
    private static int counter;

    public static void attacked(Entity e) {
        if (e instanceof LivingEntity) hit.put(e, System.currentTimeMillis());
    }

    public static void tick(MinecraftClient mc) {
        ClientPlayerEntity p = mc.player;
        if (p == null || mc.world == null) {
            hit.clear(); jumps.clear(); kills.clear(); trail.clear();
            return;
        }
        long now = System.currentTimeMillis();
        Vec3d pos = new Vec3d(p.getX(), p.getY(), p.getZ());
        if (wasOnGround && !p.isOnGround() && p.getVelocity().y > 0) jumps.add(new Event(pos, now, counter++));
        wasOnGround = p.isOnGround();
        if (last != null && p.getVelocity().horizontalLengthSquared() > 0.005 && last.squaredDistanceTo(pos) < 16) {
            // Zwischenpunkt, damit die Spur fluessig wirkt
            trail.add(new Event(last.add(pos).multiply(0.5), now - 25, counter++));
            trail.add(new Event(pos, now, counter++));
        }
        last = pos;
        hit.entrySet().removeIf(h -> {
            LivingEntity e = (LivingEntity) h.getKey();
            if (e.isDead()) {
                kills.add(new Event(new Vec3d(e.getX(), e.getY(), e.getZ()), now, counter++));
                return true;
            }
            return now - h.getValue() > 6000;
        });
        jumps.removeIf(e -> now - e.start > 900);
        kills.removeIf(e -> now - e.start > 1800);
        trail.removeIf(e -> now - e.start > 900);
    }

    public static void render() {
        MinecraftClient mc = MinecraftClient.getInstance();
        ClientPlayerEntity p = mc.player;
        if (p == null || mc.world == null) return;
        float delta = mc.getRenderTickCounter().getTickProgress(false);
        Vec3d at = p.getLerpedPos(delta);
        double yaw = Math.toRadians(p.getYaw(delta));
        long now = System.currentTimeMillis();
        double t = (now % 3600000L) / 1000.0;
        quads.clear();

        for (Fx f : new Fx[]{Fx.AURA, Fx.PARTICLES, Fx.COSMETIC}) {
            if (f.on) Effects.around(f, f.style, t, sink(at, yaw));
        }
        if (Fx.WEATHER.on) Effects.weather(Fx.WEATHER.style, t, at.x, at.z, 14, 16, 500, sink(at, 0));
        if (Fx.JUMP.on) for (Event e : jumps) Effects.burst(Fx.JUMP, Fx.JUMP.style, Math.min(1, (now - e.start) / 900.0), sink(e.pos, 0));
        if (Fx.KILL.on) for (Event e : kills) Effects.burst(Fx.KILL, Fx.KILL.style, Math.min(1, (now - e.start) / 1800.0), sink(e.pos, yaw));
        if (Fx.TRAIL.on) for (Event e : trail) Effects.trail(Fx.TRAIL.style, e.id, Math.min(1, (now - e.start) / 900.0), sink(e.pos, yaw));

        draw(mc.gameRenderer.getCamera());
    }

    private static Effects.Sink sink(Vec3d origin, double yaw) {
        double sin = Math.sin(yaw), cos = Math.cos(yaw);
        return (sprite, x, y, z, size, color) -> quads.computeIfAbsent(sprite, k -> new ArrayList<>())
                .add(new Quad(new Vec3d(origin.x - cos * x - sin * z, origin.y + y, origin.z - sin * x + cos * z), size, color));
    }

    private static void draw(Camera camera) {
        Vec3d eye = camera.getCameraPos();
        double yaw = Math.toRadians(camera.getYaw()), pitch = Math.toRadians(camera.getPitch());
        Vec3d right = new Vec3d(-Math.cos(yaw), 0, -Math.sin(yaw));
        Vec3d up = new Vec3d(-Math.sin(yaw) * Math.sin(pitch), Math.cos(pitch), Math.cos(yaw) * Math.sin(pitch));
        for (Map.Entry<String, List<Quad>> group : quads.entrySet()) {
            BufferBuilder buffer = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS,
                    VertexFormats.POSITION_COLOR_TEXTURE_OVERLAY_LIGHT_NORMAL);
            int added = 0;
            for (Quad q : group.getValue()) {
                Vec3d c = q.pos.subtract(eye);
                if (q.size < 0.01 || c.lengthSquared() < 0.25) continue;
                String name = group.getKey();
                Vec3d r = right.multiply(q.size / 2), u = up.multiply(q.size / 2);
                if (SPIN.contains(name)) {
                    double seed = (q.color % 97) + added * 0.7, now = (System.currentTimeMillis() % 3600000L) / 1000.0;
                    double angle = now * (added % 2 == 0 ? 2.2 : -1.7) + seed, cos = Math.cos(angle), sin = Math.sin(angle);
                    Vec3d turned = r.multiply(cos).add(u.multiply(sin));
                    u = u.multiply(cos).subtract(r.multiply(sin));
                    r = turned;
                    if (name.equals("coin")) r = r.multiply(0.15 + Math.abs(Math.cos(now * 4 + seed)));
                }
                Vec3d a = c.subtract(r).add(u), b = c.subtract(r).subtract(u), d = c.add(r).subtract(u), e = c.add(r).add(u);
                Vec3d[] corners = {a, b, d, e, e, d, b, a};
                for (int i = 0; i < 8; i++) {
                    int k = i < 4 ? i : 7 - i;
                    buffer.vertex((float) corners[i].x, (float) corners[i].y, (float) corners[i].z)
                            .color(0xFF000000 | q.color)
                            .texture(k < 2 ? 0f : 1f, k == 1 || k == 2 ? 1f : 0f)
                            .overlay(OverlayTexture.DEFAULT_UV)
                            .light(0xF000F0)
                            .normal(0f, 1f, 0f);
                }
                added++;
            }
            if (added > 0) {
                RenderLayers.eyes(Identifier.of("abd0visuals", "textures/fx/" + group.getKey() + ".png")).draw(buffer.end());
            }
        }
    }
}
