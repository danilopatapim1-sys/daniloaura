package com.danilo.client.render;

import com.danilo.client.gui.Ui;
import com.danilo.client.module.Module;
import com.danilo.client.module.Modules;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

/**
 * Vida, armadura, fome, ar e vida da montaria como barras (no estilo do All HUD Bars),
 * no lugar dos icones do Minecraft. Vida e armadura ficam a esquerda da hotbar,
 * fome e ar a direita.
 */
public class HudBars {
    private static final Identifier ICONS = new Identifier("textures/gui/icons.png");
    private static float ghost = -1f;
    private static long lastNs = System.nanoTime();

    public static void render(DrawContext ctx, MinecraftClient mc) {
        Module m = Modules.BARS;
        if (!m.enabled || mc.player == null || mc.interactionManager == null
                || !mc.interactionManager.hasStatusBars()) return;

        ClientPlayerEntity p = mc.player;
        TextRenderer tr = mc.textRenderer;
        int sw = ctx.getScaledWindowWidth(), sh = ctx.getScaledWindowHeight();
        int cx = sw / 2;

        int total = Math.min(88, m.i("largura"));
        boolean icons = m.b("icones"), nums = m.b("numeros");
        int ic = icons ? 11 : 0;
        int bw = total - ic;
        int hh = m.i("altura");
        int sec = Math.max(6, hh - 2);
        int y1 = sh - 31 - hh - m.i("subir");
        int y2 = y1 - sec - 3;
        int lx = cx - 91, rx = cx + 91 - total;
        boolean shadow = Modules.THEME.b("sombra");
        long now = System.currentTimeMillis();

        // ---------- vida ----------
        float max = Math.max(1f, p.getMaxHealth());
        float hp = Math.max(0f, p.getHealth());
        float absorb = p.getAbsorptionAmount();
        float pct = MathHelper.clamp(hp / max, 0f, 1f);

        long ns = System.nanoTime();
        float dt = Math.min(0.1f, (ns - lastNs) / 1_000_000_000f);
        lastNs = ns;
        if (ghost < 0f) ghost = pct;
        ghost = ghost > pct ? Math.max(pct, ghost - dt * 0.5f) : pct;

        float flash = 0f;
        if (m.b("piscar") && hp <= 6f) flash = (float) (0.5 + 0.5 * Math.sin(now / 160.0));
        if (p.hurtTime > 0) flash = Math.max(flash, p.hurtTime / (float) Math.max(1, p.maxHurtTime));

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();

        if (m.b("vida")) {
            int base;
            if (m.b("estados") && p.hasStatusEffect(StatusEffects.WITHER)) base = 0x4A4A4A;
            else if (m.b("estados") && p.hasStatusEffect(StatusEffects.POISON)) base = 0x8FA31E;
            else if (m.b("estados") && p.isFreezing()) base = 0x8FD3FF;
            else if (m.b("dinamica")) base = MathHelper.hsvToRgb(pct * 0.33f, 0.75f, 0.95f);
            else base = m.rgb("cor_vida");

            int x = lx + ic;
            bar(ctx, x, y1, bw, hh, pct, m.b("rastro") ? ghost : pct, base, flash);
            if (m.b("absorcao") && absorb > 0f) {
                int aw = Math.round(bw * Math.min(1f, absorb / max));
                ctx.fill(x, y1 + hh - 2, x + aw, y1 + hh, 0xFFFFD83C);
            }
            if (icons) icon(ctx, lx, y1 + (hh - 9) / 2, 52, 0);
            if (nums) {
                String t = String.valueOf((int) Math.ceil(hp));
                if (m.b("absorcao") && absorb > 0f) t += "+" + (int) Math.ceil(absorb);
                label(ctx, tr, t, x, y1, bw, hh, shadow);
            }
        }

        // ---------- armadura ----------
        int armor = p.getArmor();
        if (m.b("armadura") && armor > 0) {
            int x = lx + ic;
            bar(ctx, x, y2, bw, sec, Math.min(1f, armor / 20f), Math.min(1f, armor / 20f), m.rgb("cor_armadura"), 0f);
            if (icons) icon(ctx, lx, y2 + (sec - 9) / 2, 34, 9);
            if (nums) label(ctx, tr, String.valueOf(armor), x, y2, bw, sec, shadow);
        }

        // ---------- fome ou vida da montaria ----------
        Entity vehicle = p.getVehicle();
        if (vehicle instanceof LivingEntity mount) {
            if (m.b("montaria")) {
                float mmax = Math.max(1f, mount.getMaxHealth());
                float mhp = Math.max(0f, mount.getHealth());
                float mp = MathHelper.clamp(mhp / mmax, 0f, 1f);
                int x = rx + ic;
                bar(ctx, x, y1, bw, hh, mp, mp, 0xB5651D, 0f);
                if (icons) icon(ctx, rx, y1 + (hh - 9) / 2, 52, 0);
                if (nums) label(ctx, tr, String.valueOf((int) Math.ceil(mhp)), x, y1, bw, hh, shadow);
            }
        } else if (m.b("fome")) {
            int food = p.getHungerManager().getFoodLevel();
            float sat = p.getHungerManager().getSaturationLevel();
            int base = p.hasStatusEffect(StatusEffects.HUNGER) && m.b("estados") ? 0x7F8F2A : m.rgb("cor_fome");
            float ff = food <= 6 && m.b("piscar") ? (float) (0.5 + 0.5 * Math.sin(now / 200.0)) * 0.8f : 0f;
            int x = rx + ic;
            float fp = MathHelper.clamp(food / 20f, 0f, 1f);
            bar(ctx, x, y1, bw, hh, fp, fp, base, ff);
            if (m.b("saturacao") && sat > 0f) {
                int sw2 = Math.round(bw * MathHelper.clamp(sat / 20f, 0f, 1f));
                ctx.fill(x, y1 + hh - 2, x + sw2, y1 + hh, 0xFFFFE066);
            }
            if (icons) icon(ctx, rx, y1 + (hh - 9) / 2, 52, 27);
            if (nums) label(ctx, tr, String.valueOf(food), x, y1, bw, hh, shadow);
        }

        // ---------- ar (so debaixo d'agua) ----------
        int air = p.getAir(), maxAir = Math.max(1, p.getMaxAir());
        if (m.b("ar") && air < maxAir) {
            float ap = MathHelper.clamp(air / (float) maxAir, 0f, 1f);
            int x = rx + ic;
            float af = air <= 60 ? (float) (0.5 + 0.5 * Math.sin(now / 120.0)) * 0.8f : 0f;
            bar(ctx, x, y2, bw, sec, ap, ap, m.rgb("cor_ar"), af);
            if (icons) icon(ctx, rx, y2 + (sec - 9) / 2, 16, 18);
            if (nums) label(ctx, tr, (int) Math.ceil(Math.max(0, air) / 20.0) + "s", x, y2, bw, sec, shadow);
        }

        RenderSystem.disableBlend();
    }

