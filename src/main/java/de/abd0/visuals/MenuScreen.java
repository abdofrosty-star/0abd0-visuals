package de.abd0.visuals;

import de.abd0.visuals.Config.Fx;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.util.Identifier;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import java.awt.Color;

public class MenuScreen extends Screen {
    private Fx edit;
    private int cat = 0;
    private static final String[] CATS = {"Welt", "Um dich", "Bewegung", "Kosmetik", "Anzeige"};
    private static final Fx[][] LISTS = {
            {Fx.SKY, Fx.SNOW, Fx.STARS},
            {Fx.AURA, Fx.CRYSTALS, Fx.SPIRAL, Fx.HEARTS},
            {Fx.TRAIL, Fx.JUMP},
            {Fx.HALO, Fx.WINGS},
            {Fx.HUD}
    };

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
    private int cw() { return (pw() - 110) / 2; }
    private int ch() { return (ph() - 66) / 2; }
    private int gx(int i) { return left() + 96 + (i % 2) * (cw() + 6); }
    private int gy(int i) { return top() + 30 + (i / 2) * (ch() + 4); }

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
        base(c, bg, t, w, h, main, second);
        scenery(c, t, w, h);
    }

    private void scenery(DrawContext c, long t, int w, int h) {
        int mx = w - 60, my = 36;
        for (int r = 22; r > 14; r -= 2) disc(c, mx, my, r, 0x18000000 | Config.design.second);
        disc(c, mx, my, 14, 0xFFF4F0DC);
        disc(c, mx - 4, my - 3, 3, 0xFFCFCBB8);
        disc(c, mx + 5, my + 5, 2, 0xFFCFCBB8);
        for (int i = 0; i < 70; i++) {
            int a = 80 + (int) (175 * Math.abs(Math.sin((t + i * 17) / 18.0)));
            int sx = (i * 131 + 7) % w, sy = (i * 71) % Math.max(1, h * 2 / 3);
            c.fill(sx, sy, sx + 1, sy + 1, a << 24 | 0xFFFFFF);
        }
        for (int x = 0; x < w; x += 4) {
            int far = h - 60 - (int) (Math.sin(x / 70.0) * 22 + Math.sin(x / 23.0) * 7);
            c.fill(x, far, x + 4, h, 0xC0141028);
            int near = h - 30 - (int) (Math.sin(x / 45.0 + 2) * 14 + Math.sin(x / 13.0) * 4);
            c.fill(x, near, x + 4, h, 0xFF08060F);
            c.fill(x, near, x + 4, near + 2, 0xFF000000 | Config.design.main);
        }
        c.fillGradient(0, 0, w, 40, 0xA0000000, 0);
    }

    private static void disc(DrawContext c, int x, int y, int r, int color) {
        for (int dy = -r; dy <= r; dy++) {
            int dx = (int) Math.sqrt(r * r - dy * dy);
            c.fill(x - dx, y + dy, x + dx + 1, y + dy + 1, color);
        }
    }

    private void base(DrawContext c, int bg, long t, int w, int h, int main, int second) {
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
            for (int i = 0; i < CATS.length; i++) {
                button(c, mouseX, mouseY, x + 8, y + 30 + i * 22, 82, (i == cat ? "§e" : "") + CATS[i]);
            }
            Fx[] list = LISTS[cat];
            for (int i = 0; i < list.length; i++) {
                Fx f = list[i];
                int cx = gx(i), cy = gy(i);
                c.fill(cx - 1, cy - 1, cx + cw() + 1, cy + ch() + 1, f.on ? main : 0xFF33333F);
                preview(c, f, f.style, f.color, cx, cy, cw(), ch());
                c.fill(cx, cy + ch() - 13, cx + cw(), cy + ch(), 0xC0000000);
                c.drawTextWithShadow(textRenderer, f.label + (f.on ? " §aAN" : " §cAUS"), cx + 4, cy + ch() - 10, 0xFFFFFFFF);
                button(c, mouseX, mouseY, cx + cw() - 20, cy + 2, 18, "⚙");
            }
            button(c, mouseX, mouseY, tx(0), bottom(), col(), "Design: " + Config.design.label);
            button(c, mouseX, mouseY, tx(1), bottom(), col(), "Hintergrund: " + Config.BACKGROUNDS[Config.background]);
        } else {
            int rx = x + 160, rw = pw() - 170;
            preview(c, edit, edit.style, edit.color, x + 10, y + 28, 142, ph() - 60);
            if (client != null && client.player != null) {
                InventoryScreen.drawEntity(c, x + 46, y + 40, x + 116, y + ph() - 36, (ph() - 60) / 3, 0.0625f, mouseX, mouseY, client.player);
            }
            if (edit == Fx.SKY) {
                for (int i = 0; i < Config.COLORS.length; i++) {
                    card(c, mouseX, mouseY, cardX(i, 4), skyY(i), rw / 4 - 4, 38, edit.style, i, Config.COLORS[i], i == edit.color);
                }
            } else {
                for (int i = 0; i < edit.styles.length; i++) {
                    card(c, mouseX, mouseY, cardX(i, 3), y + 28 + (i / 3) * 50, rw / 3 - 4, 47, i, edit.color, edit.styles[i], i == edit.style);
                }
                int sw = rw / 12, keep = edit.color;
                for (int i = 0; i < 12; i++) {
                    edit.color = i;
                    if (i == keep) c.fill(rx + i * sw - 1, y + 130, rx + i * sw + sw - 1, y + 148, 0xFFFFFFFF);
                    c.fill(rx + i * sw, y + 131, rx + i * sw + sw - 2, y + 147, 0xFF000000 | edit.rgb(false));
                }
                edit.color = keep;
            }
            int half = rw / 2 - 2;
            button(c, mouseX, mouseY, rx, y + 154, half, edit == Fx.SKY ? "Art: " + edit.styles[edit.style] : "Größe: " + Config.SIZES[edit.size]);
            button(c, mouseX, mouseY, rx + half + 4, y + 154, half, "Tempo: " + Config.SPEEDS[edit.speed]);
            button(c, mouseX, mouseY, x + 10, bottom(), 142, "Effekt: " + (edit.on ? "§aAN" : "§cAUS"));
            button(c, mouseX, mouseY, rx, bottom(), rw, "Fertig");
        }
    }

    private int cardX(int i, int cols) { return left() + 160 + (i % cols) * ((pw() - 170) / cols); }
    private int skyY(int i) { return top() + 28 + (i / 4) * 41; }

    private void card(DrawContext c, int mx, int my, int x, int y, int w, int h, int style, int color, String name, boolean chosen) {
        boolean hover = in(mx, my, x, y, w, h);
        c.fill(x - 1, y - 1, x + w + 1, y + h + 1, chosen ? 0xFFFFFFFF : hover ? 0xFF000000 | Config.design.main : 0xFF2A2A3A);
        preview(c, edit, style, color, x, y, w, h);
        c.fill(x, y + h - 11, x + w, y + h, 0xB0000000);
        c.drawCenteredTextWithShadow(textRenderer, name, x + w / 2, y + h - 9, 0xFFFFFFFF);
    }

    /** Gezeichnetes Beispielbild: Himmel, Boden, Figur und Effekt. */
    private void preview(DrawContext c, Fx f, int style, int color, int x, int y, int w, int h) {
        int keep = f.color;
        f.color = color;
        int a = 0xFF000000 | f.rgb(false), b = 0xFF000000 | f.rgb(true);
        f.color = keep;
        double t = System.currentTimeMillis() / 600.0 * f.rate();
        int cx = x + w / 2, ground = y + h - h / 5, u = Math.max(1, h / 40);
        c.enableScissor(x, y, x + w, y + h);
        int sky = f == Fx.SKY ? a : 0xFF101830;
        if (f == Fx.SKY && style == 1) {
            double k = 0.65 + 0.35 * Math.sin(t);
            sky = 0xFF000000 | (int) ((a >> 16 & 255) * k) << 16 | (int) ((a >> 8 & 255) * k) << 8 | (int) ((a & 255) * k);
        }
        c.fillGradient(x, y, x + w, ground, sky, f == Fx.SKY ? sky : 0xFF283458);
        c.fill(x + w / 8, y + h / 8, x + w / 8 + u * 9, y + h / 8 + u * 2, 0x90FFFFFF);
        for (int bx = x; bx < x + w; bx += 16) {
            tex(c, "block/grass_block_side", bx, ground, 16, 0xFFFFFFFF);
            tex(c, "block/dirt", bx, ground + 16, 16, 0xFFFFFFFF);
        }
        if (w != 142) {
        c.fill(cx - u * 2, ground - u * 16, cx + u * 2, ground - u * 12, 0xFFD8A880);
        c.fill(cx - u * 3, ground - u * 12, cx + u * 3, ground - u * 5, 0xFF3060B0);
        c.fill(cx - u * 2, ground - u * 5, cx + u * 2, ground, 0xFF252550);
        }
        int s = f.size + 1;
        switch (f) {
            case AURA -> {
                for (int i = 0; i < 20; i++) {
                    double g = Math.PI * 2 * i / 20 + t;
                    int lift = style == 2 ? (int) (Math.sin(g * 3) * u * 3) + u * 3 : 0;
                    dot(c, cx + (int) (Math.cos(g) * u * 9), ground + (int) (Math.sin(g) * u * 2) - lift, s, i % 2 == 0 ? a : b);
                    if (style == 1) dot(c, cx + (int) (Math.cos(g) * u * 6), ground - u * 8 + (int) (Math.sin(g) * u * 2), s, b);
                }
            }
            case CRYSTALS -> {
                int n = new int[]{3, 5, 8}[style];
                for (int i = 0; i < n; i++) {
                    double g = Math.PI * 2 * i / n + t;
                    int px = cx + (int) (Math.cos(g) * u * 11), py = ground - u * 9 + (int) (Math.sin(g) * u * 3);
                    for (int k = -s - 1; k <= s + 1; k++) {
                        int half = (s + 2 - Math.abs(k)) / 2;
                        c.fill(px - half, py + k, px + half + 1, py + k + 1, k < 0 ? b : a);
                    }
                }
            }
            case HALO -> {
                for (int i = 0; i < 14; i++) {
                    double g = Math.PI * 2 * i / 14 + t;
                    int lift = style == 1 && i % 2 == 0 ? u * 2 : 0;
                    dot(c, cx + (int) (Math.cos(g) * u * 4), ground - u * 18 + (int) (Math.sin(g) * u) - lift, s, b);
                }
            }
            case WINGS -> {
                for (int i = 1; i <= 9; i++) {
                    int up = (int) (Math.sin(i * 0.33) * u * 6 + Math.sin(t) * i * u * 0.3);
                    int drop = style == 0 ? i * u / 2 + u : (i % 3) * u * 2 + u;
                    for (int side = -1; side <= 1; side += 2) {
                        int px = cx + side * (u * 3 + i * u);
                        c.fill(px, ground - u * 10 - up, px + u, ground - u * 10 - up + drop, a);
                        dot(c, px, ground - u * 10 - up, s, b);
                    }
                }
            }
            case SPIRAL -> {
                int arms = style == 0 ? 2 : 4;
                for (int i = 0; i < 24; i++) {
                    double g = i * 0.5 + t;
                    for (int k = 0; k < arms; k += 2) {
                        int dx = (int) (Math.cos(g) * u * 8) * (k == 0 ? 1 : -1);
                        dot(c, cx + dx, ground - i * u * 2 / 3, s, k == 0 ? a : b);
                    }
                }
            }
            case TRAIL -> {
                String[] names = {"generic_7", "flame", "heart", "glitter_7", "soul_fire_flame", "note"};
                for (int i = 0; i < 7; i++) {
                    int px = cx - u * 8 - i * u * 4, py = ground - u * 6 + (int) (Math.sin(t * 3 + i) * u * 2);
                    int tint = style == 0 ? (i % 2 == 0 ? b : a) : style == 5 ? 0xFF60E060 : 0xFFFFFFFF;
                    tex(c, "particle/" + names[style], px, py, 8 + s * 2, tint);
                }
            }
            case JUMP -> {
                double r = (t % 3) / 3 * u * 14;
                for (int i = 0; i < 24; i++) {
                    double g = Math.PI * 2 * i / 24;
                    int col = style == 0 ? 0xFFFFFFFF : style == 1 ? 0xFFFF8020 : i % 2 == 0 ? a : b;
                    dot(c, cx + (int) (Math.cos(g) * r), ground + (int) (Math.sin(g) * r / 4), s, col);
                }
            }
            case SNOW, HEARTS, STARS -> {
                String name = f == Fx.SNOW ? new String[]{"generic_0", "cherry_0", "generic_0"}[style]
                        : f == Fx.HEARTS ? new String[]{"heart", "note", "glint"}[style]
                        : new String[]{"glitter_7", "spark_7", "generic_7"}[style];
                for (int i = 0; i < 16; i++) {
                    int px = x + (i * 47 + 11) % Math.max(1, w);
                    int py = y + (int) ((i * 29 + t * 8) % Math.max(1, h));
                    int tint = f == Fx.HEARTS && style > 0 ? 0xFF50E060
                            : f == Fx.SNOW && style == 2 ? 0xFF999999
                            : f == Fx.STARS && style == 2 ? (i % 2 == 0 ? a : b) : 0xFFFFFFFF;
                    tex(c, "particle/" + name, px, py, 6 + s * 2, tint);
                }
            }
            case HUD -> {
                if (style != 2) c.fill(x + 3, y + 3, x + w - 3, y + 15, 0xC0000000);
                if (style == 0) c.fill(x + 3, y + 3, x + 5, y + 15, a);
                if (style == 1) {
                    c.fill(x + 3, y + 3, x + w - 3, y + 4, a);
                    c.fill(x + 3, y + 14, x + w - 3, y + 15, a);
                }
                c.drawTextWithShadow(textRenderer, "144 FPS", x + 8, y + 5, b);
            }
            default -> { }
        }
        c.disableScissor();
    }

    /** Staub-Partikel aus dem Spiel, eingefaerbt. */
    private static void dot(DrawContext c, int x, int y, int s, int color) {
        tex(c, "particle/generic_7", x - s, y - s, s * 2 + 3, color);
    }

    /** Zeichnet eine Textur aus Minecraft (bzw. dem aktiven Resource Pack). */
    private static void tex(DrawContext c, String path, int x, int y, int size, int color) {
        c.drawTexture(RenderPipelines.GUI_TEXTURED, Identifier.ofVanilla("textures/" + path + ".png"),
                x, y, 0, 0, size, size, size, size, color);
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
            for (int i = 0; i < CATS.length; i++) {
                if (in(mx, my, left() + 8, top() + 30 + i * 22, 82, 18)) { cat = i; return true; }
            }
            Fx[] list = LISTS[cat];
            for (int i = 0; i < list.length; i++) {
                if (in(mx, my, gx(i) + cw() - 20, gy(i) + 2, 18, 18)) { edit = list[i]; return true; }
                if (in(mx, my, gx(i), gy(i), cw(), ch())) { list[i].on = !list[i].on; return true; }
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
            int rx = left() + 160, rw = pw() - 170, half = rw / 2 - 2;
            if (edit == Fx.SKY) {
                for (int i = 0; i < Config.COLORS.length; i++) {
                    if (in(mx, my, cardX(i, 4), skyY(i), rw / 4 - 4, 38)) { edit.color = i; return true; }
                }
            } else {
                for (int i = 0; i < edit.styles.length; i++) {
                    if (in(mx, my, cardX(i, 3), top() + 28 + (i / 3) * 50, rw / 3 - 4, 47)) { edit.style = i; return true; }
                }
                for (int i = 0; i < 12; i++) {
                    if (in(mx, my, rx + i * (rw / 12), top() + 131, rw / 12, 16)) { edit.color = i; return true; }
                }
            }
            if (in(mx, my, rx, top() + 154, half, 18)) {
                if (edit == Fx.SKY) edit.style = Math.floorMod(edit.style + d, edit.styles.length);
                else edit.size = Math.floorMod(edit.size + d, Config.SIZES.length);
                return true;
            }
            if (in(mx, my, rx + half + 4, top() + 154, half, 18)) { edit.speed = Math.floorMod(edit.speed + d, Config.SPEEDS.length); return true; }
            if (in(mx, my, left() + 10, bottom(), 142, 18)) { edit.on = !edit.on; return true; }
            if (in(mx, my, rx, bottom(), rw, 18)) { edit = null; return true; }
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
