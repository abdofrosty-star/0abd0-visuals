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
            String text = "0Abd0 Visuals | " + mc.getCurrentFps() + " FPS | XYZ "
                    + mc.player.getBlockX() + " " + mc.player.getBlockY() + " " + mc.player.getBlockZ();
            Config.Fx h = Config.Fx.HUD;
            int w = mc.textRenderer.getWidth(text);
            int main = 0xFF000000 | h.rgb(false);
            if (h.style != 2) context.fill(4, 4, w + 14, 20, 0xA0000000);
            if (h.style == 0) context.fill(4, 4, 6, 20, main);
            if (h.style == 1) {
                context.fill(4, 3, w + 14, 4, main);
                context.fill(4, 20, w + 14, 21, main);
            }
            context.drawTextWithShadow(mc.textRenderer, text, 10, 8, 0xFF000000 | h.rgb(true));
        });
    }
}
