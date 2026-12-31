package de.abd0.visuals;

import de.abd0.visuals.Config.Fx;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

public class MenuScreen extends Screen {
    private static final int W = 640, H = 360;
    private static final String[] CATS = {"Himmel", "Wetter", "Aura", "Bewegung", "Kosmetik", "Partikel", "Anzeige", "Hintergrund", "Design"};
    private static final Fx[][] GROUPS = {{Fx.SKY}, {Fx.SNOW, Fx.STARS}, {Fx.AURA, Fx.CRYSTALS}, {Fx.TRAIL, Fx.JUMP},
            {Fx.HALO, Fx.WINGS}, {Fx.SPIRAL, Fx.HEARTS}, {Fx.HUD}, {}, {}};

    private static int cat = 0;
    private Fx sel = Fx.SKY;
    private String search = "";
    private int scroll = 0;

    public MenuScreen() {
        super(Text.literal("0Abd0 Visuals"));
    }

    private float zoom() { return Math.min((width - 8f) / W, (height - 8f) / H); }
    private double vx(double x) { return (x - (width - W * zoom()) / 2) / zoom(); }
    private double vy(double y) { return (y - (height - H * zoom()) / 2) / zoom(); }

    private static boolean in(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    /** Eine Karte: Effekt-Stil, Hintergrund oder Design. */
    private record Entry(Fx fx, int index, String name) {}

    private List<Entry> entries() {
        List<Entry> list = new ArrayList<>();
        if (!search.isEmpty()) {
            for (Fx f : Fx.values()) {
                for (int i = 0; i < f.styles.length; i++) {
                    if ((f.label + " " + f.styles[i]).toLowerCase().contains(search.toLowerCase())) list.add(new Entry(f, i, f.styles[i]));
                }
            }
        } else if (cat == 7) {
            for (int i = 0; i < Config.BACKGROUNDS.length; i++) list.add(new Entry(null, i, Config.BACKGROUNDS[i]));
        } else if (cat == 8) {
            for (Config.Design d : Config.Design.values()) list.add(new Entry(null, d.ordinal(), d.label));
        } else {
            for (int i = 0; i < sel.styles.length; i++) list.add(new Entry(sel, i, sel.styles[i]));
        }
        return list;
    }

    private void open(int c) {
        cat = c;
        scroll = 0;
        search = "";
        if (GROUPS[c].length > 0) sel = GROUPS[c][0];
    }

    @Override
    protected void init() {
        if (GROUPS[cat].length > 0 && !List.of(GROUPS[cat]).contains(sel)) sel = GROUPS[cat][0];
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

    private static void box(DrawContext c, int x, int y, int w, int h, int color) {
        c.fill(x + 2, y, x + w - 2, y + h, color);
        c.fill(x, y + 2, x + 2, y + h - 2, color);
        c.fill(x + w - 2, y + 2, x + w, y + h - 2, color);
    }

    private void text(DrawContext c, String t, int x, int y, int color) {
        c.drawTextWithShadow(textRenderer, t, x, y, color);
    }

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        super.render(c, mouseX, mouseY, delta);
        int mx = (int) vx(mouseX), my = (int) vy(mouseY);
        int main = 0xFF000000 | Config.design.main, second = 0xFF000000 | Config.design.second;
        c.getMatrices().pushMatrix();
        c.getMatrices().translate((width - W * zoom()) / 2, (height - H * zoom()) / 2);
        c.getMatrices().scale(zoom(), zoom());

        box(c, -1, -1, W + 2, H + 2, main);
        box(c, 0, 0, W, H, 0xF50A0E20);

        // Seitenleiste
        text(c, "0Abd0", 10, 12, 0xFFFFFFFF);
        text(c, "FX", 10 + textRenderer.getWidth("0Abd0 "), 12, second);
        for (int i = 0; i < CATS.length; i++) {
            int y = 34 + i * 26;
            boolean now = i == cat && search.isEmpty();
            if (now || in(mx, my, 6, y, 94, 22)) box(c, 6, y, 94, 22, now ? 0xFF262066 : 0xFF151B3A);
            if (now) c.fill(6, y + 4, 9, y + 18, second);
            text(c, CATS[i], 16, y + 7, now ? 0xFFFFFFFF : 0xFF8E9AD0);
            boolean active = false;
            for (Fx f : GROUPS[i]) active |= f.on;
            if (active) c.fill(91, y + 9, 95, y + 13, 0xFF30F070);
        }

        // Suche und Zufall
        box(c, 108, 8, 320, 18, 0xFF161E40);
        text(c, search.isEmpty() ? "Suchen … (einfach tippen)" : search + "_", 115, 13, search.isEmpty() ? 0xFF6F7AAE : 0xFFFFFFFF);
        box(c, 434, 8, 60, 18, in(mx, my, 434, 8, 60, 18) ? main : 0xFF222C58);
        c.drawCenteredTextWithShadow(textRenderer, "Zufall", 464, 13, 0xFFFFFFFF);

        // Reiter
        if (search.isEmpty()) {
            for (int i = 0; i < GROUPS[cat].length; i++) {
                Fx f = GROUPS[cat][i];
                box(c, 108 + i * 102, 31, 96, 17, f == sel ? main : 0xFF1A2248);
                c.drawCenteredTextWithShadow(textRenderer, f.label, 156 + i * 102, 36, 0xFFFFFFFF);
            }
        }

        // Karten
        List<Entry> list = entries();
        c.enableScissor(106, 52, 498, H - 6);
        for (int i = 0; i < list.size(); i++) {
            Entry e = list.get(i);
            int x = 108 + (i % 4) * 98, y = 54 + (i / 4) * 102 - scroll;
            if (y > H || y + 96 < 52) continue;
            boolean chosen = e.fx != null ? e.fx.on && e.fx.style == e.index
                    : cat == 7 ? Config.background == e.index : Config.design.ordinal() == e.index;
            boolean hover = in(mx, my, x, y, 92, 96) && my >= 52;
            box(c, x - 1, y - 1, 94, 98, chosen ? second : hover ? main : 0xFF222C58);
            box(c, x, y, 92, 96, 0xFF121838);
            if (e.fx != null) {
                preview(c, e.fx, e.index, e.fx.color, x + 3, y + 3, 86, 76);
            } else if (cat == 7) {
                c.enableScissor(x + 3, y + 3, x + 89, y + 79);
                c.getMatrices().pushMatrix();
                c.getMatrices().translate(x + 3, y + 3);
                if (e.index == 0) c.fillGradient(0, 0, 86, 76, main, 0xFF000000 | Config.design.sky);
                else if (e.index != 9) base(c, e.index, System.currentTimeMillis() / 40, 86, 76, main, second);
                c.getMatrices().popMatrix();
                c.disableScissor();
            } else {
                Config.Design d = Config.Design.values()[e.index];
                c.fillGradient(x + 3, y + 3, x + 89, y + 79, 0xFF000000 | d.main, 0xFF000000 | d.sky);
                c.fill(x + 30, y + 27, x + 62, y + 55, 0xFF000000 | d.second);
            }
            text(c, textRenderer.trimToWidth(e.name, 84), x + 5, y + 84, chosen ? 0xFFFFFFFF : 0xFFC0C8F0);
        }
        c.disableScissor();
        if (list.isEmpty()) text(c, "Nichts gefunden", 110, 60, 0xFF8E9AD0);

        // Rechte Spalte
        box(c, 502, 8, 132, H - 16, 0xFF101634);
        if (cat >= 7 && search.isEmpty()) {
            text(c, "Zum Auswählen", 510, 20, 0xFFC0C8F0);
            text(c, "Karte anklicken", 510, 32, 0xFFC0C8F0);
        } else {
            text(c, textRenderer.trimToWidth(sel.label, 118), 510, 16, second);
            toggle(c, "Aktiv", 34, sel.on);
            toggle(c, "Rainbow", 54, sel.color == Config.COLORS.length - 1);
            if (sel != Fx.SKY) slider(c, "Größe", 78, sel.size, Config.SIZES);
            if (sel != Fx.HUD) slider(c, "Tempo", 110, sel.speed, Config.SPEEDS);
            if (sel == Fx.HALO || sel == Fx.WINGS) text(c, "Sichtbar mit F5", 510, 318, 0xFFFFD060);
            text(c, "Farbe: " + Config.COLORS[sel.color], 510, 146, 0xFFFFFFFF);
            int keep = sel.color;
            for (int i = 0; i < 12; i++) {
                int x = 510 + (i % 6) * 20, y = 158 + (i / 6) * 20;
                sel.color = i;
                box(c, x - 1, y - 1, 18, 18, i == keep ? 0xFFFFFFFF : 0xFF2A3468);
                box(c, x, y, 16, 16, 0xFF000000 | sel.rgb(false));
            }
            sel.color = keep;
            preview(c, sel, sel.style, sel.color, 510, 204, 116, 108);
        }
        box(c, 508, H - 36, 120, 20, in(mx, my, 508, H - 36, 120, 20) ? main : 0xFF222C58);
        c.drawCenteredTextWithShadow(textRenderer, "Zurücksetzen", 568, H - 30, 0xFFFFFFFF);
        c.getMatrices().popMatrix();
    }

    private void toggle(DrawContext c, String name, int y, boolean on) {
        text(c, name, 510, y + 3, 0xFFFFFFFF);
        box(c, 596, y, 30, 14, on ? 0xFF000000 | Config.design.main : 0xFF2A3468);
        box(c, on ? 614 : 598, y + 2, 10, 10, 0xFFFFFFFF);
    }

    private void slider(DrawContext c, String name, int y, int value, String[] names) {
        text(c, name, 510, y, 0xFFFFFFFF);
        text(c, names[value], 626 - textRenderer.getWidth(names[value]), y, 0xFF8E9AD0);
        c.fill(510, y + 16, 626, y + 19, 0xFF2A3468);
        int x = 510 + value * 111 / 3;
        c.fill(510, y + 16, x, y + 19, 0xFF000000 | Config.design.main);
        c.fill(x, y + 13, x + 5, y + 22, 0xFFFFFFFF);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mx = vx(click.x()), my = vy(click.y());
        for (int i = 0; i < CATS.length; i++) {
            if (in(mx, my, 6, 34 + i * 26, 94, 22)) { open(i); return true; }
        }
        if (in(mx, my, 434, 8, 60, 18)) {
            List<Entry> list = entries();
            if (!list.isEmpty()) pick(list.get((int) (Math.random() * list.size())));
            return true;
        }
        if (search.isEmpty()) {
            for (int i = 0; i < GROUPS[cat].length; i++) {
                if (in(mx, my, 108 + i * 102, 31, 96, 17)) { sel = GROUPS[cat][i]; scroll = 0; return true; }
            }
        }
        if (in(mx, my, 106, 52, 392, H - 58)) {
            List<Entry> list = entries();
            for (int i = 0; i < list.size(); i++) {
                if (in(mx, my, 108 + (i % 4) * 98, 54 + (i / 4) * 102 - scroll, 92, 96)) { pick(list.get(i)); return true; }
            }
        }
        boolean panel = cat < 7 || !search.isEmpty();
        if (panel && in(mx, my, 510, 34, 116, 16)) { sel.on = !sel.on; return true; }
        if (panel && in(mx, my, 510, 54, 116, 16)) { sel.color = sel.color == Config.COLORS.length - 1 ? 0 : Config.COLORS.length - 1; return true; }
        if (panel && sel != Fx.SKY && in(mx, my, 506, 88, 124, 16)) { sel.size = step(mx); return true; }
        if (panel && sel != Fx.HUD && in(mx, my, 506, 120, 124, 16)) { sel.speed = step(mx); return true; }
        if (panel) {
            for (int i = 0; i < 12; i++) {
                if (in(mx, my, 510 + (i % 6) * 20, 158 + (i / 6) * 20, 18, 18)) { sel.color = i; return true; }
            }
        }
        if (in(mx, my, 508, H - 36, 120, 20)) {
            if (panel) { sel.style = 0; sel.color = 0; sel.size = 1; sel.speed = 1; }
            else if (cat == 7) Config.background = 0;
            else Config.design = Config.Design.NEON;
            return true;
        }
        return super.mouseClicked(click, doubled);
    }

    private static int step(double mx) {
        return Math.max(0, Math.min(3, (int) Math.round((mx - 510) / 37.0)));
    }

    private void pick(Entry e) {
        if (e.fx != null) {
            sel = e.fx;
            e.fx.on = !(e.fx.on && e.fx.style == e.index);
            e.fx.style = e.index;
        } else if (cat == 7) {
            Config.background = e.index;
        } else {
            Config.design = Config.Design.values()[e.index];
        }
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        int max = Math.max(0, (entries().size() + 3) / 4 * 102 - (H - 58));
        scroll = Math.max(0, Math.min(max, scroll - (int) (vertical * 34)));
        return true;
    }

    @Override
    public boolean charTyped(CharInput input) {
        if (search.length() < 24) search += input.asString();
        scroll = 0;
        return true;
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (input.key() == 259 && !search.isEmpty()) {
            search = search.substring(0, search.length() - 1);
            scroll = 0;
            return true;
        }
        return super.keyPressed(input);
    }

    /** Gezeichnetes Beispielbild: Himmel, Boden, Figur und Effekt. */
    private void preview(DrawContext c, Fx f, int style, int color, int x, int y, int w, int h) {
        int keep = f.color;
        f.color = color;
        int a = 0xFF000000 | f.rgb(false), b = 0xFF000000 | f.rgb(true);
        f.color = keep;
        double t = System.currentTimeMillis() / 600.0 * f.rate();
        if (f == Fx.SKY) {
            // nur der Himmel, ohne Figur und Boden
            c.drawTexture(RenderPipelines.GUI_TEXTURED, SkyDome.texture(style), x, y, 300, 60, w, h,
                    Math.min(1200, w * 440 / Math.max(1, h)), 440, 2048, 1024, a);
            return;
        }
        int cx = x + w / 2, ground = y + h - h / 5, u = Math.max(1, h / 40);
        c.enableScissor(x, y, x + w, y + h);
        int sky = 0xFF101830;
        if (f == Fx.SKY) {
            c.drawTexture(RenderPipelines.GUI_TEXTURED, SkyDome.texture(style), x, y, 200, 40, w, ground - y,
                    512, 220, 1024, 512, a);
        } else {
            c.fillGradient(x, y, x + w, ground, sky, 0xFF283458);
        }
        if (f != Fx.SKY) c.fill(x + w / 8, y + h / 8, x + w / 8 + u * 9, y + h / 8 + u * 2, 0x90FFFFFF);
        for (int bx = x; bx < x + w; bx += 16) {
            tex(c, "block/grass_block_side", bx, ground, 16, 0xFFFFFFFF);
            tex(c, "block/dirt", bx, ground + 16, 16, 0xFFFFFFFF);
        }
        {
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
                    if (style >= 3) {
                        tex(c, style == 3 ? "particle/flame" : "particle/soul_fire_flame", cx + (int) (Math.cos(g) * u * 9) - 4,
                                ground + (int) (Math.sin(g) * u * 2) - 6, 7 + s, 0xFFFFFFFF);
                        continue;
                    }
                    dot(c, cx + (int) (Math.cos(g) * u * 9), ground + (int) (Math.sin(g) * u * 2) - lift, s, i % 2 == 0 ? a : b);
                    if (style == 1) dot(c, cx + (int) (Math.cos(g) * u * 6), ground - u * 8 + (int) (Math.sin(g) * u * 2), s, b);
                }
            }
            case CRYSTALS -> {
                int n = new int[]{3, 5, 8, 12}[style];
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
                String[] names = {"generic_7", "flame", "heart", "glitter_7", "soul_fire_flame", "note", "cherry_0", "spark_7"};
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
                    if (style == 3) { if (i % 3 == 0) tex(c, "particle/heart", cx + (int) (Math.cos(g) * r), ground + (int) (Math.sin(g) * r / 4) - 4, 8, 0xFFFFFFFF); continue; }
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
                if (style == 3) c.fill(x + 3, y + 3, x + w - 3, y + 39, 0xC0000000);
                if (style == 3) c.drawTextWithShadow(textRenderer, "Ping 24", x + 8, y + 17, 0xFFFFFFFF);
                if (style == 3) c.drawTextWithShadow(textRenderer, "XYZ 0 64 0", x + 8, y + 29, 0xFFFFFFFF);
                if (style < 2) c.fill(x + 3, y + 3, x + w - 3, y + 15, 0xC0000000);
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

    @Override
    public void removed() {
        Config.save();
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
