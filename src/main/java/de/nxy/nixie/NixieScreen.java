package de.nxy.nixie;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.ArrayList;
import java.util.List;

/**
 * Das NXY-Menü (Rechte Shift): links Kategorien und Module, rechts die Einstellungen des gewählten Moduls.
 * Die Buttons sind unsichtbar, die Optik wird darüber gezeichnet.
 */
public final class NixieScreen extends Screen {
    private static final int K_SELECT = 0, K_TOGGLE = 1, K_STATUS = 2, K_OPTION = 3, K_KEY = 4, K_CLEAR = 5;

    private static Feature.Category selected = Feature.Category.HUD;
    private static Feature selFeature = null;

    private record Box(int x, int y, int w, int h, int kind, Feature feature) {}

    private final List<Box> boxes = new ArrayList<>();
    private final List<int[]> catRects = new ArrayList<>();
    private final long openedAt = System.currentTimeMillis();
    private int scrollRows = 0;
    private int px, py, pw, ph, listX, listY, listW, listH, panelX, panelY, panelW, hintY;

    public NixieScreen() {
        super(Text.literal("NXY Menü"));
    }

    private void activate(Feature f) {
        if (f.isAction()) {
            f.runAction();
            if (f.closesScreen && client != null) client.setScreen(null);
        } else {
            f.toggle();
        }
    }

    @Override
    protected void init() {
        clearChildren();
        boxes.clear();
        catRects.clear();

        pw = Math.min(width - 16, 500);
        ph = Math.min(height - 16, 270);
        px = (width - pw) / 2;
        py = (height - ph) / 2;

        // Kategorien
        Feature.Category[] cats = Feature.Category.values();
        int step = Math.max(18, Math.min(24, (ph - 70) / cats.length));
        for (int i = 0; i < cats.length; i++) {
            final Feature.Category c = cats[i];
            int bx = px + 8;
            int by = py + 46 + i * step;
            int bw = 70;
            int bh = step - 3;
            catRects.add(new int[]{bx, by, bw, bh, i});
            addDrawableChild(ButtonWidget.builder(Text.empty(), b -> {
                selected = c;
                selFeature = null;
                scrollRows = 0;
                KeyBinds.listening = null;
                init();
            }).dimensions(bx, by, bw, bh).build());
        }

        List<Feature> mods = Modules.in(selected);
        if (selFeature == null || selFeature.category != selected) {
            selFeature = mods.isEmpty() ? null : mods.get(0);
        }

        // Modulliste
        listX = px + 84;
        listW = 150;
        listY = py + 54;
        listH = ph - 54 - 22;
        int rowH = 22;
        int rows = Math.max(1, listH / rowH);
        scrollRows = Math.max(0, Math.min(scrollRows, Math.max(0, mods.size() - rows)));
        int end = Math.min(mods.size(), scrollRows + rows);
        for (int i = scrollRows; i < end; i++) {
            final Feature m = mods.get(i);
            int y = listY + (i - scrollRows) * rowH;
            boxes.add(new Box(listX, y, listW - 40, rowH - 2, K_SELECT, m));
            addDrawableChild(ButtonWidget.builder(Text.empty(), b -> {
                selFeature = m;
                KeyBinds.listening = null;
                init();
            }).dimensions(listX, y, listW - 40, rowH - 2).build());

            boxes.add(new Box(listX + listW - 38, y, 38, rowH - 2, K_TOGGLE, m));
            addDrawableChild(ButtonWidget.builder(Text.empty(), b -> activate(m))
                    .dimensions(listX + listW - 38, y, 38, rowH - 2).build());
        }

        // Einstellungen rechts
        panelX = listX + listW + 8;
        panelY = py + 54;
        panelW = px + pw - 8 - panelX;
        hintY = panelY + 60;
        if (selFeature != null) {
            final Feature f = selFeature;
            int by = panelY + 54;

            boxes.add(new Box(panelX, by, panelW, 22, K_STATUS, f));
            addDrawableChild(ButtonWidget.builder(Text.empty(), b -> activate(f))
                    .dimensions(panelX, by, panelW, 22).build());
            by += 26;

            if (f.cycle != null) {
                boxes.add(new Box(panelX, by, panelW, 22, K_OPTION, f));
                addDrawableChild(ButtonWidget.builder(Text.empty(), b -> f.cycle.run())
                        .dimensions(panelX, by, panelW, 22).build());
                by += 26;
            }

            boxes.add(new Box(panelX, by, panelW - 26, 22, K_KEY, f));
            addDrawableChild(ButtonWidget.builder(Text.empty(), b -> {
                KeyBinds.listening = KeyBinds.listening == f ? null : f;
            }).dimensions(panelX, by, panelW - 26, 22).build());

            boxes.add(new Box(panelX + panelW - 22, by, 22, 22, K_CLEAR, f));
            addDrawableChild(ButtonWidget.builder(Text.empty(), b -> {
                f.setKey(0);
                KeyBinds.listening = null;
            }).dimensions(panelX + panelW - 22, by, 22, 22).build());
            hintY = by + 28;
        }
    }

