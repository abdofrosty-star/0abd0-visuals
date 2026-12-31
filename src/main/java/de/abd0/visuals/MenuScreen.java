package de.abd0.visuals;

import de.abd0.visuals.Config.Fx;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import java.awt.Color;

public class MenuScreen extends Screen {
    private Fx edit;

    public MenuScreen() {
        super(Text.literal("0Abd0 Visuals"));
    }

    private int pw() { return Math.min(440, width - 12); }
    private int ph() { return Math.min(250, height - 12); }
    private int left() { return (width - pw()) / 2; }
    private int top() { return (height - ph()) / 2; }
    private int col() { return (pw() - 30) / 2; }
    private int row() { return (ph() - 62) / 6; }
    private int tx(int i) { return left() + 10 + (i % 2) * (col() + 10); }
    private int ty(int i) { return top() + 30 + (i / 2) * row(); }
    private int bottom() { return top() + ph() - 26; }

    private static boolean in(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    @Override
    public void renderBackground(DrawContext c, int mouseX, int mouseY, float delta) {
        int main = 0xFF000000 | Config.design.main, second = 0xFF000000 | Config.design.second;
        long t = System.currentTimeMillis() / 40;
        int w = Math.max(1, width), h = Math.max(1, height);
        int bg = Config.background;
        if (bg == 9) return;
        if (bg == 0) {
            c.fillGradient(0, 0, width, height, 0xD0000000 | Config.design.main, 0xF0000000 | Config.design.sky);
            return;
        }
        c.fill(0, 0, width, height, 0xF0050510);
        switch (bg) {
            case 2, 3, 6 -> {
                for (int i = 0; i < 160; i++) {
                    int size = bg == 6 ? 4 + i % 9 : 1 + i % 3;
                    int x = (i * 97 + 13) % w + (bg == 3 ? (int) (Math.sin((t + i * 9) / 20.0) * 8) : 0);
                    int move = (int) ((i * 53 + t * (1 + i % 3) / 2) % h);
                    int y = bg == 6 ? h - move : move;
                    int color = bg == 3 ? 0xFFFFFFFF : bg == 6 ? (i % 2 == 0 ? 0x60000000 | Config.design.main : 0x60000000 | Config.design.second)
                            : i % 4 == 0 ? main : 0xFFFFFFFF;
                    c.fill(x, y, x + size, y + size, color);
                }
            }
            case 4 -> {
                for (int x = 2; x < w; x += 10) {
                    int head = (int) ((t * (2 + x % 4) + x * 37) % (h + 120));
                    for (int k = 0; k < 12; k++) {
                        int a = 255 - k * 20;
                        c.fill(x, head - k * 9, x + 4, head - k * 9 + 7, a << 24 | (k == 0 ? 0xFFFFFF : Config.design.second));
                    }
                }
            }
            case 5 -> {
                for (int x = 0; x < w; x += 4) {
                    for (int k = 0; k < 4; k++) {
                        int y = h / 2 + k * h / 9 + (int) (Math.sin(x / 40.0 + t / 15.0 + k) * 25);
                        c.fill(x, y, x + 4, h, 0x40000000 | (k % 2 == 0 ? Config.design.main : Config.design.second));
                    }
                }
            }
            case 7 -> {
                for (int x = (int) (t % 24); x < w; x += 24) c.fill(x, 0, x + 1, h, main);
                for (int y = (int) (t % 24); y < h; y += 24) c.fill(0, y, w, y + 1, second);
            }
            case 8 -> {
                for (int x = 0; x < w; x += 6) {
                    int rgb = Color.HSBtoRGB((x / (float) w + t / 150f) % 1f, 0.8f, 0.8f) & 0xFFFFFF;
                    c.fill(x, 0, x + 6, h, 0xC0000000 | rgb);
                }
            }
            default -> { }
        }
    }

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        super.render(c, mouseX, mouseY, delta);
        int x = left(), y = top();
        int main = 0xFF000000 | Config.design.main;
        c.fill(x - 2, y - 2, x + pw() + 2, y + ph() + 2, main);
        c.fill(x, y, x + pw(), y + ph(), 0xE60C0C14);
        String head = edit == null ? "0Abd0 Visuals" : edit.label + " einstellen";
        c.drawCenteredTextWithShadow(textRenderer, head, width / 2, y + 11, 0xFF000000 | Config.design.second);

        if (edit == null) {
            Fx[] all = Fx.values();
            for (int i = 0; i < all.length; i++) {
                Fx f = all[i];
                button(c, mouseX, mouseY, tx(i), ty(i), col() - 24, f.label + (f.on ? " §aAN" : " §cAUS"));
                button(c, mouseX, mouseY, tx(i) + col() - 22, ty(i), 22, "⚙");
            }
            button(c, mouseX, mouseY, tx(0), bottom(), col(), "Design: " + Config.design.label);
            button(c, mouseX, mouseY, tx(1), bottom(), col(), "Hintergrund: " + Config.BACKGROUNDS[Config.background]);
        } else {
            String[] lines = {
                    "Effekt: " + (edit.on ? "§aAN" : "§cAUS"),
                    "Aussehen: " + edit.styles[edit.style],
                    "Farbe: " + Config.COLORS[edit.color],
                    "Größe: " + Config.SIZES[edit.size],
                    "Tempo: " + Config.SPEEDS[edit.speed]
            };
            for (int i = 0; i < lines.length; i++) button(c, mouseX, mouseY, x + 40, ty(i * 2), pw() - 80, lines[i]);
            c.fill(x + 16, ty(4), x + 30, ty(4) + 14, 0xFF000000 | edit.rgb(false));
            c.drawCenteredTextWithShadow(textRenderer, "Linksklick: weiter, Rechtsklick: zurück", width / 2, ty(10) + 2, 0xFF8888AA);
            button(c, mouseX, mouseY, x + 40, bottom(), pw() - 80, "Fertig");
        }
    }

