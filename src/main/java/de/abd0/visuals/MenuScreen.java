package de.abd0.visuals;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class MenuScreen extends Screen {
    private static final int W = 300, H = 200;

    public MenuScreen() {
        super(Text.literal("0Abd0 Visuals"));
    }

    private int left() { return (width - W) / 2; }
    private int top() { return (height - H) / 2; }

    @Override
    public void renderBackground(DrawContext c, int mouseX, int mouseY, float delta) {
        int main = Config.design.main;
        switch (Config.background) {
            case DARK -> c.fill(0, 0, width, height, 0xE0050508);
            case GRADIENT -> c.fillGradient(0, 0, width, height, 0xC0000000 | main, 0xF0000000 | Config.design.sky);
            case STARS -> {
                c.fill(0, 0, width, height, 0xF0040410);
                long t = System.currentTimeMillis() / 40;
                for (int i = 0; i < 120; i++) {
                    int x = (i * 97 + 13) % Math.max(1, width);
                    int y = (int) ((i * 53 + t * (1 + i % 3) / 2) % Math.max(1, height));
                    int size = 1 + i % 2;
                    c.fill(x, y, x + size, y + size, 0xFF000000 | (i % 4 == 0 ? main : 0xFFFFFF));
                }
            }
            case CLEAR -> { }
        }
    }

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        super.render(c, mouseX, mouseY, delta);
        int x = left(), y = top();
        c.fill(x, y, x + W, y + H, 0xD0101018);
        c.fill(x, y, x + W, y + 3, 0xFF000000 | Config.design.main);
        c.drawCenteredTextWithShadow(textRenderer, title, width / 2, y + 12, 0xFF000000 | Config.design.second);

        Config.Fx[] all = Config.Fx.values();
        for (int i = 0; i < all.length; i++) {
            tile(c, mouseX, mouseY, fxX(i), fxY(i), 138, all[i].label, all[i].on);
        }
        tile(c, mouseX, mouseY, x + 8, y + H - 28, 138, "Design: " + Config.design.label, false);
        tile(c, mouseX, mouseY, x + 154, y + H - 28, 138, "Hintergrund: " + Config.background.label, false);
    }

    private int fxX(int i) { return left() + 8 + (i % 2) * 146; }
    private int fxY(int i) { return top() + 30 + (i / 2) * 23; }

    private static boolean inside(double mx, double my, int x, int y) {
        return mx >= x && mx < x + 138 && my >= y && my < y + 20;
    }

    private void tile(DrawContext c, int mx, int my, int x, int y, int w, String label, boolean on) {
        c.fill(x, y, x + w, y + 20, inside(mx, my, x, y) ? 0xFF34344A : 0xFF1E1E2C);
        c.fill(x, y, x + 3, y + 20, on ? 0xFF000000 | Config.design.main : 0xFF555566);
        c.drawTextWithShadow(textRenderer, label, x + 9, y + 6, on ? 0xFFFFFFFF : 0xFFBBBBCC);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mx = click.x(), my = click.y();
        Config.Fx[] all = Config.Fx.values();
        for (int i = 0; i < all.length; i++) {
            if (inside(mx, my, fxX(i), fxY(i))) {
                all[i].on = !all[i].on;
                return true;
            }
        }
        if (inside(mx, my, left() + 8, top() + H - 28)) {
            Config.Design[] d = Config.Design.values();
            Config.design = d[(Config.design.ordinal() + 1) % d.length];
            return true;
        }
        if (inside(mx, my, left() + 154, top() + H - 28)) {
            Config.Background[] b = Config.Background.values();
            Config.background = b[(Config.background.ordinal() + 1) % b.length];
            return true;
        }
        return super.mouseClicked(click, doubled);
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
