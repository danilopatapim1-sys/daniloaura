package com.danilo.client.gui;

import com.danilo.client.module.Config;
import com.danilo.client.module.Module;
import com.danilo.client.module.Modules;
import com.danilo.client.module.Setting;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;

public class SettingsScreen extends Screen {
    private static final int ROW = 26, PW = 340, PICK_H = 92;
    private static final int SV_W = 140, SV_H = 76, HUE_W = 14;
    private static final int[] PALETTE = {
            0xFFFFFF, 0xFF4D4D, 0xFF9A3C, 0xFFD93D, 0x9BE564, 0x3DDC84,
            0x35D0BA, 0x4DA3FF, 0x7C6CFF, 0xC77DFF, 0xFF6FB5, 0x8A8F98};

    private final Screen parent;
    private final Module mod;
    private final long openTime = System.currentTimeMillis();
    private Setting dragging;            // slider sendo arrastado
    private Setting open;                // seletor de cor aberto
    private float ph, ps, pv;            // cor do seletor em HSV
    private int pickDrag = 0;            // 1 = quadrado SV, 2 = barra de hue
    private double scroll = 0;
    private String toast = "";
    private long toastAt = 0;

    public SettingsScreen(Screen parent, Module mod) {
        super(Text.literal(mod.name));
        this.parent = parent;
        this.mod = mod;
    }

    private boolean hasEnable() { return mod != Modules.THEME; }
    private int rowCount() { return (hasEnable() ? 1 : 0) + mod.settings.size(); }
    private Setting settingAt(int row) {
        int idx = row - (hasEnable() ? 1 : 0);
        return idx < 0 ? null : mod.settings.get(idx);
    }
    private int rowHeight(int row) { return ROW + (settingAt(row) != null && settingAt(row) == open ? PICK_H : 0); }
    private int contentY(int row) { int y = 0; for (int i = 0; i < row; i++) y += rowHeight(i); return y; }

    private int px() { return (width - PW) / 2; }
    private int top() { return 48; }
    private int bottom() { return height - 40; }
    private int rowY(int row) { return top() + 6 + contentY(row) - (int) scroll; }
    private int sliderX() { return px() + 150; }
    private int sliderW() { return 120; }
    private int maxScroll() { return Math.max(0, contentY(rowCount()) + 12 - (bottom() - top())); }

