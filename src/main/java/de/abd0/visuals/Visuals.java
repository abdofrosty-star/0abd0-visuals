package de.abd0.visuals;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class Visuals implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        Config.load();
        KeyBinding.Category category = KeyBinding.Category.create(Identifier.of("abd0visuals", "main"));
        KeyBinding menu = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.abd0visuals.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, category));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (menu.wasPressed()) mc.setScreen(new MenuScreen());
            Effects.tick(mc);
        });

        HudElementRegistry.addLast(Identifier.of("abd0visuals", "hud"), (context, tickCounter) -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (!Config.Fx.HUD.on || mc.player == null || mc.options.hudHidden) return;
            Config.Fx h = Config.Fx.HUD;
            String head = "0Abd0 Visuals | " + mc.getCurrentFps() + " FPS";
            String pos = "XYZ " + mc.player.getBlockX() + " " + mc.player.getBlockY() + " " + mc.player.getBlockZ();
            java.util.List<String> lines = new java.util.ArrayList<>();
            if (h.style == 3) {
                var entry = mc.getNetworkHandler() == null ? null : mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
                lines.add(head);
                lines.add(pos);
                lines.add("Richtung: " + mc.player.getHorizontalFacing().asString());
                lines.add("Ping: " + (entry == null ? 0 : entry.getLatency()) + " ms");
                if (Config.Fx.SKY.on) lines.add(System.currentTimeMillis() - SkyDome.lastDraw < 1000 ? "Himmel: wird gezeichnet" : "Himmel: wird NICHT gezeichnet");
            } else {
                lines.add(head + " | " + pos);
            }
            int w = 0;
            for (String line : lines) w = Math.max(w, mc.textRenderer.getWidth(line));
            int bottom = 8 + lines.size() * 11 + 3;
            int main = 0xFF000000 | h.rgb(false);
            float z = new float[]{0.75f, 1f, 1.35f, 1.7f}[h.size];
            context.getMatrices().pushMatrix();
            context.getMatrices().scale(z, z);
            if (h.style != 2) context.fill(4, 4, w + 14, bottom, 0xA0000000);
            if (h.style == 0 || h.style == 3) context.fill(4, 4, 6, bottom, main);
            if (h.style == 1) {
                context.fill(4, 3, w + 14, 4, main);
                context.fill(4, bottom, w + 14, bottom + 1, main);
            }
            for (int n = 0; n < lines.size(); n++) {
                context.drawTextWithShadow(mc.textRenderer, lines.get(n), 10, 8 + n * 11, 0xFF000000 | h.rgb(true));
            }
            context.getMatrices().popMatrix();
        });
    }
}
