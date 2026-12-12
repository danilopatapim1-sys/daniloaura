package com.danilo.client.render;

import com.danilo.client.module.Modules;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;

/** Combo, alcance, alvo atual e efeito ao bater (tudo so no seu cliente). */
public class Combat {
    private static final ParticleEffect[] FX = {
            ParticleTypes.CRIT, ParticleTypes.ENCHANTED_HIT, ParticleTypes.HEART, ParticleTypes.FLAME,
            ParticleTypes.ELECTRIC_SPARK, ParticleTypes.SOUL, ParticleTypes.TOTEM_OF_UNDYING, ParticleTypes.END_ROD};

    private static final class Pending {
        final LivingEntity entity;
        final long tick;
        final double reach;
        Pending(LivingEntity entity, long tick, double reach) {
            this.entity = entity; this.tick = tick; this.reach = reach;
        }
    }

    private static final List<Pending> PENDING = new ArrayList<>();
    private static long ticks;
    private static int combo, lastHurt;
    private static long lastHitMs, reachMs, targetMs;
    private static double lastReach;
    private static LivingEntity target;

    public static void init() {
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (world.isClient() && entity instanceof LivingEntity living) {
                MinecraftClient mc = MinecraftClient.getInstance();
                if (mc.player != null && player == mc.player) onAttack(mc, living);
            }
            return ActionResult.PASS;
        });
    }

    private static void onAttack(MinecraftClient mc, LivingEntity e) {
        Vec3d eye = mc.player.getEyePos();
        Box b = e.getBoundingBox();
        double x = MathHelper.clamp(eye.x, b.minX, b.maxX);
        double y = MathHelper.clamp(eye.y, b.minY, b.maxY);
        double z = MathHelper.clamp(eye.z, b.minZ, b.maxZ);
        double reach = eye.distanceTo(new Vec3d(x, y, z));
        target = e;
        targetMs = System.currentTimeMillis();
        PENDING.add(new Pending(e, ticks, reach));
    }

    /** Chamado todo tick do cliente. */
    public static void tick(MinecraftClient mc) {
        ticks++;
        if (mc.player == null || mc.world == null) {
            PENDING.clear(); combo = 0; target = null;
            return;
        }

        // tomei dano: o combo acaba
        int ht = mc.player.hurtTime;
        if (ht > lastHurt) combo = 0;
        lastHurt = ht;
        if (combo > 0 && System.currentTimeMillis() - lastHitMs > 3000) combo = 0;

        // um ataque so conta como hit se o alvo realmente levou dano
        for (int i = PENDING.size() - 1; i >= 0; i--) {
            Pending p = PENDING.get(i);
            long age = ticks - p.tick;
            if (age > 10) { PENDING.remove(i); continue; }
            if (age >= 1 && (p.entity.hurtTime > 0 || p.entity.isDead())) {
                LivingEntity hit = p.entity;
                combo++;
                lastHitMs = System.currentTimeMillis();
                lastReach = p.reach;
                reachMs = lastHitMs;
                for (int j = PENDING.size() - 1; j >= 0; j--) {
                    if (PENDING.get(j).entity == hit) PENDING.remove(j);
                }
                hitEffect(mc, hit);
                break;
            }
        }
    }

    private static void hitEffect(MinecraftClient mc, LivingEntity e) {
        if (!Modules.HITFX.enabled || mc.world == null) return;
        int type = Math.max(0, Math.min(FX.length - 1, Modules.HITFX.i("tipo")));
        ThreadLocalRandom rnd = ThreadLocalRandom.current();
        int n = Modules.HITFX.i("qtd");
        for (int i = 0; i < n; i++) {
            mc.world.addParticle(FX[type],
                    e.getX() + (rnd.nextDouble() - 0.5) * e.getWidth() * 1.2,
                    e.getY() + rnd.nextDouble() * e.getHeight(),
                    e.getZ() + (rnd.nextDouble() - 0.5) * e.getWidth() * 1.2,
                    (rnd.nextDouble() - 0.5) * 0.5, rnd.nextDouble() * 0.35, (rnd.nextDouble() - 0.5) * 0.5);
        }
    }

    /** Combo atual (0 se nao ha combo). */
    public static int combo() {
        return combo > 0 && System.currentTimeMillis() - lastHitMs <= 3000 ? combo : 0;
    }

    /** Texto do alcance do ultimo hit (some depois de alguns segundos). */
    public static String reachText() {
        if (reachMs == 0 || System.currentTimeMillis() - reachMs > 4000) return null;
        return String.format(Locale.ROOT, "Alcance: %.2f", lastReach);
    }

    /** Inimigo a mostrar no Alvo: o que voce acabou de bater ou o que esta mirando. */
    public static LivingEntity target(MinecraftClient mc, boolean includeAim) {
        if (includeAim && mc.targetedEntity instanceof LivingEntity aim && aim != mc.player && aim.isAlive()) {
            return aim;
        }
        if (target != null && target.isAlive() && System.currentTimeMillis() - targetMs < 4000) return target;
        return null;
    }
}
