package com.danilo.client.gui;

import com.danilo.client.module.Config;
import com.danilo.client.module.Profiles;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Util;

import java.util.ArrayList;
import java.util.List;

public class ProfilesScreen extends Screen {
    private static final int ROW = 20, PY = 20;

    private static class Btn {
        int x, y, w, h;
        String label;
        boolean enabled;
        int color;
        Runnable action;
    }

    private final Screen parent;
    private final long openTime = System.currentTimeMillis();
    private TextFieldWidget field;
    private List<String> names = new ArrayList<>();
    private int sel = -1;
    private double scroll = 0;
    private String status = "";
    private boolean statusOk = true;
    private long statusAt = 0;
    private boolean confirmDelete = false;

    public ProfilesScreen(Screen parent) {
        super(Text.literal("Profiles"));
        this.parent = parent;
    }

    private int pw() { return Math.min(440, width - 24); }
    private int px() { return (width - pw()) / 2; }
    private int ph() { return height - 40; }
    private int listX() { return px() + 12; }
    private int listY() { return PY + 78; }
    private int listW() { return (int) ((pw() - 36) * 0.52); }
    private int listBottom() { return PY + ph() - 58; }
    private int colX() { return listX() + listW() + 12; }
    private int colW() { return pw() - 24 - listW() - 12; }

    @Override
    protected void init() {
        names = Profiles.list();
        field = new TextFieldWidget(textRenderer, px() + 12, PY + 46, pw() - 24 - 92, 18, Text.literal("Nome"));
        field.setMaxLength(24);
        addDrawableChild(field);
        setInitialFocus(field);
    }

    private void say(String msg, boolean ok) {
        status = msg; statusOk = ok; statusAt = System.currentTimeMillis();
    }

    private void refresh(String select) {
        names = Profiles.list();
        sel = select == null ? -1 : names.indexOf(select);
        confirmDelete = false;
    }

    private String selected() { return sel >= 0 && sel < names.size() ? names.get(sel) : null; }

    private Btn btn(int x, int y, int w, String label, boolean enabled, int color, Runnable action) {
        Btn b = new Btn();
        b.x = x; b.y = y; b.w = w; b.h = 20;
        b.label = label; b.enabled = enabled; b.color = color; b.action = action;
        return b;
    }

    private List<Btn> buttons() {
        List<Btn> l = new ArrayList<>();
        boolean has = selected() != null;
        int cx = colX(), cw = colW(), y = listY();
        l.add(btn(px() + pw() - 12 - 84, PY + 45, 84, "Criar novo", true, 0xE086D12B, this::doCreate));
        l.add(btn(cx, y, cw, "Carregar", has, Ui.argb(0xE0, Ui.accent()), this::doLoad));
        l.add(btn(cx, y + 26, cw, "Sobrescrever", has, 0, this::doOverwrite));
        l.add(btn(cx, y + 52, cw, "Copiar codigo", has, 0, this::doCopy));
        l.add(btn(cx, y + 78, cw, "Importar codigo", true, 0, this::doImport));
        l.add(btn(cx, y + 104, cw, confirmDelete ? "Confirmar?" : "Apagar", has, confirmDelete ? 0xE0D03030 : 0, this::doDelete));
        l.add(btn(cx, y + 130, cw, "Abrir pasta", true, 0, this::doFolder));
        l.add(btn(width / 2 - 40, PY + ph() - 28, 80, "Voltar", true, 0, this::close));
        return l;
    }

    private void doCreate() {
        String n = Profiles.clean(field.getText());
        if (n == null) { say("Digite um nome para o profile.", false); return; }
        if (Profiles.save(n)) { refresh(n); say("Profile salvo: " + n, true); }
        else say("Nao deu para salvar.", false);
    }

    private void doLoad() {
        String n = selected();
        if (n != null && Profiles.load(n)) say("Profile carregado: " + n, true);
        else say("Nao deu para carregar.", false);
    }

    private void doOverwrite() {
        String n = selected();
        if (n != null && Profiles.save(n)) { refresh(n); say("Profile atualizado: " + n, true); }
        else say("Nao deu para salvar.", false);
    }

    private void doCopy() {
        String code = Profiles.export(selected());
        if (code == null) { say("Nao deu para gerar o codigo.", false); return; }
        client.keyboard.setClipboard(code);
        say("Codigo copiado! Cole no Discord para enviar.", true);
    }

    private void doImport() {
        String n = Profiles.importCode(client.keyboard.getClipboard(), field.getText());
        if (n == null) { say("Codigo invalido. Copie um codigo que comeca com DAN1:", false); return; }
        refresh(n);
        say("Importado como: " + n, true);
    }

    private void doDelete() {
        String n = selected();
        if (n == null) return;
        if (!confirmDelete) { confirmDelete = true; say("Clique de novo para apagar.", false); return; }
        Profiles.delete(n);
        refresh(null);
        say("Profile apagado.", true);
    }

