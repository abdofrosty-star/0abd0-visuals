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
import java.util.ArrayList;
import java.util.List;

public class MenuScreen extends Screen {
    private static final int W = 640, H = 360;
    private static final String[] CATS = {"Himmel", "Wetter", "Aura", "Spur", "Sprung", "Kill-Effekte", "Kosmetik", "Partikel", "Anzeige", "Hintergrund", "Design"};
    private static final int BG = 9, DESIGN = 10;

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
                for (int i = 0; i < f.count(); i++) {
                    if ((f.label + " " + f.name(i)).toLowerCase().contains(search.toLowerCase())) list.add(new Entry(f, i, f.name(i)));
                }
            }
        } else if (cat == BG) {
            for (int i = 0; i < Config.BACKGROUNDS.length; i++) list.add(new Entry(null, i, Config.BACKGROUNDS[i]));
        } else if (cat == DESIGN) {
            for (Config.Design d : Config.Design.values()) list.add(new Entry(null, d.ordinal(), d.label));
        } else {
            for (int i = 0; i < sel.count(); i++) list.add(new Entry(sel, i, sel.name(i)));
        }
        return list;
    }

    private void open(int c) {
        cat = c;
        scroll = 0;
        search = "";
        if (c < BG) sel = Fx.values()[c];
    }

    @Override
    protected void init() {
        if (cat < BG) sel = Fx.values()[cat];
    }

    private static Identifier bgTexture(int i) {
        return Identifier.of("abd0visuals", "textures/bg/" + i + ".png");
    }

    @Override
    public void renderBackground(DrawContext c, int mouseX, int mouseY, float delta) {
        c.drawTexture(RenderPipelines.GUI_TEXTURED, bgTexture(Config.background), 0, 0, 0, 0, width, height, 640, 360, 640, 360);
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
            if (i < BG) active = Fx.values()[i].on;
            if (active) c.fill(91, y + 9, 95, y + 13, 0xFF30F070);
        }

        // Suche und Zufall
        box(c, 108, 8, 320, 18, 0xFF161E40);
        text(c, search.isEmpty() ? "Suchen … (einfach tippen)" : search + "_", 115, 13, search.isEmpty() ? 0xFF6F7AAE : 0xFFFFFFFF);
        box(c, 434, 8, 60, 18, in(mx, my, 434, 8, 60, 18) ? main : 0xFF222C58);
        c.drawCenteredTextWithShadow(textRenderer, "Zufall", 464, 13, 0xFFFFFFFF);

        if (search.isEmpty()) text(c, CATS[cat] + "  (" + entries().size() + ")", 110, 35, second);

        // Karten
        List<Entry> list = entries();
        c.enableScissor(106, 52, 498, H - 6);
        for (int i = 0; i < list.size(); i++) {
            Entry e = list.get(i);
            int x = 108 + (i % 4) * 98, y = 54 + (i / 4) * 102 - scroll;
            if (y > H || y + 96 < 52) continue;
            boolean chosen = e.fx != null ? e.fx.on && e.fx.style == e.index
                    : cat == BG ? Config.background == e.index : Config.design.ordinal() == e.index;
            boolean hover = in(mx, my, x, y, 92, 96) && my >= 52;
            box(c, x - 1, y - 1, 94, 98, chosen ? second : hover ? main : 0xFF222C58);
            box(c, x, y, 92, 96, 0xFF121838);
            if (e.fx != null) {
                preview(c, e.fx, e.index, e.fx.color, x + 3, y + 3, 86, 76);
            } else if (cat == BG) {
                c.drawTexture(RenderPipelines.GUI_TEXTURED, bgTexture(e.index), x + 3, y + 3, 0, 0, 86, 76, 640, 360, 640, 360);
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
        if (cat >= BG && search.isEmpty()) {
            text(c, "Zum Auswählen", 510, 20, 0xFFC0C8F0);
            text(c, "Karte anklicken", 510, 32, 0xFFC0C8F0);
        } else {
            text(c, textRenderer.trimToWidth(sel.label, 118), 510, 16, second);
            toggle(c, "Aktiv", 34, sel.on);
            toggle(c, "Rainbow", 54, sel.color == Config.COLORS.length - 1);
            if (sel != Fx.SKY) slider(c, "Größe", 78, sel.size, Config.SIZES);
            if (sel != Fx.HUD) slider(c, "Tempo", 110, sel.speed, Config.SPEEDS);
            if (sel == Fx.COSMETIC) text(c, "Sichtbar mit F5", 510, 192, 0xFFFFD060);
            if (sel == Fx.KILL) text(c, "Bei deinen Kills", 510, 192, 0xFFFFD060);
            text(c, "Farbe: " + Config.COLORS[sel.color], 510, 146, 0xFFFFFFFF);
            int keep = sel.color;
            for (int i = 0; i < 12; i++) {
                int x = 510 + (i % 6) * 20, y = 158 + (i / 6) * 20;
                sel.color = i;
                box(c, x - 1, y - 1, 18, 18, i == keep ? 0xFFFFFFFF : 0xFF2A3468);
                box(c, x, y, 16, 16, 0xFF000000 | sel.rgb(sel.style, 0));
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
        if (in(mx, my, 106, 52, 392, H - 58)) {
            List<Entry> list = entries();
            for (int i = 0; i < list.size(); i++) {
                if (in(mx, my, 108 + (i % 4) * 98, 54 + (i / 4) * 102 - scroll, 92, 96)) { pick(list.get(i)); return true; }
            }
        }
        boolean panel = cat < BG || !search.isEmpty();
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
            else if (cat == BG) Config.background = 0;
            else Config.design = Config.Design.D0;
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
            if (!search.isEmpty()) cat = e.fx.ordinal();
        } else if (cat == BG) {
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

    /** Vorschaubild: dieselben Formen und Bilder wie im Spiel. */
    private void preview(DrawContext c, Fx f, int style, int color, int x, int y, int w, int h) {
        if (f == Fx.SKY) {
            int keepSky = f.color;
            f.color = color;
            c.drawTexture(RenderPipelines.GUI_TEXTURED, SkyDome.texture(style), x, y, 300, 60, w, h,
                    Math.min(1200, w * 440 / Math.max(1, h)), 440, 2048, 1024, 0xFF000000 | f.rgb(style, 0));
            f.color = keepSky;
            return;
        }
        int keep = f.color;
        f.color = color;
        double seconds = (System.currentTimeMillis() % 3600000L) / 1000.0;
        c.enableScissor(x, y, x + w, y + h);
        c.fillGradient(x, y, x + w, y + h, 0xFF0C1230, 0xFF2A3C6E);
        if (f == Fx.HUD) {
            int layout = style % 5;
            String[] sample = {"144 FPS | XYZ", "144 FPS", "Info-Box", "XYZ 0 64 0"};
            int main = 0xFF000000 | (layout == 4 ? f.rgb(style, 0) : Config.design.main);
            if (layout != 2) c.fill(x + 3, y + h / 3, x + w - 3, y + h / 3 + 16, 0xD0000000);
            if (layout == 0 || layout == 4) c.fill(x + 3, y + h / 3, x + 5, y + h / 3 + 16, main);
            if (layout == 1) {
                c.fill(x + 3, y + h / 3, x + w - 3, y + h / 3 + 1, main);
                c.fill(x + 3, y + h / 3 + 15, x + w - 3, y + h / 3 + 16, main);
            }
            c.drawTextWithShadow(textRenderer, sample[style / 5], x + 8, y + h / 3 + 4, layout == 4 ? main : 0xFFFFFFFF);
        } else {
            boolean weather = f == Fx.WEATHER;
            double unit = weather ? h / 8.0 : h / (f == Fx.KILL ? 5.0 : 3.4);
            int cx = x + w / 2, ground = y + h - h / 7;
            if (!weather) {
                for (int bx = x; bx < x + w; bx += 16) tex(c, "block/grass_block_side", bx, ground, 16, 0xFFFFFFFF);
                int u = Math.max(1, (int) (unit / 9));
                c.fill(cx - u * 2, ground - u * 16, cx + u * 2, ground - u * 12, 0xFFD8A880);
                c.fill(cx - u * 3, ground - u * 12, cx + u * 3, ground - u * 5, 0xFF3060B0);
                c.fill(cx - u * 2, ground - u * 5, cx + u * 2, ground, 0xFF252550);
            }
            Effects.Sink sink = (sprite, px, py, pz, size, rgb) -> {
                int s = Math.max(3, (int) (size * unit * (weather ? 2.5 : 1.3)));
                // leicht schraeg von vorne gesehen
                int sx = cx + (int) ((px * 0.9 + pz * 0.4) * unit), sy = ground - (int) ((py - pz * 0.2 + px * 0.05) * unit);
                c.drawTexture(RenderPipelines.GUI_TEXTURED, Identifier.of("abd0visuals", "textures/fx/" + sprite + ".png"),
                        sx - s / 2, sy - s / 2, 0, 0, s, s, 16, 16, 16, 16, 0xFF000000 | rgb);
            };
            if (weather) Effects.weather(style, seconds, 0, 0, 4, 8, 40, sink);
            else if (f == Fx.JUMP || f == Fx.KILL) Effects.burst(f, style, (seconds * f.rate() * 0.7) % 1, sink);
            else if (f == Fx.TRAIL) {
                for (int i = 0; i < 12; i++) {
                    int id = (int) (seconds * 10 * f.rate()) - i;
                    Effects.trail(style, id, i / 12.0, sink);
                    c.getMatrices().translate((float) (-unit * 0.14), 0f);
                }
                c.getMatrices().translate((float) (unit * 0.14 * 12), 0);
            } else Effects.around(f, style, seconds, sink);
        }
        c.disableScissor();
        f.color = keep;
    }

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