    private static boolean in(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private void say(String s) { toast = s; toastAt = System.currentTimeMillis(); }

    // ---------- cores ----------
    private void openPicker(Setting s) {
        open = s;
        loadHsv(s.rgb());
    }

    private void loadHsv(int rgb) {
        float r = ((rgb >> 16) & 255) / 255f, g = ((rgb >> 8) & 255) / 255f, b = (rgb & 255) / 255f;
        float max = Math.max(r, Math.max(g, b)), min = Math.min(r, Math.min(g, b));
        float d = max - min, h;
        if (d < 1e-6f) h = ph;                       // cinza: mantem o hue que estava
        else if (max == r) h = ((g - b) / d % 6f) / 6f;
        else if (max == g) h = ((b - r) / d + 2f) / 6f;
        else h = ((r - g) / d + 4f) / 6f;
        if (h < 0) h += 1f;
        ph = h;
        ps = max <= 0f ? 0f : d / max;
        pv = max;
    }

    private void applyHsv() {
        if (open != null) open.set(MathHelper.hsvToRgb(ph, ps, pv) & 0xFFFFFF);
    }

    private int pickX() { return px() + 10; }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        float ease = Ui.ease(openTime, 250f);
        Ui.background(ctx, width, height, mx, my, 1f, true);
        int accent = Ui.accent();
        int pa = Math.max(Ui.panelAlpha(), 60);
        int top = 12 + (int) ((1f - ease) * 14);
        Ui.rrect(ctx, px() - 10, top, PW + 20, height - 12 - top, Ui.argb(pa, 0x0A0C10));
        Ui.rborder(ctx, px() - 10, top, PW + 20, height - 12 - top, 0x33FFFFFF);
        ctx.fill(px() - 8, top, px() + PW + 8, top + 2, accent);
        ctx.drawCenteredTextWithShadow(textRenderer, mod.name, width / 2, top + 14, accent);

        scroll = Math.max(0, Math.min(scroll, maxScroll()));
        ctx.enableScissor(px() - 10, top(), px() + PW + 10, bottom());

        for (int row = 0; row < rowCount(); row++) {
            int y = rowY(row);
            if (y + rowHeight(row) < top() || y > bottom()) continue;
            Setting s = settingAt(row);
            boolean hov = in(mx, my, px(), y, PW, ROW - 2) && my >= top() && my <= bottom();
            if (hov) ctx.fill(px(), y, px() + PW, y + ROW - 2, 0x14FFFFFF);

            if (s == null) {
                ctx.drawText(textRenderer, "Ativado", px() + 10, y + 7, 0xFFFFFFFF, true);
                drawToggle(ctx, px() + PW - 70, y, mod.enabled);
                continue;
            }
            if (s.action) {
                boolean hb = in(mx, my, px() + 8, y + 2, PW - 16, ROW - 6);
                Ui.rrect(ctx, px() + 8, y + 2, PW - 16, ROW - 6, hb ? Ui.argb(0xE0, accent) : Ui.argb(0x99, accent));
                ctx.drawCenteredTextWithShadow(textRenderer, s.name, px() + PW / 2, y + 8, 0xFFFFFFFF);
                continue;
            }
            ctx.drawText(textRenderer, s.name, px() + 10, y + 7, 0xFFD6D9DE, true);
            if (s.bool) {
                drawToggle(ctx, px() + PW - 70, y, s.b());
            } else if (s.color) {
                int sx = px() + PW - 112;
                Ui.rrect(ctx, sx, y + 4, 36, 16, 0xFF000000 | s.rgb());
                Ui.rborder(ctx, sx, y + 4, 36, 16, open == s ? accent : 0x88FFFFFF);
                ctx.drawText(textRenderer, s.display(), sx + 44, y + 8, 0xFFB0B5BE, false);
            } else {
                int sx = sliderX(), sw = sliderW();
                ctx.fill(sx, y + 9, sx + sw, y + 13, 0x66000000);
                double frac = (s.value - s.min) / (s.max - s.min);
                int fx = (int) (sx + sw * frac);
                ctx.fill(sx, y + 9, fx, y + 13, accent);
                Ui.rrect(ctx, fx - 3, y + 5, 6, 12, dragging == s ? 0xFFFFC27A : 0xFFFFFFFF);
                ctx.drawText(textRenderer, s.display(), sx + sw + 10, y + 7, 0xFFFFFFFF, true);
            }
            if (s == open) drawPicker(ctx, mx, my, y + ROW);
        }
        ctx.disableScissor();

        if (!toast.isEmpty() && System.currentTimeMillis() - toastAt < 2500) {
            ctx.drawCenteredTextWithShadow(textRenderer, toast, width / 2, height - 46, 0xFF86D12B);
        }
        int bx = width / 2 - 40, by = height - 32;
        boolean hov = in(mx, my, bx, by, 80, 20);
        Ui.rrect(ctx, bx, by, 80, 20, hov ? accent : Ui.argb(Math.min(255, pa + 80), 0x262A31));
        ctx.drawCenteredTextWithShadow(textRenderer, "Voltar", width / 2, by + 6, 0xFFFFFFFF);
    }