    /** Uma barra com fundo, brilho no topo, degrade e (opcional) rastro de dano. */
    private static void bar(DrawContext ctx, int x, int y, int w, int h, float frac, float ghostFrac,
                            int rgb, float flash) {
        Ui.rrect(ctx, x - 1, y - 1, w + 2, h + 2, 0xD0000000);
        ctx.fill(x, y, x + w, y + h, 0xE0181B21);
        int fw = Math.round(w * MathHelper.clamp(frac, 0f, 1f));
        int gw = Math.round(w * MathHelper.clamp(ghostFrac, 0f, 1f));
        if (gw > fw) ctx.fill(x + fw, y, x + gw, y + h, 0xCCFFFFFF);
        if (fw > 0) {
            ctx.fillGradient(x, y, x + fw, y + h, 0xFF000000 | Ui.shade(rgb, 1.2f), 0xFF000000 | Ui.shade(rgb, 0.7f));
            if (h >= 6) ctx.fill(x, y, x + fw, y + 1, 0x55FFFFFF);
            if (flash > 0.01f) ctx.fill(x, y, x + fw, y + h, Ui.argb((int) (flash * 90), 0xFFFFFF));
        }
    }

    /** Numero no meio da barra (diminui um pouco se a barra for fina). */
    private static void label(DrawContext ctx, TextRenderer tr, String s, int x, int y, int w, int h, boolean shadow) {
        float sc = Math.min(1f, (h - 1) / 8f);
        float tw = tr.getWidth(s) * sc;
        MatrixStack ms = ctx.getMatrices();
        ms.push();
        ms.translate(x + (w - tw) / 2f, y + (h - 8 * sc) / 2f + 0.5f, 0);
        ms.scale(sc, sc, 1f);
        ctx.drawText(tr, s, 0, 0, 0xFFFFFFFF, shadow);
        ms.pop();
    }

    private static void icon(DrawContext ctx, int x, int y, int u, int v) {
        ctx.drawTexture(ICONS, x, y, u, v, 9, 9);
    }
}
