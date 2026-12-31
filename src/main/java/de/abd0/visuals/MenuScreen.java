package de.abd0.visuals;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import java.util.function.BooleanSupplier;

public class MenuScreen extends Screen {
    public MenuScreen() {
        super(Text.literal("0Abd0 Visuals"));
    }

    @Override
    protected void init() {
        toggle(0, "Himmel", () -> Config.sky, () -> Config.sky = !Config.sky);
        toggle(1, "Aura-Ring", () -> Config.aura, () -> Config.aura = !Config.aura);
        toggle(2, "Kristalle", () -> Config.crystals, () -> Config.crystals = !Config.crystals);
        toggle(3, "Sprung-Kreis", () -> Config.jump, () -> Config.jump = !Config.jump);
        toggle(4, "Spur", () -> Config.trail, () -> Config.trail = !Config.trail);
        toggle(5, "HUD", () -> Config.hud, () -> Config.hud = !Config.hud);

        addDrawableChild(ButtonWidget.builder(Text.literal("Design: " + Config.design.label), b -> {
            Config.Design[] all = Config.Design.values();
            Config.design = all[(Config.design.ordinal() + 1) % all.length];
            b.setMessage(Text.literal("Design: " + Config.design.label));
        }).dimensions(width / 2 - 100, 130, 200, 20).build());
    }

    private void toggle(int i, String name, BooleanSupplier get, Runnable flip) {
        int x = width / 2 - 100 + (i % 2) * 102;
        int y = 50 + (i / 2) * 24;
        addDrawableChild(ButtonWidget.builder(label(name, get.getAsBoolean()), b -> {
            flip.run();
            b.setMessage(label(name, get.getAsBoolean()));
        }).dimensions(x, y, 98, 20).build());
    }

    private static Text label(String name, boolean on) {
        return Text.literal(name + (on ? ": §aAN" : ": §cAUS"));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.fill(width / 2 - 104, 24, width / 2 + 104, 27, 0xFF000000 | Config.design.main);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 34, 0xFF000000 | Config.design.second);
    }

    @Override
    public void removed() {
        Config.save();
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