    private void button(DrawContext c, int mx, int my, int x, int y, int w, String label) {
        boolean hover = in(mx, my, x, y, w, 18);
        c.fill(x, y, x + w, y + 18, hover ? 0xFF3A3A55 : 0xFF1E1E2E);
        c.fill(x, y + 17, x + w, y + 18, 0xFF000000 | (hover ? Config.design.second : Config.design.main));
        c.drawCenteredTextWithShadow(textRenderer, label, x + w / 2, y + 5, 0xFFFFFFFF);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mx = click.x(), my = click.y();
        int d = click.button() == 1 ? -1 : 1;
        if (edit == null) {
            Fx[] all = Fx.values();
            for (int i = 0; i < all.length; i++) {
                if (in(mx, my, tx(i), ty(i), col() - 24, 18)) { all[i].on = !all[i].on; return true; }
                if (in(mx, my, tx(i) + col() - 22, ty(i), 22, 18)) { edit = all[i]; return true; }
            }
            if (in(mx, my, tx(0), bottom(), col(), 18)) {
                Config.Design[] v = Config.Design.values();
                Config.design = v[Math.floorMod(Config.design.ordinal() + d, v.length)];
                return true;
            }
            if (in(mx, my, tx(1), bottom(), col(), 18)) {
                Config.background = Math.floorMod(Config.background + d, Config.BACKGROUNDS.length);
                return true;
            }
        } else {
            for (int i = 0; i < 5; i++) {
                if (!in(mx, my, left() + 40, ty(i * 2), pw() - 80, 18)) continue;
                if (i == 0) edit.on = !edit.on;
                if (i == 1) edit.style = Math.floorMod(edit.style + d, edit.styles.length);
                if (i == 2) edit.color = Math.floorMod(edit.color + d, Config.COLORS.length);
                if (i == 3) edit.size = Math.floorMod(edit.size + d, Config.SIZES.length);
                if (i == 4) edit.speed = Math.floorMod(edit.speed + d, Config.SPEEDS.length);
                return true;
            }
            if (in(mx, my, left() + 40, bottom(), pw() - 80, 18)) { edit = null; return true; }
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
