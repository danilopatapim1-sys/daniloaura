package com.danilo.client.gui;

import com.danilo.client.module.Config;
import com.danilo.client.module.Module;
import com.danilo.client.module.Modules;
import com.danilo.client.module.Profiles;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class MenuScreen extends Screen {
    private static final String[] TABS = {"All", "HUD", "PvP", "Cosmetics"};
    private static final int GAP = 8, CH = 100, TAB_W = 66, TAB_H = 20;
    private static int lastTab = 0;

    private final long openTime = System.currentTimeMillis();
    private final Map<Module, Float> hov = new HashMap<>();
    private final Map<Module, Float> on = new HashMap<>();
    private int tab = lastTab;
    private float tabSel = lastTab;
    private double scroll = 0, scrollTarget = 0;
    private int px, py, pw, ph;
    private String search = "";

    public MenuScreen() {
        super(Text.literal("Danilo Client"));
    }

    private void layout(float ease) {
        pw = Math.min(480, width - 20);
        px = (width - pw) / 2;
        py = 20 + (int) ((1f - ease) * 22);
        ph = height - 40;
    }

    private List<Module> visible() {
        List<Module> list = new ArrayList<>();
        String q = search.trim().toLowerCase(Locale.ROOT);
        for (Module m : Modules.ALL) {
            if (m.category.equals("Tema")) continue;
            if (!q.isEmpty()) {
                if (m.name.toLowerCase(Locale.ROOT).contains(q)) list.add(m);
            } else if (tab == 0 || m.category.equals(TABS[tab])) list.add(m);
        }
        return list;
    }

    private int cols() { return pw >= 400 ? 3 : 2; }
    private int cw() { return (pw - GAP * (cols() + 1)) / cols(); }
    private int cx(int i) { return px + GAP + (i % cols()) * (cw() + GAP); }
    private int cy(int i) { return viewTop() + GAP + (i / cols()) * (CH + GAP) - (int) scroll; }
    private int viewTop() { return py + 56; }
    private int viewBottom() { return py + ph - 22; }

    private int maxScroll(int count) {
        int rows = (count + cols() - 1) / cols();
        int content = rows * (CH + GAP) + GAP;
        return Math.max(0, content - (viewBottom() - viewTop()));
    }

    private static boolean in(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    // botoes do cabecalho (da direita para a esquerda)
    private int btnProfilesX() { return px + pw - 12 - 62; }
    private int btnThemeX() { return btnProfilesX() - 4 - 44; }
    private int btnEditX() { return btnThemeX() - 4 - 78; }

    private void headerButton(DrawContext ctx, int x, int y, int w, String label, boolean hover, int pa) {
        Ui.rrect(ctx, x, y, w, 18, hover ? Ui.argb(0xCC, Ui.accent()) : Ui.argb(Math.min(255, pa + 70), 0x262A31));
        ctx.drawCenteredTextWithShadow(textRenderer, label, x + w / 2, y + 5, 0xFFFFFFFF);
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        float ease = Ui.ease(openTime, 380f);
        layout(ease);
        Ui.background(ctx, width, height, mx, my, ease, false);
        int accent = Ui.accent();

        MatrixStack ms = ctx.getMatrices();
        int pa = Ui.panelAlpha();

        // painel de vidro
        Ui.rrect(ctx, px, py, pw, ph, Ui.argb(pa, 0x0A0C10));
        Ui.rborder(ctx, px, py, pw, ph, 0x33FFFFFF);
        ctx.fill(px + 2, py, px + pw - 2, py + 1, accent);

        // cabecalho
        ctx.drawText(textRenderer, "Danilo Client", px + 12, py + 10, 0xFFFFFFFF, true);
        String prof = Profiles.current == null ? "sem profile" : Profiles.current;
        ctx.drawText(textRenderer, prof, px + 12 + textRenderer.getWidth("Danilo Client") + 8, py + 10, 0xFF8A8F98, false);

        int by = py + 7;
        headerButton(ctx, btnProfilesX(), by, 62, "Profiles", in(mx, my, btnProfilesX(), by, 62, 18), pa);
        headerButton(ctx, btnThemeX(), by, 44, "Tema", in(mx, my, btnThemeX(), by, 44, 18), pa);
        headerButton(ctx, btnEditX(), by, 78, "Editar HUD", in(mx, my, btnEditX(), by, 78, 18), pa);

        // abas com sublinhado animado
        tabSel += (tab - tabSel) * 0.25f;
        boolean searching = !search.isEmpty();
        for (int t = 0; t < TABS.length; t++) {
            int x = px + 8 + t * (TAB_W + 6), y = py + 30;
            boolean hv = in(mx, my, x, y, TAB_W, TAB_H);
            int col = (t == tab && !searching) ? 0xFFFFFFFF : (hv ? 0xFFD0D3D8 : 0xFF9AA0A9);
            ctx.drawCenteredTextWithShadow(textRenderer, TABS[t], x + TAB_W / 2, y + 6, col);
        }
        if (!searching) {
            int ux = px + 8 + Math.round(tabSel * (TAB_W + 6));
            ctx.fill(ux + 4, py + 30 + TAB_H + 1, ux + TAB_W - 4, py + 30 + TAB_H + 3, accent);
        }
        ctx.fill(px + 8, py + 30 + TAB_H + 3, px + pw - 8, py + 30 + TAB_H + 4, 0x22FFFFFF);

        // busca (so digitar)
        String hint = searching ? "Buscar: " + search + "_" : "Digite para buscar";
        int hx = px + pw - 12 - textRenderer.getWidth(hint);
        if (hx > px + 8 + TABS.length * (TAB_W + 6)) {
            ctx.drawText(textRenderer, hint, hx, py + 36, searching ? accent : 0xFF6A7079, false);
        }

        // cartoes
        List<Module> list = visible();
        scrollTarget = Math.max(0, Math.min(scrollTarget, maxScroll(list.size())));
        scroll += (scrollTarget - scroll) * 0.3;

        ctx.enableScissor(px, viewTop(), px + pw, viewBottom());
        for (int i = 0; i < list.size(); i++) {
            Module m = list.get(i);
            int x = cx(i), y = cy(i), w = cw();
            if (y + CH < viewTop() - 4 || y > viewBottom()) continue;

            boolean hovered = in(mx, my, x, y, w, CH) && my >= viewTop() && my <= viewBottom();
            float h0 = hov.getOrDefault(m, 0f);
            h0 += ((hovered ? 1f : 0f) - h0) * 0.3f;
            hov.put(m, h0);
            float o0 = on.getOrDefault(m, m.enabled ? 1f : 0f);
            o0 += ((m.enabled ? 1f : 0f) - o0) * 0.25f;
            on.put(m, o0);

            int yy = y - Math.round(h0 * 3);
            int ca = Math.min(255, pa + 45), cah = Math.min(255, pa + 90);
            Ui.rrect(ctx, x, yy, w, CH, Ui.lerp(Ui.argb(ca, 0x10131A), Ui.argb(cah, 0x26303A), h0));
            Ui.rborder(ctx, x, yy, w, CH, Ui.lerp(0x18FFFFFF, Ui.argb(0x99, accent), Math.max(h0, o0 * 0.6f)));
            ctx.drawText(textRenderer, textRenderer.trimToWidth(m.name, w - 28), x + 10, yy + 9,
                    Ui.lerp(0xFFB0B5BE, 0xFFFFFFFF, o0), false);
            // bolinha de status
            Ui.rrect(ctx, x + w - 14, yy + 10, 6, 6, Ui.lerp(0xFF444A53, Ui.GREEN, o0));

            ms.push();
            ms.translate(x + w / 2f - 16, yy + 28, 0);
            ms.scale(2, 2, 1);
            ctx.drawItem(new ItemStack(m.icon), 0, 0);
            ms.pop();

            int by2 = yy + CH - 28;
            boolean hg = in(mx, my, x + 8, y + CH - 28, 26, 20);
            Ui.rrect(ctx, x + 8, by2, 26, 20, hg ? 0xCC3A404A : Ui.argb(Math.min(255, pa + 70), 0x262A31));
            ctx.drawCenteredTextWithShadow(textRenderer, "Cfg", x + 21, by2 + 6, 0xFFCCCCCC);

            int tx = x + 40, tw = w - 48;
            Ui.rrect(ctx, tx, by2, tw, 20, Ui.lerp(Ui.argb(Math.min(255, pa + 70), 0x262A31), 0xE086D12B, o0));
            ctx.drawCenteredTextWithShadow(textRenderer, m.enabled ? "Enabled" : "Disabled",
                    tx + tw / 2, by2 + 6, Ui.lerp(0xFF9AA0A9, 0xFFFFFFFF, o0));
        }
        if (list.isEmpty()) {
            ctx.drawCenteredTextWithShadow(textRenderer, "Nenhum mod encontrado.", px + pw / 2, viewTop() + 30, 0xFF8A8F98);
        }
        ctx.disableScissor();

        ctx.drawCenteredTextWithShadow(textRenderer, "Right Shift fecha  •  Scroll rola  •  Cfg abre as opções",
                px + pw / 2, py + ph - 14, 0xFF6A7079);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        layout(1f);
        int by = py + 7;
        if (in(mx, my, btnProfilesX(), by, 62, 18)) { client.setScreen(new ProfilesScreen(this)); return true; }
        if (in(mx, my, btnThemeX(), by, 44, 18)) { client.setScreen(new SettingsScreen(this, Modules.THEME)); return true; }
        if (in(mx, my, btnEditX(), by, 78, 18)) { client.setScreen(new HudEditScreen(this)); return true; }
        for (int t = 0; t < TABS.length; t++) {
            int x = px + 8 + t * (TAB_W + 6), y = py + 30;
            if (in(mx, my, x, y, TAB_W, TAB_H)) {
                tab = t; lastTab = t; search = ""; scroll = 0; scrollTarget = 0;
                return true;
            }
        }
        if (my < viewTop() || my > viewBottom()) return super.mouseClicked(mx, my, button);
        List<Module> list = visible();
        for (int i = 0; i < list.size(); i++) {
            Module m = list.get(i);
            int x = cx(i), y = cy(i), w = cw(), bt = y + CH - 28;
            if (in(mx, my, x + 8, bt, 26, 20)) {
                client.setScreen(new SettingsScreen(this, m));
                return true;
            }
            if (in(mx, my, x + 40, bt, w - 48, 20)) {
                m.enabled = !m.enabled;
                return true;
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double amount) {
        scrollTarget = Math.max(0, Math.min(scrollTarget - amount * 30, maxScroll(visible().size())));
        return true;
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        if (chr >= 32 && chr != 127 && search.length() < 20) {
            search += chr;
            scroll = 0; scrollTarget = 0;
            return true;
        }
        return super.charTyped(chr, modifiers);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_RIGHT_SHIFT) { close(); return true; }
        if (keyCode == GLFW.GLFW_KEY_BACKSPACE && !search.isEmpty()) {
            search = search.substring(0, search.length() - 1);
            scroll = 0; scrollTarget = 0;
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_ESCAPE && !search.isEmpty()) { search = ""; return true; }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void removed() { Config.save(); }

    @Override
    public boolean shouldPause() { return false; }
}