    private void drawPicker(DrawContext ctx, int mx, int my, int y0) {
        int x0 = pickX(), y = y0 + 4;
        // quadrado de saturacao (esquerda -> direita) e brilho (cima -> baixo)
        for (int cx = 0; cx < SV_W; cx += 2) {
            float sat = cx / (float) (SV_W - 1);
            int topC = 0xFF000000 | MathHelper.hsvToRgb(ph, sat, 1f);
            ctx.fillGradient(x0 + cx, y, x0 + Math.min(SV_W, cx + 2), y + SV_H, topC, 0xFF000000);
        }
        Ui.rborder(ctx, x0 - 1, y - 1, SV_W + 2, SV_H + 2, 0x88FFFFFF);
        int mx1 = x0 + Math.round(ps * (SV_W - 1)), my1 = y + Math.round((1f - pv) * (SV_H - 1));
        ctx.fill(mx1 - 3, my1 - 3, mx1 + 4, my1 + 4, 0xFF000000);
        ctx.fill(mx1 - 2, my1 - 2, mx1 + 3, my1 + 3, 0xFFFFFFFF);
        ctx.fill(mx1 - 1, my1 - 1, mx1 + 2, my1 + 2, 0xFF000000 | open.rgb());

        // barra de hue
        int hx = x0 + SV_W + 10;
        for (int i = 0; i < 6; i++) {
            int c1 = 0xFF000000 | MathHelper.hsvToRgb(i / 6f, 1f, 1f);
            int c2 = 0xFF000000 | MathHelper.hsvToRgb((i + 1) / 6f % 1f, 1f, 1f);
            int ya = y + Math.round(i * SV_H / 6f), yb = y + Math.round((i + 1) * SV_H / 6f);
            ctx.fillGradient(hx, ya, hx + HUE_W, yb, c1, c2);
        }
        Ui.rborder(ctx, hx - 1, y - 1, HUE_W + 2, SV_H + 2, 0x88FFFFFF);
        int hy = y + Math.round(ph * (SV_H - 1));
        ctx.fill(hx - 3, hy - 1, hx + HUE_W + 3, hy + 2, 0xFF000000);
        ctx.fill(hx - 2, hy, hx + HUE_W + 2, hy + 1, 0xFFFFFFFF);

        // paleta
        int gx = hx + HUE_W + 12;
        for (int i = 0; i < PALETTE.length; i++) {
            int sx = gx + (i % 4) * 18, sy = y + (i / 4) * 18;
            boolean hv = in(mx, my, sx, sy, 16, 16);
            Ui.rrect(ctx, sx, sy, 16, 16, 0xFF000000 | PALETTE[i]);
            Ui.rborder(ctx, sx, sy, 16, 16, hv ? 0xFFFFFFFF : 0x55FFFFFF);
        }
        // botoes
        String[] names = {"Copiar", "Colar", "Padrão"};
        for (int i = 0; i < 3; i++) {
            int bx = gx + i * 46 - 0, by = y + 58;
            if (i == 0) bx = gx;
            boolean hv = in(mx, my, bx, by, 42, 16);
            Ui.rrect(ctx, bx, by, 42, 16, hv ? 0xCC3A404A : 0x99262A31);
            ctx.drawCenteredTextWithShadow(textRenderer, names[i], bx + 21, by + 4, 0xFFFFFFFF);
        }
    }

    private void drawToggle(DrawContext ctx, int x, int y, boolean on) {
        Ui.rrect(ctx, x, y + 2, 60, 18, on ? 0xE086D12B : 0x99262A31);
        ctx.drawCenteredTextWithShadow(textRenderer, on ? "ON" : "OFF", x + 30, y + 7, on ? 0xFFFFFFFF : 0xFF9A9FA8);
    }

    private void applySlider(Setting s, double mx) {
        double frac = (mx - sliderX()) / sliderW();
        frac = Math.max(0, Math.min(1, frac));
        s.set(s.min + frac * (s.max - s.min));
    }

    private void pickAt(double mx, double my, int y0) {
        int x0 = pickX(), y = y0 + 4;
        if (pickDrag == 1) {
            ps = (float) MathHelper.clamp((mx - x0) / (SV_W - 1), 0, 1);
            pv = 1f - (float) MathHelper.clamp((my - y) / (SV_H - 1), 0, 1);
        } else if (pickDrag == 2) {
            ph = (float) MathHelper.clamp((my - y) / (SV_H - 1), 0, 0.999);
        }
        applyHsv();
    }

