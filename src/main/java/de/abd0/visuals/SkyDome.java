package de.abd0.visuals;

import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;

/** Zeichnet den eigenen Himmel als Kugel ueber den normalen Himmel. */
public class SkyDome {
    private static final String[] FILES = {"day", "cloudy", "sunset", "night", "galaxy", "aurora", "dawn", "storm", "rainbow", "bloodmoon", "pink", "emerald", "gold", "ocean", "violet", "bluehour", "nebula_red", "nebula_green", "aurora_pink", "desert"};
    private static final int SEG = 48, RINGS = 24;
    private static final float RADIUS = 20f;

    public static long lastDraw;

    public static Identifier texture(int style) {
        return Identifier.of("abd0visuals", "textures/sky/" + FILES[Math.floorMod(style, FILES.length)] + ".png");
    }

    public static void render() {
        Config.Fx sky = Config.Fx.SKY;
        if (!sky.on) return;
        lastDraw = System.currentTimeMillis();
        int color = 0xFF000000 | sky.rgb(sky.style, 0);
        float turn = (float) ((System.currentTimeMillis() % 1200000L) / 1200000.0 * Math.PI * 2 * sky.rate());
        BufferBuilder buffer = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS,
                VertexFormats.POSITION_COLOR_TEXTURE_OVERLAY_LIGHT_NORMAL);
        for (int r = 0; r < RINGS; r++) {
            for (int s = 0; s < SEG; s++) {
                // beide Drehrichtungen, damit die Innenseite sicher sichtbar ist
                vertex(buffer, s, r, turn, color);
                vertex(buffer, s + 1, r, turn, color);
                vertex(buffer, s + 1, r + 1, turn, color);
                vertex(buffer, s, r + 1, turn, color);
                vertex(buffer, s, r + 1, turn, color);
                vertex(buffer, s + 1, r + 1, turn, color);
                vertex(buffer, s + 1, r, turn, color);
                vertex(buffer, s, r, turn, color);
            }
        }
        RenderLayers.eyes(texture(sky.style)).draw(buffer.end());
    }

    private static void vertex(BufferBuilder buffer, int s, int r, float turn, int color) {
        double az = Math.PI * 2 * s / SEG + turn;
        double el = Math.PI * (0.5 - (double) r / RINGS);
        buffer.vertex((float) (RADIUS * Math.cos(el) * Math.sin(az)), (float) (RADIUS * Math.sin(el)),
                        (float) (RADIUS * Math.cos(el) * Math.cos(az)))
                .color(color)
                .texture((float) s / SEG, (float) r / RINGS)
                .overlay(OverlayTexture.DEFAULT_UV)
                .light(0xF000F0)
                .normal(0f, 1f, 0f);
    }
}
