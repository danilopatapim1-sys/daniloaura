package com.danilo.client.render;

import com.danilo.client.gui.Ui;
import com.danilo.client.module.Module;
import com.danilo.client.module.Modules;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.MathHelper;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class HudRender {
    private static int frames, fps;
    private static long lastFps = System.currentTimeMillis();
    private static final float[] KEY_ANIM = new float[7];
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm:ss");
    private static final String[] DIRS = {"N", "NE", "L", "SE", "S", "SO", "O", "NO"};

    private static final int TARGET_W = 128, TARGET_H = 40;
    private static LivingEntity lastTarget;
    private static float targetShown = 1f;

    /** Blocos que sao so uma linha de texto. */
    private static final List<Module> TEXT_MODULES = List.of(
            Modules.FPS, Modules.CPS, Modules.PING, Modules.COORDS, Modules.DIRECTION, Modules.BIOME,
            Modules.CLOCK, Modules.GAMETIME, Modules.SPEED, Modules.STATE, Modules.RAM, Modules.SERVER,
            Modules.NEARBY, Modules.HELD, Modules.COMBO, Modules.REACH);

    private static final String[] ITEM_KEYS = {"totem", "gapple", "perola", "pocao", "cristal", "flecha", "teia", "balde", "obsidiana"};
    private static final Item[] ITEM_ICONS = {Items.TOTEM_OF_UNDYING, Items.GOLDEN_APPLE, Items.ENDER_PEARL,
            Items.SPLASH_POTION, Items.END_CRYSTAL, Items.ARROW, Items.COBWEB, Items.WATER_BUCKET, Items.OBSIDIAN};

    public static void render(DrawContext ctx, float tickDelta) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null || mc.options.hudHidden) return;

        long now = System.currentTimeMillis();
        frames++;
        if (now - lastFps >= 1000) { fps = frames; frames = 0; lastFps = now; }

        TextRenderer tr = mc.textRenderer;

        if (Modules.ALERT.enabled) alert(ctx, mc);
        HudBars.render(ctx, mc);

        for (Module m : TEXT_MODULES) {
            if (!m.enabled) continue;
            String s = textFor(m, mc);
            if (s != null) text(ctx, tr, m, s);
        }
        if (Modules.ARMOR.enabled) armor(ctx, tr, mc);
        if (Modules.EFFECTS.enabled) effects(ctx, tr, mc);
        if (Modules.ITEMS.enabled) items(ctx, tr, mc);
        if (Modules.KEYS.enabled) keys(ctx, tr, mc);
        if (Modules.TARGET.enabled) target(ctx, tr, mc);
        if (Modules.CROSSHAIR.enabled && mc.currentScreen == null
                && mc.options.getPerspective().isFirstPerson()) crosshair(ctx, mc);
    }

    // ---------- textos ----------

    /** Texto de um bloco de uma linha (null = nao desenhar agora). */
    private static String textFor(Module m, MinecraftClient mc) {
        if (m == Modules.FPS) return fps + " FPS";
        if (m == Modules.CPS) return "CPS: " + Cps.left() + " | " + Cps.right();
        if (m == Modules.PING) return ping(mc) + " ms";
        if (m == Modules.COORDS) {
            return "XYZ: " + (int) Math.floor(mc.player.getX()) + " " + (int) Math.floor(mc.player.getY())
                    + " " + (int) Math.floor(mc.player.getZ());
        }
        if (m == Modules.DIRECTION) {
            float bearing = MathHelper.floorMod(mc.player.getYaw() + 180f, 360f);
            int idx = MathHelper.floorMod(Math.round(bearing / 45f), 8);
            return DIRS[idx] + "  " + Math.round(bearing) + "°";
        }
        if (m == Modules.BIOME) {
            String id = mc.world.getBiome(mc.player.getBlockPos()).getKey()
                    .map(k -> k.getValue().getPath()).orElse("desconhecido").replace('_', ' ');
            return id.isEmpty() ? id : Character.toUpperCase(id.charAt(0)) + id.substring(1);
        }
        if (m == Modules.CLOCK) return LocalTime.now().format(TIME_FMT);
        if (m == Modules.GAMETIME) {
            long t = mc.world.getTimeOfDay();
            long day = t / 24000L + 1, tod = t % 24000L;
            long hour = (tod / 1000L + 6) % 24, min = (tod % 1000L) * 60L / 1000L;
            return String.format(Locale.ROOT, "Dia %d  %02d:%02d", day, hour, min);
        }
        if (m == Modules.SPEED) {
            double sp = Math.hypot(mc.player.getX() - mc.player.prevX, mc.player.getZ() - mc.player.prevZ) * 20.0;
            return String.format(Locale.ROOT, "%.1f blocos/s", sp);
        }
        if (m == Modules.STATE) {
            if (mc.player.isFallFlying()) return "Voando (elytra)";
            if (mc.player.isSwimming()) return "Nadando";
            if (mc.player.isSneaking()) return "Agachado";
            if (mc.player.isSprinting()) return "Correndo";
            if (!mc.player.isOnGround()) return "No ar";
            boolean moving = Math.hypot(mc.player.getX() - mc.player.prevX, mc.player.getZ() - mc.player.prevZ) > 0.01;
            return moving ? "Andando" : "Parado";
        }
        if (m == Modules.RAM) {
            Runtime rt = Runtime.getRuntime();
            long used = (rt.totalMemory() - rt.freeMemory()) / 1048576L, max = rt.maxMemory() / 1048576L;
            return "RAM: " + used + "/" + max + " MB";
        }
        if (m == Modules.SERVER) {
            return mc.getCurrentServerEntry() == null ? "Um jogador" : mc.getCurrentServerEntry().address;
        }
        if (m == Modules.NEARBY) {
            double r = m.f("raio");
            int n = 0;
            for (Entity e : mc.world.getEntities()) {
                if (e instanceof PlayerEntity && e != mc.player && e.squaredDistanceTo(mc.player) <= r * r) n++;
            }
            return "Jogadores perto: " + n;
        }
        if (m == Modules.HELD) {
            ItemStack hand = mc.player.getMainHandStack();
            if (hand.isEmpty()) return null;
            String t = hand.getName().getString();
            if (hand.isDamageable()) t += " (" + (hand.getMaxDamage() - hand.getDamage()) + "/" + hand.getMaxDamage() + ")";
            return t;
        }
        if (m == Modules.COMBO) {
            int c = Combat.combo();
            return c > 0 ? "Combo: " + c : null;
        }
        if (m == Modules.REACH) return Combat.reachText();
        return null;
    }

    private static int ping(MinecraftClient mc) {
        if (mc.getNetworkHandler() == null) return 0;
        PlayerListEntry e = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
        return e == null ? 0 : e.getLatency();
    }

    // ---------- posicao / tamanho (usados tambem pelo editor de HUD) ----------

    /** {x, y, largura, altura} na tela, ja com o tamanho (escala) aplicado. */
    public static int[] rect(Module m, int w, int h, int sw, int sh) {
        float sc = m.f("escala");
        int x = (int) (m.f("x") / 100f * sw), y = (int) (m.f("y") / 100f * sh);
        x = Math.max(0, Math.min(x, (int) (sw - w * sc)));
        y = Math.max(0, Math.min(y, (int) (sh - h * sc)));
        return new int[]{x, y, (int) Math.ceil(w * sc), (int) Math.ceil(h * sc)};
    }

    private static int itemCount() {
        int n = 0;
        for (String k : ITEM_KEYS) if (Modules.ITEMS.b(k)) n++;
        return n;
    }

    private static int textPad() { return Modules.THEME.b("barra") ? 7 : 5; }

    /** Tamanho (sem escala) de um bloco do HUD, para o editor. */
    public static int[] size(Module m, MinecraftClient mc) {
        if (m == Modules.ARMOR) return new int[]{52, 74};
        if (m == Modules.ITEMS) return new int[]{52, Math.max(1, itemCount()) * 18 + 2};
        if (m == Modules.EFFECTS) return new int[]{96, 37};
        if (m == Modules.KEYS) return new int[]{66, 82};
        if (m == Modules.TARGET) return new int[]{TARGET_W, TARGET_H};
        String s = null;
        if (mc.player != null && mc.world != null) s = textFor(m, mc);
        if (s == null) s = m.name;
        return new int[]{mc.textRenderer.getWidth(s) + textPad() + 5, 14};
    }

    /** Posiciona e escala o bloco na tela. Empilha a matriz; chame end() depois. */
    private static void begin(DrawContext ctx, Module m, int w, int h) {
        int[] r = rect(m, w, h, ctx.getScaledWindowWidth(), ctx.getScaledWindowHeight());
        MatrixStack ms = ctx.getMatrices();
        ms.push();
        ms.translate(r[0], r[1], 0);
        ms.scale(m.f("escala"), m.f("escala"), 1f);
    }

    private static void end(DrawContext ctx) { ctx.getMatrices().pop(); }

    /** Fundo arredondado do bloco + barrinha de destaque do Tema. */
    private static void panel(DrawContext ctx, Module m, int w, int h) {
        if (!m.b("fundo")) return;
        Ui.rrect(ctx, 0, 0, w, h, Ui.argb(Modules.THEME.i("fundo"), 0x0A0C10));
        if (Modules.THEME.b("barra")) ctx.fill(0, 2, 2, h - 2, Ui.accent());
    }

    private static void txt(DrawContext ctx, TextRenderer tr, String s, int x, int y, int color) {
        ctx.drawText(tr, s, x, y, color, Modules.THEME.b("sombra"));
    }

    private static void text(DrawContext ctx, TextRenderer tr, Module m, String s) {
        int pad = textPad();
        int w = tr.getWidth(s) + pad + 5, h = 14;
        begin(ctx, m, w, h);
        panel(ctx, m, w, h);
        txt(ctx, tr, s, pad, 3, Modules.hudTextColor(m));
        end(ctx);
    }

    // ---------- blocos maiores ----------

    private static void armor(DrawContext ctx, TextRenderer tr, MinecraftClient mc) {
        Module m = Modules.ARMOR;
        List<ItemStack> list = new ArrayList<>();
        for (int i = 3; i >= 0; i--) {
            ItemStack st = mc.player.getInventory().getArmorStack(i);
            if (!st.isEmpty()) list.add(st);
        }
        if (list.isEmpty()) return;
        int w = 52, h = list.size() * 18 + 2;
        begin(ctx, m, w, h);
        panel(ctx, m, w, h);
        for (int j = 0; j < list.size(); j++) {
            ItemStack st = list.get(j);
            ctx.drawItem(st, 4, j * 18 + 2);
            if (st.isDamageable()) {
                int left = st.getMaxDamage() - st.getDamage();
                float pct = left / (float) st.getMaxDamage();
                int col = 0xFF000000 | MathHelper.hsvToRgb(pct * 0.33f, 0.8f, 1f);
                txt(ctx, tr, String.valueOf(left), 24, j * 18 + 6, col);
            }
        }
        end(ctx);
    }

    private static void effects(DrawContext ctx, TextRenderer tr, MinecraftClient mc) {
        Module m = Modules.EFFECTS;
        List<String> lines = new ArrayList<>();
        for (StatusEffectInstance e : mc.player.getStatusEffects()) {
            String name = e.getEffectType().getName().getString();
            if (e.getAmplifier() > 0) name += " " + (e.getAmplifier() + 1);
            int sec = e.getDuration() / 20;
            String time = (e.getDuration() < 0 || sec > 3600) ? "**" : String.format("%d:%02d", sec / 60, sec % 60);
            lines.add(name + "  " + time);
        }
        if (lines.isEmpty()) return;
        int w = 0;
        for (String l : lines) w = Math.max(w, tr.getWidth(l));
        w += 12;
        int h = lines.size() * 11 + 4;
        begin(ctx, m, w, h);
        panel(ctx, m, w, h);
        int color = Modules.hudTextColor(m);
        for (int i = 0; i < lines.size(); i++) txt(ctx, tr, lines.get(i), 6, 3 + i * 11, color);
        end(ctx);
    }

    private static void items(DrawContext ctx, TextRenderer tr, MinecraftClient mc) {
        Module m = Modules.ITEMS;
        List<Item> list = new ArrayList<>();
        for (int i = 0; i < ITEM_KEYS.length; i++) if (m.b(ITEM_KEYS[i])) list.add(ITEM_ICONS[i]);
        if (list.isEmpty()) return;
        int w = 52, h = list.size() * 18 + 2;
        begin(ctx, m, w, h);
        panel(ctx, m, w, h);
        int color = Modules.hudTextColor(m);
        for (int i = 0; i < list.size(); i++) {
            int n = mc.player.getInventory().count(list.get(i));
            ctx.drawItem(new ItemStack(list.get(i)), 4, i * 18 + 2);
            txt(ctx, tr, "x" + n, 24, i * 18 + 6, n > 0 ? color : 0xFF777777);
        }
        end(ctx);
    }

    private static void keys(DrawContext ctx, TextRenderer tr, MinecraftClient mc) {
        Module m = Modules.KEYS;
        GameOptions o = mc.options;
        boolean[] down = {o.forwardKey.isPressed(), o.leftKey.isPressed(), o.backKey.isPressed(),
                o.rightKey.isPressed(), o.attackKey.isPressed(), o.useKey.isPressed(), o.jumpKey.isPressed()};
        int[][] box = {{23, 0, 20, 20}, {0, 22, 20, 20}, {23, 22, 20, 20}, {46, 22, 20, 20},
                {0, 44, 32, 24}, {34, 44, 32, 24}, {0, 70, 66, 12}};
        String[] label = {"W", "A", "S", "D", "LMB", "RMB", ""};
        int idle = Ui.argb(m.b("fundo") ? Math.max(70, Modules.THEME.i("fundo")) : 0x22, 0x0A0C10);
        int on = Ui.argb(0xDD, Ui.accent());
        int base = Modules.hudTextColor(m);
        begin(ctx, m, 66, 82);
        for (int i = 0; i < 7; i++) {
            KEY_ANIM[i] += ((down[i] ? 1f : 0f) - KEY_ANIM[i]) * 0.35f;
            float a = KEY_ANIM[i];
            int x = box[i][0], y = box[i][1], w = box[i][2], h = box[i][3];
            Ui.rrect(ctx, x, y, w, h, Ui.lerp(idle, on, a));
            int tc = Ui.lerp(base, 0xFF000000, a);
            if (i < 4) {
                ctx.drawText(tr, label[i], x + (w - tr.getWidth(label[i])) / 2, y + 6, tc, false);
            } else if (i < 6) {
                ctx.drawText(tr, label[i], x + (w - tr.getWidth(label[i])) / 2, y + 3, tc, false);
                String c = String.valueOf(i == 4 ? Cps.left() : Cps.right());
                ctx.drawText(tr, c, x + (w - tr.getWidth(c)) / 2, y + 13, tc, false);
            } else {
                ctx.fill(x + 16, y + 5, x + w - 16, y + 7, tc);
            }
        }
        end(ctx);
    }

    // ---------- alvo (vida do inimigo) ----------

    private static void target(DrawContext ctx, TextRenderer tr, MinecraftClient mc) {
        Module m = Modules.TARGET;
        LivingEntity t = Combat.target(mc, m.b("mirar"));
        if (t == null) { lastTarget = null; return; }

        float max = Math.max(1f, t.getMaxHealth());
        float hp = Math.max(0f, t.getHealth());
        float pct = MathHelper.clamp(hp / max, 0f, 1f);
        if (t != lastTarget) { lastTarget = t; targetShown = pct; }
        targetShown += (pct - targetShown) * 0.2f;

        begin(ctx, m, TARGET_W, TARGET_H);
        panel(ctx, m, TARGET_W, TARGET_H);

        int color = Modules.hudTextColor(m);
        txt(ctx, tr, tr.trimToWidth(t.getName().getString(), 76), 8, 5, color);
        String dist = String.format(Locale.ROOT, "%.1fm", mc.player.distanceTo(t));
        ctx.drawText(tr, dist, TARGET_W - 6 - tr.getWidth(dist), 5, 0xFF9AA0A9, false);

        int bx = 8, by = 17, bw = TARGET_W - 16, bh = 9;
        Ui.rrect(ctx, bx - 1, by - 1, bw + 2, bh + 2, 0xD0000000);
        ctx.fill(bx, by, bx + bw, by + bh, 0xE0181B21);
        int fw = Math.round(bw * MathHelper.clamp(targetShown, 0f, 1f));
        int rgb = MathHelper.hsvToRgb(pct * 0.33f, 0.75f, 0.95f);
        if (fw > 0) {
            ctx.fillGradient(bx, by, bx + fw, by + bh, 0xFF000000 | Ui.shade(rgb, 1.2f), 0xFF000000 | Ui.shade(rgb, 0.7f));
            ctx.fill(bx, by, bx + fw, by + 1, 0x55FFFFFF);
        }

        String hpText = String.format(Locale.ROOT, "%.1f / %.0f", hp, max);
        ctx.drawText(tr, hpText, bx, 29, 0xFFD6D9DE, false);
        int armor = t.getArmor();
        if (armor > 0) {
            String at = "Armadura " + armor;
            ctx.drawText(tr, at, TARGET_W - 8 - tr.getWidth(at), 29, 0xFF9FB4CC, false);
        }
        end(ctx);
    }

    // ---------- alerta de vida baixa ----------

    private static void alert(DrawContext ctx, MinecraftClient mc) {
        Module m = Modules.ALERT;
        float limit = m.i("limite") * 2f;
        float hp = mc.player.getHealth();
        if (hp <= 0f || hp > limit) return;
        int sw = ctx.getScaledWindowWidth(), sh = ctx.getScaledWindowHeight();
        float danger = 1f - hp / limit;
        float pulse = 0.65f + 0.35f * (float) Math.sin(System.currentTimeMillis() / 230.0);
        int maxA = (int) (m.f("forca") / 100f * 255f * (0.45f + 0.55f * danger) * pulse);
        int d = (int) (Math.min(sw, sh) * m.f("borda") / 200f);
        int rgb = m.rgb("cor");
        for (int i = 0; i < d; i += 2) {
            float f = 1f - i / (float) d;
            int a = (int) (maxA * f * f);
            if (a <= 0) continue;
            int c = Ui.argb(a, rgb);
            ctx.fill(i, 0, i + 2, sh, c);
            ctx.fill(sw - i - 2, 0, sw - i, sh, c);
            ctx.fill(i + 2, i, sw - i - 2, i + 2, c);
            ctx.fill(i + 2, sh - i - 2, sw - i - 2, sh - i, c);
        }
    }

    // ---------- mira ----------

    private static void crosshair(DrawContext ctx, MinecraftClient mc) {
        Module m = Modules.CROSSHAIR;
        int cx = ctx.getScaledWindowWidth() / 2, cy = ctx.getScaledWindowHeight() / 2;
        int size = m.i("tamanho"), gap = m.i("espaco"), t = m.i("grossura");
        int rgb = m.rgb("cor");
        if (m.b("alvo")) {
            HitResult hr = mc.crosshairTarget;
            if (hr != null && hr.getType() == HitResult.Type.ENTITY && hr instanceof EntityHitResult ehr
                    && ehr.getEntity() instanceof LivingEntity) rgb = m.rgb("cor_alvo");
        }
        int col = 0xFF000000 | rgb;
        boolean outline = m.b("contorno"), dot = m.b("ponto");
        int x0 = cx - t / 2, y0 = cy - t / 2;

        switch (m.i("estilo")) {
            case 1 -> {   // circulo
                int n = Math.max(16, size * 6);
                int[] xs = new int[n], ys = new int[n];
                for (int i = 0; i < n; i++) {
                    double ang = Math.PI * 2 * i / n;
                    xs[i] = x0 + (int) Math.round(Math.cos(ang) * size);
                    ys[i] = y0 + (int) Math.round(Math.sin(ang) * size);
                }
                if (outline) for (int i = 0; i < n; i++) ctx.fill(xs[i] - 1, ys[i] - 1, xs[i] + t + 1, ys[i] + t + 1, 0xFF000000);
                for (int i = 0; i < n; i++) ctx.fill(xs[i], ys[i], xs[i] + t, ys[i] + t, col);
                if (dot) dot(ctx, x0, y0, t, col, outline);
            }
            case 2 -> {   // ponto
                int d = Math.max(t, size / 3);
                int dx = cx - d / 2, dy = cy - d / 2;
                if (outline) ctx.fill(dx - 1, dy - 1, dx + d + 1, dy + d + 1, 0xFF000000);
                ctx.fill(dx, dy, dx + d, dy + d, col);
            }
            case 3 -> {   // quadrado
                int h = size;
                int[][] edges = {
                        {cx - h, cy - h, cx + h, cy - h + t}, {cx - h, cy + h - t, cx + h, cy + h},
                        {cx - h, cy - h, cx - h + t, cy + h}, {cx + h - t, cy - h, cx + h, cy + h}};
                if (outline) for (int[] e : edges) ctx.fill(e[0] - 1, e[1] - 1, e[2] + 1, e[3] + 1, 0xFF000000);
                for (int[] e : edges) ctx.fill(e[0], e[1], e[2], e[3], col);
                if (dot) dot(ctx, x0, y0, t, col, outline);
            }
            default -> {  // cruz
                int[][] arms = {
                        {x0, y0 - gap - size, x0 + t, y0 - gap},
                        {x0, y0 + t + gap, x0 + t, y0 + t + gap + size},
                        {x0 - gap - size, y0, x0 - gap, y0 + t},
                        {x0 + t + gap, y0, x0 + t + gap + size, y0 + t}};
                if (outline) for (int[] a : arms) ctx.fill(a[0] - 1, a[1] - 1, a[2] + 1, a[3] + 1, 0xFF000000);
                for (int[] a : arms) ctx.fill(a[0], a[1], a[2], a[3], col);
                if (dot) dot(ctx, x0, y0, t, col, outline);
            }
        }
    }

    private static void dot(DrawContext ctx, int x0, int y0, int t, int col, boolean outline) {
        if (outline) ctx.fill(x0 - 1, y0 - 1, x0 + t + 1, y0 + t + 1, 0xFF000000);
        ctx.fill(x0, y0, x0 + t, y0 + t, col);
    }
}