    private void setHex(String text) {
        if (text == null) { say("Nada para colar."); return; }
        String t = text.trim();
        if (t.startsWith("#")) t = t.substring(1);
        if (t.length() != 6) { say("HEX inválido. Use algo como #FF8800"); return; }
        try {
            int rgb = Integer.parseInt(t, 16);
            open.set(rgb);
            loadHsv(open.rgb());
            say("Cor colada!");
        } catch (NumberFormatException e) {
            say("HEX inválido. Use algo como #FF8800");
        }
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (in(mx, my, width / 2 - 40, height - 32, 80, 20)) { close(); return true; }
        if (my < top() || my > bottom()) return super.mouseClicked(mx, my, button);

        for (int row = 0; row < rowCount(); row++) {
            int y = rowY(row);
            Setting s = settingAt(row);

            if (s != null && s == open) {
                // clique dentro do seletor
                int y0 = y + ROW, x0 = pickX(), py = y0 + 4;
                int hx = x0 + SV_W + 10, gx = hx + HUE_W + 12;
                if (in(mx, my, x0, py, SV_W, SV_H)) { pickDrag = 1; pickAt(mx, my, y0); return true; }
                if (in(mx, my, hx - 2, py, HUE_W + 4, SV_H)) { pickDrag = 2; pickAt(mx, my, y0); return true; }
                for (int i = 0; i < PALETTE.length; i++) {
                    if (in(mx, my, gx + (i % 4) * 18, py + (i / 4) * 18, 16, 16)) {
                        open.set(PALETTE[i]); loadHsv(PALETTE[i]); return true;
                    }
                }
                if (in(mx, my, gx, py + 58, 42, 16)) {
                    client.keyboard.setClipboard(s.display());
                    say("HEX copiado: " + s.display());
                    return true;
                }
                if (in(mx, my, gx + 46, py + 58, 42, 16)) { setHex(client.keyboard.getClipboard()); return true; }
                if (in(mx, my, gx + 92, py + 58, 42, 16)) { open.reset(); loadHsv(open.rgb()); say("Cor padrão restaurada."); return true; }
            }

            if (!in(mx, my, px(), y, PW, ROW)) continue;
            if (s == null) {
                if (in(mx, my, px() + PW - 70, y, 60, 22)) { mod.enabled = !mod.enabled; return true; }
                continue;
            }
            if (s.action) {
                if (s.run != null) { s.run.run(); say("Pronto! Aplicado."); }
                return true;
            }
            if (s.bool) {
                if (in(mx, my, px() + PW - 70, y, 60, 22)) { s.set(s.b() ? 0 : 1); return true; }
            } else if (s.color) {
                if (open == s) open = null; else openPicker(s);
                return true;
            } else if (in(mx, my, sliderX() - 4, y, sliderW() + 8, 22)) {
                if (button == 1) { s.reset(); return true; }   // botao direito = valor padrao
                dragging = s;
                applySlider(s, mx);
                return true;
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (dragging != null) { applySlider(dragging, mx); return true; }
        if (pickDrag != 0 && open != null) {
            for (int row = 0; row < rowCount(); row++) {
                if (settingAt(row) == open) { pickAt(mx, my, rowY(row) + ROW); break; }
            }
            return true;
        }
        return super.mouseDragged(mx, my, button, dx, dy);
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        dragging = null;
        pickDrag = 0;
        return super.mouseReleased(mx, my, button);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double amount) {
        scroll = Math.max(0, Math.min(scroll - amount * 20, maxScroll()));
        return true;
    }

    @Override
    public void close() { client.setScreen(parent); }

    @Override
    public void removed() { Config.save(); }

    @Override
    public boolean shouldPause() { return false; }
}