    @Override
    public void removed() {
        KeyBinds.listening = null;
        super.removed();
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (mouseX >= listX && mouseX <= listX + listW && mouseY >= listY && mouseY <= listY + listH) {
            scrollRows += verticalAmount < 0 ? 1 : -1;
            init();
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    private List<String> wrap(String text, int maxW) {
        List<String> out = new ArrayList<>();
        StringBuilder line = new StringBuilder();
        for (String word : text.split(" ")) {
            String test = line.length() == 0 ? word : line + " " + word;
            if (textRenderer.getWidth(test) > maxW && line.length() > 0) {
                out.add(line.toString());
                line = new StringBuilder(word);
            } else {
                line = new StringBuilder(test);
            }
        }
        if (line.length() > 0) out.add(line.toString());
        return out;
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        float t = Math.min(1f, (System.currentTimeMillis() - openedAt) / 280f);
        t = 1f - (1f - t) * (1f - t);
        int accent = Settings.accent();

        // Abdunkeln
        ctx.fill(0, 0, width, height, ((int) (t * 0x70)) << 24);

        // Panel mit Glow
        rr(ctx, px - 2, py - 2, pw + 4, ph + 4, Settings.withAlpha(accent, (int) (70 * t)));
        rr(ctx, px, py, pw, ph, 0xF2100E17);
        ctx.fillGradient(px + 2, py + 2, px + pw - 2, py + 38, Settings.withAlpha(accent, 80), 0x00000000);

        // Kopfzeile
        ctx.drawTextWithShadow(textRenderer, Text.literal("NXY MENÜ").formatted(Formatting.BOLD), px + 12, py + 9, accent);
        ctx.drawTextWithShadow(textRenderer, Nixie.NAME + " " + Nixie.VERSION + "  •  Minecraft 1.21.11", px + 12, py + 22, 0xFF9C96AE);
        String ip = Nixie.SERVER_IP;
        ctx.drawTextWithShadow(textRenderer, Text.literal(Nixie.SERVER_NAME).formatted(Formatting.BOLD),
                px + pw - 12 - textRenderer.getWidth(Nixie.SERVER_NAME), py + 9, accent);
        ctx.drawTextWithShadow(textRenderer, ip, px + pw - 12 - textRenderer.getWidth(ip), py + 22, 0xFFFFFFFF);
        ctx.fill(px + 2, py + 38, px + 2 + (int) ((pw - 4) * t), py + 39, accent);

        // Seitenleiste + Trennlinie
        rr(ctx, px + 6, py + 44, 74, ph - 50, 0x55000000);
        ctx.fill(panelX - 5, py + 46, panelX - 4, py + ph - 8, Settings.withAlpha(accent, 60));

        // Titel Modulliste
        List<Feature> mods = Modules.in(selected);
        int enabledCount = 0;
        for (Feature f : mods) if (f.isEnabled()) enabledCount++;
        ctx.drawTextWithShadow(textRenderer, "MODULE  •  " + enabledCount + "/" + mods.size() + " aktiv", listX, py + 43, 0xFFFFFFFF);

        // Einstellungen: Titel + Beschreibung
        String hovered = null;
        if (selFeature != null) {
            ctx.drawTextWithShadow(textRenderer, "EINSTELLUNGEN", panelX, py + 43, 0xFF9C96AE);
            ctx.drawTextWithShadow(textRenderer, Text.literal(selFeature.name).formatted(Formatting.BOLD), panelX, panelY, accent);
            List<String> lines = wrap(selFeature.description, panelW);
            for (int i = 0; i < Math.min(3, lines.size()); i++) {
                ctx.drawTextWithShadow(textRenderer, lines.get(i), panelX, panelY + 14 + i * 10, 0xFFB4AEC4);
            }
        }

        // Echte Buttons (werden gleich überzeichnet)
        super.render(ctx, mouseX, mouseY, delta);

        // Kategorien
        Feature.Category[] cats = Feature.Category.values();
        for (int[] r : catRects) {
            Feature.Category c = cats[r[4]];
            boolean sel = c == selected;
            boolean hover = inside(mouseX, mouseY, r[0], r[1], r[2], r[3]);
            rr(ctx, r[0], r[1], r[2], r[3], sel ? Settings.withAlpha(accent, 150) : hover ? 0xFF2A2538 : 0xFF1A1724);
            if (sel) ctx.fill(r[0], r[1] + 3, r[0] + 2, r[1] + r[3] - 3, 0xFFFFFFFF);
            ctx.drawTextWithShadow(textRenderer, c.label, r[0] + 8, r[1] + (r[3] - 8) / 2, sel ? 0xFFFFFFFF : 0xFFC9C4D8);
        }

        // Boxen
        for (Box b : boxes) {
            boolean hover = inside(mouseX, mouseY, b.x(), b.y(), b.w(), b.h());
            Feature m = b.feature();
            switch (b.kind()) {
                case K_SELECT -> {
                    boolean sel = m == selFeature;
                    rr(ctx, b.x(), b.y(), b.w(), b.h(), sel ? Settings.withAlpha(accent, 110) : hover ? 0xFF2A2538 : 0xFF1C1829);
                    boolean on = m.isEnabled();
                    ctx.fill(b.x() + 4, b.y() + 7, b.x() + 8, b.y() + 11, m.isAction() ? accent : on ? 0xFF4ADE80 : 0xFF4A4558);
                    ctx.drawTextWithShadow(textRenderer, textRenderer.trimToWidth(m.name, b.w() - 18), b.x() + 13, b.y() + 6, 0xFFFFFFFF);
                    if (hover) hovered = m.description;
                }
                case K_TOGGLE -> {
                    boolean on = m.isEnabled();
                    String s = m.isAction() ? "START" : on ? "AN" : "AUS";
                    rr(ctx, b.x(), b.y(), b.w(), b.h(), hover ? 0xFF332D47 : 0xFF241F34);
                    ctx.drawCenteredTextWithShadow(textRenderer, s, b.x() + b.w() / 2, b.y() + 6,
                            m.isAction() ? accent : on ? 0xFF4ADE80 : 0xFF8E88A0);
                }
                case K_STATUS -> {
                    boolean on = m.isEnabled();
                    rr(ctx, b.x(), b.y(), b.w(), b.h(), hover ? 0xFF2F2A42 : 0xFF241F34);
                    if (on) rr(ctx, b.x(), b.y(), b.w(), b.h(), Settings.withAlpha(accent, 70));
                    String s = m.isAction() ? "Starten" : on ? "Modul ist AN  (klicken = ausschalten)" : "Modul ist AUS  (klicken = einschalten)";
                    ctx.drawCenteredTextWithShadow(textRenderer, textRenderer.trimToWidth(s, b.w() - 8), b.x() + b.w() / 2, b.y() + 7,
                            m.isAction() ? accent : on ? 0xFF4ADE80 : 0xFFC9C4D8);
                }
                case K_OPTION -> {
                    rr(ctx, b.x(), b.y(), b.w(), b.h(), hover ? 0xFF2F2A42 : 0xFF241F34);
                    String s = "Option: " + m.valueLabel.get();
                    ctx.drawCenteredTextWithShadow(textRenderer, textRenderer.trimToWidth(s, b.w() - 8), b.x() + b.w() / 2, b.y() + 7, accent);
                    if (hover) hovered = "Klick = nächste Option";
                }
                case K_KEY -> {
                    boolean listening = KeyBinds.listening == m;
                    rr(ctx, b.x(), b.y(), b.w(), b.h(), listening ? Settings.withAlpha(accent, 120) : hover ? 0xFF2F2A42 : 0xFF241F34);
                    String label = m.keyMode == Feature.KeyMode.HOLD ? "Halte-Taste: " : m.keyMode == Feature.KeyMode.PRESS ? "Sende-Taste: " : "Taste: ";
                    String s = listening ? ((System.currentTimeMillis() / 400L) % 2L == 0L ? "Drücke jetzt eine Taste ..." : "Drücke jetzt eine Taste")
                            : label + KeyBinds.keyName(m.getKey());
                    ctx.drawCenteredTextWithShadow(textRenderer, textRenderer.trimToWidth(s, b.w() - 8), b.x() + b.w() / 2, b.y() + 7,
                            listening ? 0xFFFFFFFF : 0xFFE8E5EF);
                    if (hover) hovered = "Klick, dann Taste drücken  •  Entf = löschen  •  Esc = abbrechen";
                }
                case K_CLEAR -> {
                    rr(ctx, b.x(), b.y(), b.w(), b.h(), hover ? 0xFF5A2A32 : 0xFF2E1F26);
                    ctx.drawCenteredTextWithShadow(textRenderer, "X", b.x() + b.w() / 2, b.y() + 7, 0xFFF87171);
                    if (hover) hovered = "Taste entfernen";
                }
                default -> {
                }
            }
        }

        // Hinweis unter den Einstellungen
        if (selFeature != null) {
            String hint = selFeature.keyMode == Feature.KeyMode.HOLD ? "Die Taste musst du gedrückt halten."
                    : selFeature.keyMode == Feature.KeyMode.PRESS ? "Die Taste löst die Aktion aus (Modul muss AN sein)."
                    : selFeature.isAction() ? "Die Taste startet die Aktion sofort."
                    : "Die Taste schaltet das Modul AN/AUS.";
            int yy = hintY;
            for (String l : wrap(hint, panelW)) {
                ctx.drawTextWithShadow(textRenderer, l, panelX, yy, 0xFF7E7893);
                yy += 10;
            }
        }

        // Fußzeile
        String foot = hovered != null ? hovered : "Mausrad = Modulliste scrollen  •  Rechte Shift = schließen";
        ctx.drawTextWithShadow(textRenderer, textRenderer.trimToWidth(foot, pw - 24), px + 12, py + ph - 14,
                hovered != null ? 0xFFFFFFFF : 0xFF7E7893);
    }

    private static boolean inside(int mx, int my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    /** Rechteck mit leicht abgerundeten Ecken. */
    private static void rr(DrawContext ctx, int x, int y, int w, int h, int color) {
        ctx.fill(x + 2, y, x + w - 2, y + h, color);
        ctx.fill(x + 1, y + 1, x + w - 1, y + h - 1, color);
        ctx.fill(x, y + 2, x + w, y + h - 2, color);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