    private void doFolder() {
        try { Util.getOperatingSystem().open(Profiles.dir().toFile()); }
        catch (Exception e) { say("Nao consegui abrir a pasta.", false); }
    }

    private static boolean in(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        float ease = Ui.ease(openTime, 250f);
        Ui.background(ctx, width, height, mx, my, 1f, true);
        int pa = Math.max(Ui.panelAlpha(), 60);
        int py = PY + (int) ((1f - ease) * 14);
        Ui.rrect(ctx, px(), py, pw(), ph(), Ui.argb(pa, 0x0A0C10));
        Ui.rborder(ctx, px(), py, pw(), ph(), 0x33FFFFFF);
        ctx.fill(px() + 2, py, px() + pw() - 2, py + 2, Ui.accent());
        ctx.drawText(textRenderer, "PROFILES", px() + 12, py + 12, Ui.accent(), true);
        String cur = Profiles.current == null ? "nenhum carregado" : "atual: " + Profiles.current;
        ctx.drawText(textRenderer, cur, px() + pw() - 12 - textRenderer.getWidth(cur), py + 12, 0xFF8A8F98, false);
        ctx.drawText(textRenderer, "Nome do novo profile:", px() + 12, py + 32, 0xFFB0B5BE, false);
        ctx.drawText(textRenderer, "Profiles salvos", listX(), listY() - 12, 0xFFB0B5BE, false);

        // lista
        Ui.rrect(ctx, listX(), listY(), listW(), listBottom() - listY(), 0x55000000);
        int maxScroll = Math.max(0, names.size() * ROW - (listBottom() - listY() - 4));
        scroll = Math.max(0, Math.min(scroll, maxScroll));
        ctx.enableScissor(listX(), listY(), listX() + listW(), listBottom());
        for (int i = 0; i < names.size(); i++) {
            int y = listY() + 2 + i * ROW - (int) scroll;
            if (y + ROW < listY() || y > listBottom()) continue;
            boolean hov = in(mx, my, listX(), y, listW(), ROW - 2) && my >= listY() && my <= listBottom();
            if (i == sel) Ui.rrect(ctx, listX() + 2, y, listW() - 4, ROW - 2, Ui.argb(0xAA, Ui.accent()));
            else if (hov) Ui.rrect(ctx, listX() + 2, y, listW() - 4, ROW - 2, 0x33FFFFFF);
            ctx.drawText(textRenderer, names.get(i), listX() + 8, y + 5, 0xFFFFFFFF, true);
        }
        if (names.isEmpty()) {
            ctx.drawText(textRenderer, "Nenhum profile ainda.", listX() + 8, listY() + 8, 0xFF7C828B, false);
        }
        ctx.disableScissor();

        // botoes
        for (Btn b : buttons()) {
            boolean hov = b.enabled && in(mx, my, b.x, b.y, b.w, b.h);
            int base = b.color != 0 ? b.color : Ui.argb(Math.min(255, pa + 80), 0x262A31);
            int col = !b.enabled ? 0x55262A31 : (hov ? Ui.lerp(base, 0xFFFFFFFF, 0.15f) : base);
            Ui.rrect(ctx, b.x, b.y, b.w, b.h, col);
            ctx.drawCenteredTextWithShadow(textRenderer, b.label, b.x + b.w / 2, b.y + 6,
                    b.enabled ? 0xFFFFFFFF : 0xFF666B73);
        }

        super.render(ctx, mx, my, delta);   // desenha a caixa de texto

        if (field.getText().isEmpty() && !field.isFocused()) {
            ctx.drawText(textRenderer, "ex: meu-pvp", field.getX() + 4, field.getY() + 5, 0xFF666B73, false);
        }
        if (!status.isEmpty() && System.currentTimeMillis() - statusAt < 5000) {
            ctx.drawCenteredTextWithShadow(textRenderer, status, width / 2, PY + ph() - 44,
                    statusOk ? 0xFF86D12B : 0xFFFF7070);
        }
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        for (Btn b : buttons()) {
            if (b.enabled && in(mx, my, b.x, b.y, b.w, b.h)) { b.action.run(); return true; }
        }
        if (in(mx, my, listX(), listY(), listW(), listBottom() - listY())) {
            int idx = (int) ((my - listY() - 2 + scroll) / ROW);
            if (idx >= 0 && idx < names.size()) {
                sel = idx;
                confirmDelete = false;
                field.setText(names.get(idx));
                return true;
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double amount) {
        scroll -= amount * 20;
        return true;
    }

    @Override
    public void close() { client.setScreen(parent); }

    @Override
    public void removed() { Config.save(); }

    @Override
    public boolean shouldPause() { return false; }
}
