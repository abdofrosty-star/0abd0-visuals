package de.abd0.visuals;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.util.ActionResult;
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
            World.tick(mc);
        });

        WorldRenderEvents.END_MAIN.register(context -> World.render());
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (player == MinecraftClient.getInstance().player) World.attacked(entity);
            return ActionResult.PASS;
        });

        HudElementRegistry.addLast(Identifier.of("abd0visuals", "hud"), (context, tickCounter) -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (!Config.Fx.HUD.on || mc.player == null || mc.options.hudHidden) return;
            Config.Fx h = Config.Fx.HUD;
            int layout = h.style % 5, content = h.style / 5;
            String fps = mc.getCurrentFps() + " FPS";
            String xyz = "XYZ " + mc.player.getBlockX() + " " + mc.player.getBlockY() + " " + mc.player.getBlockZ();
            java.util.List<String> lines = new java.util.ArrayList<>();
            if (content == 0) lines.add("0Abd0 | " + fps + " | " + xyz);
            if (content == 1) lines.add("0Abd0 | " + fps);
            if (content == 2) {
                var entry = mc.getNetworkHandler() == null ? null : mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
                lines.add("0Abd0 Visuals");
                lines.add(fps);
                lines.add(xyz);
                lines.add("Richtung: " + mc.player.getHorizontalFacing().asString());
                lines.add("Ping: " + (entry == null ? 0 : entry.getLatency()) + " ms");
            }
            if (content == 3) lines.add(xyz);
            int w = 0;
            for (String line : lines) w = Math.max(w, mc.textRenderer.getWidth(line));
            int bottom = 8 + lines.size() * 11 + 3;
            int main = 0xFF000000 | (layout == 4 || h.color != 0 ? h.rgb(h.style, 0) : Config.design.main);
            float z = new float[]{0.75f, 1f, 1.35f, 1.7f}[h.size];
            context.getMatrices().pushMatrix();
            context.getMatrices().scale(z, z);
            if (layout != 2) context.fill(4, 4, w + 14, bottom, layout == 3 ? 0xE0101020 : 0xA0000000);
            if (layout == 0 || layout == 4) context.fill(4, 4, 6, bottom, main);
            if (layout == 1) {
                context.fill(4, 3, w + 14, 4, main);
                context.fill(4, bottom, w + 14, bottom + 1, main);
            }
            for (int n = 0; n < lines.size(); n++) {
                context.drawTextWithShadow(mc.textRenderer, lines.get(n), 10, 8 + n * 11, layout == 4 ? main : 0xFFFFFFFF);
            }
            context.getMatrices().popMatrix();
        });
    }
}
