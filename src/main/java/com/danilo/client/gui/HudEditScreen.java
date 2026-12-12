package com.danilo.client.gui;

import com.danilo.client.module.Config;
import com.danilo.client.module.Module;
import com.danilo.client.module.Modules;
import com.danilo.client.render.HudRender;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

/** Editor de HUD: arraste os blocos para onde quiser; scroll muda o tamanho. */
public class HudEditScreen extends Screen {
    private final Screen parent;
    private Module drag;
    private double grabX, grabY;

    public HudEditScreen(Screen parent) {
        super(Text.literal("Editar HUD"));
        this.parent = parent;
    }

    private List<Module> editable() {
        List<Module> l = new ArrayList<>();
        for (Module m : Modules.ALL) {
            if (m.enabled && m.has("x") && m.has("y") && m.has("escala")) l.add(m);
        }
        return l;
    }

    private int[] rectOf(Module m) {
        int[] s = HudRender.size(m, client);
        return HudRender.rect(m, s[0], s[1], width, height);
    }

    private static boolean in(double mx, double my, int[] r) {
        return mx >= r[0] && mx < r[0] + r[2] && my >= r[1] && my < r[1] + r[3];
    }

    private Module hit(double mx, double my) {
        List<Module> l = editable();
        for (int i = l.size() - 1; i >= 0; i--) if (in(mx, my, rectOf(l.get(i)))) return l.get(i);
        return null;
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        int accent = Ui.accent();
        ctx.fill(0, 0, width, height, 0x55000000);
        ctx.fill(width / 2, 0, width / 2 + 1, height, 0x22FFFFFF);
        ctx.fill(0, height / 2, width, height / 2 + 1, 0x22FFFFFF);

        Module over = drag != null ? drag : hit(mx, my);
        for (Module m : editable()) {
            int[] r = rectOf(m);
            boolean active = m == over;
            ctx.fill(r[0], r[1], r[0] + r[2], r[1] + r[3], Ui.argb(active ? 0x66 : 0x33, accent));
            Ui.rborder(ctx, r[0], r[1], r[2], r[3], active ? 0xFFFFFFFF : Ui.argb(0xAA, accent));
            String label = textRenderer.trimToWidth(m.name, Math.max(20, r[2] - 4));
            if (r[3] >= 12) ctx.drawText(textRenderer, label, r[0] + 3, r[1] + 3, 0xFFFFFFFF, true);
            else ctx.drawText(textRenderer, label, r[0], r[1] - 10, 0xFFFFFFFF, true);
        }

        ctx.drawCenteredTextWithShadow(textRenderer, "Editar HUD", width / 2, 10, accent);
        ctx.drawCenteredTextWithShadow(textRenderer,
                "Arraste os blocos  •  Scroll sobre um bloco muda o tamanho  •  Esc para voltar",
                width / 2, 24, 0xFFD6D9DE);
        if (editable().isEmpty()) {
            ctx.drawCenteredTextWithShadow(textRenderer, "Ative blocos de HUD no menu para posicionar aqui.",
                    width / 2, height / 2, 0xFF9AA0A9);
        }
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button == 0) {
            Module m = hit(mx, my);
            if (m != null) {
                int[] r = rectOf(m);
                drag = m;
                grabX = mx - r[0];
                grabY = my - r[1];
                return true;
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (drag != null) {
            drag.get("x").set((mx - grabX) / width * 100.0);
            drag.get("y").set((my - grabY) / height * 100.0);
            return true;
        }
        return super.mouseDragged(mx, my, button, dx, dy);
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        drag = null;
        return super.mouseReleased(mx, my, button);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double amount) {
        Module m = hit(mx, my);
        if (m == null) return false;
        m.get("escala").set(m.f("escala") + amount * 0.1);
        return true;
    }

    @Override
    public void close() { client.setScreen(parent); }

    @Override
    public void removed() { Config.save(); }

    @Override
    public boolean shouldPause() { return false; }
}
