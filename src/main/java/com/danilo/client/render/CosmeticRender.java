package com.danilo.client.render;

import com.danilo.client.module.Module;
import com.danilo.client.module.Modules;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.List;

/** Cosmeticos desenhados no mundo: aureola, asas, coroa, aura, orbes e fita. */
public class CosmeticRender {
    private static int quads;

    public static void render(MinecraftClient mc, MatrixStack ms, Vec3d cam, float td) {
        boolean any = Modules.HALO.enabled || Modules.WINGS.enabled || Modules.CROWN.enabled
                || Modules.AURA.enabled || Modules.ORBS.enabled || Modules.RIBBON.enabled
                || Modules.EARS.enabled || Modules.WITCH.enabled || Modules.CAPE.enabled
                || Modules.TAIL.enabled || Modules.SPHERE.enabled;
        if (!any) return;

        boolean third = !mc.options.getPerspective().isFirstPerson();
        float time = (System.currentTimeMillis() % 100000L) / 1000f;
        Matrix4f mat = ms.peek().getPositionMatrix();

        WorldRender.begin3d(true);
        BufferBuilder bb = Tessellator.getInstance().getBuffer();
        bb.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
        quads = 0;

        for (Entity e : mc.world.getEntities()) {
            if (!(e instanceof PlayerEntity p) || p.isInvisible()) continue;
            boolean self = e == mc.player;
            if (!self && e.squaredDistanceTo(mc.player) > 48 * 48) continue;

            double cx = WorldRender.lerp(td, e.prevX, e.getX()) - cam.x;
            double cy = WorldRender.lerp(td, e.prevY, e.getY()) - cam.y;
            double cz = WorldRender.lerp(td, e.prevZ, e.getZ()) - cam.z;
            float yaw = MathHelper.lerp(td, p.prevBodyYaw, p.bodyYaw);
            float height = p.getHeight() * (p.isSneaking() ? 0.9f : 1f);

            if (Modules.HALO.enabled && show(Modules.HALO, self, true, third))
                halo(bb, mat, cx, cy, cz, height, Modules.HALO);
            if (Modules.CROWN.enabled && show(Modules.CROWN, self, true, third))
                crown(bb, mat, cx, cy, cz, height, Modules.CROWN);
            if (Modules.WINGS.enabled && show(Modules.WINGS, self, true, third))
                wings(bb, mat, cx, cy, cz, yaw, height, Modules.WINGS, time);
            if (Modules.EARS.enabled && show(Modules.EARS, self, true, third))
                ears(bb, mat, head(p, td, cx, cy, cz, height), Modules.EARS);
            if (Modules.WITCH.enabled && show(Modules.WITCH, self, true, third))
                witchHat(bb, mat, head(p, td, cx, cy, cz, height), Modules.WITCH);
            if (Modules.CAPE.enabled && show(Modules.CAPE, self, true, third))
                cape(bb, mat, new Frame(cx, cy, cz, yaw, 0), p, height, Modules.CAPE, time);
            if (Modules.TAIL.enabled && show(Modules.TAIL, self, true, third))
                tail(bb, mat, new Frame(cx, cy, cz, yaw, 0), height, Modules.TAIL, time);
            if (Modules.SPHERE.enabled && show(Modules.SPHERE, self, true, third))
                sphere(bb, mat, cx, cy, cz, height, Modules.SPHERE, time);
            if (Modules.AURA.enabled && show(Modules.AURA, self, false, third))
                aura(bb, mat, cx, cy, cz, Modules.AURA, time);
            if (Modules.ORBS.enabled && show(Modules.ORBS, self, false, third))
                orbs(bb, mat, cx, cy, cz, height, Modules.ORBS, time);
        }

        if (Modules.RIBBON.enabled) ribbon(bb, mat, mc, cam, td);

        BufferBuilder.BuiltBuffer built = bb.end();
        if (quads > 0) BufferRenderer.drawWithGlobalProgram(built);
        else built.release();
        WorldRender.end3d();
    }

    /** Eu vejo sempre (ou so em 3a pessoa); os outros jogadores so se a opcao estiver ligada. */
    private static boolean show(Module m, boolean self, boolean needThird, boolean third) {
        if (self) return !needThird || third;
        return m.b("outros");
    }

    private static int[] rgb(Module m, float offset) {
        if (m.b("arco")) {
            int c = MathHelper.hsvToRgb(((System.currentTimeMillis() % 6000L) / 6000f + offset) % 1f, 0.75f, 1f);
            return new int[]{(c >> 16) & 255, (c >> 8) & 255, c & 255};
        }
        int c = m.rgb("cor");
        return new int[]{(c >> 16) & 255, (c >> 8) & 255, c & 255};
    }

    private static void v(BufferBuilder bb, Matrix4f m, double x, double y, double z, int[] c, int a) {
        bb.vertex(m, (float) x, (float) y, (float) z).color(c[0], c[1], c[2], a).next();
    }

    private static void line(BufferBuilder bb, Matrix4f m, double ax, double ay, double az,
                             double bx, double by, double bz, float th, int[] c, int a) {
        WorldRender.line(bb, m, ax, ay, az, bx, by, bz, th, c[0], c[1], c[2], a);
        quads++;
    }

    // ---------- ajudantes para formas preenchidas ----------

    /** Sistema de coordenadas (direita, cima, frente) de uma cabeca ou corpo. */
    private static final class Frame {
        final double ox, oy, oz, rx, rz, ux, uy, uz, fx, fy, fz;

        Frame(double ox, double oy, double oz, float yawDeg, float pitchDeg) {
            this.ox = ox; this.oy = oy; this.oz = oz;
            double y = Math.toRadians(yawDeg), p = Math.toRadians(pitchDeg);
            fx = -Math.sin(y) * Math.cos(p);
            fy = -Math.sin(p);
            fz = Math.cos(y) * Math.cos(p);
            rx = -Math.cos(y);
            rz = -Math.sin(y);
            // cima = direita x frente
            ux = -rz * fy;
            uy = rz * fx - rx * fz;
            uz = rx * fy;
        }

        double[] pt(double r, double u, double f) {
            return new double[]{ox + rx * r + ux * u + fx * f, oy + uy * u + fy * f, oz + rz * r + uz * u + fz * f};
        }
    }

    private static Frame head(PlayerEntity p, float td, double cx, double cy, double cz, float height) {
        float yaw = MathHelper.lerp(td, p.prevHeadYaw, p.headYaw);
        float pitch = MathHelper.lerp(td, p.prevPitch, p.getPitch());
        return new Frame(cx, cy + height - 0.25, cz, yaw, pitch);
    }

    private static void vp(BufferBuilder bb, Matrix4f m, double[] p, int[] c, int a) {
        bb.vertex(m, (float) p[0], (float) p[1], (float) p[2]).color(c[0], c[1], c[2], a).next();
    }

    private static void quad(BufferBuilder bb, Matrix4f m, double[] a, double[] b, double[] c, double[] d, int[] col, int al) {
        vp(bb, m, a, col, al); vp(bb, m, b, col, al); vp(bb, m, c, col, al); vp(bb, m, d, col, al);
        quads++;
    }

    private static void tri(BufferBuilder bb, Matrix4f m, double[] a, double[] b, double[] c, int[] col, int al) {
        vp(bb, m, a, col, al); vp(bb, m, b, col, al); vp(bb, m, c, col, al); vp(bb, m, c, col, al);
        quads++;
    }

    private static void ln(BufferBuilder bb, Matrix4f m, double[] a, double[] b, float th, int[] c, int al) {
        line(bb, m, a[0], a[1], a[2], b[0], b[1], b[2], th, c, al);
    }

    private static int[] mixc(int[] a, int[] b, float t) {
        return new int[]{(int) (a[0] + (b[0] - a[0]) * t), (int) (a[1] + (b[1] - a[1]) * t), (int) (a[2] + (b[2] - a[2]) * t)};
    }

    private static int[] dim(int[] c, float f) {
        return new int[]{Math.min(255, (int) (c[0] * f)), Math.min(255, (int) (c[1] * f)), Math.min(255, (int) (c[2] * f))};
    }

    private static int[] rgbOf(int c) {
        return new int[]{(c >> 16) & 255, (c >> 8) & 255, c & 255};
    }

    // ---------- orelhas de gato ----------
    private static void ears(BufferBuilder bb, Matrix4f m, Frame f, Module e) {
        float sz = e.f("tamanho");
        int[] inner = rgbOf(e.rgb("interno"));
        for (int side = -1; side <= 1; side += 2) {
            int[] c = rgb(e, side > 0 ? 0f : 0.5f);
            double rr = 0.16 * side;
            double[] a = f.pt(rr - 0.095 * sz, 0.24, -0.03);
            double[] b = f.pt(rr + 0.095 * sz, 0.24, -0.03);
            double[] tip = f.pt(rr * 1.12, 0.24 + 0.27 * sz, -0.03);
            tri(bb, m, a, b, tip, c, 245);
            double[] a2 = f.pt(rr - 0.05 * sz, 0.255, -0.015);
            double[] b2 = f.pt(rr + 0.05 * sz, 0.255, -0.015);
            double[] t2 = f.pt(rr * 1.1, 0.24 + 0.19 * sz, -0.015);
            tri(bb, m, a2, b2, t2, inner, 250);
            ln(bb, m, a, tip, 0.02f, dim(c, 0.6f), 255);
            ln(bb, m, b, tip, 0.02f, dim(c, 0.6f), 255);
        }
    }

    // ---------- chapeu de bruxa ----------
    private static void witchHat(BufferBuilder bb, Matrix4f m, Frame f, Module w) {
        float sz = w.f("tamanho");
        double bend = w.f("dobra");
        int[] body = rgb(w, 0f);
        int[] band = rgbOf(w.rgb("faixa"));
        int seg = 18, levels = 6;
        double base = 0.25;
        // aba (disco)
        double rb = 0.46 * sz;
        for (int i = 0; i < seg; i++) {
            double a1 = Math.PI * 2 * i / seg, a2 = Math.PI * 2 * (i + 1) / seg;
            double[] c0 = f.pt(0, base, 0);
            double[] p1 = f.pt(Math.cos(a1) * rb, base, Math.sin(a1) * rb);
            double[] p2 = f.pt(Math.cos(a2) * rb, base, Math.sin(a2) * rb);
            quad(bb, m, c0, p1, p2, c0, dim(body, 0.8f), 250);
        }
        // cone torto
        for (int k = 0; k < levels; k++) {
            double t1 = k / (double) levels, t2 = (k + 1) / (double) levels;
            double r1 = 0.27 * sz * (1 - t1) + 0.01, r2 = 0.27 * sz * (1 - t2) + 0.01;
            double u1 = base + 0.62 * sz * t1, u2 = base + 0.62 * sz * t2;
            double b1 = -0.28 * bend * sz * t1 * t1, b2 = -0.28 * bend * sz * t2 * t2;
            int[] c = (k == 0) ? band : mixc(body, dim(body, 1.4f), (float) t1);
            for (int i = 0; i < seg; i++) {
                double a1 = Math.PI * 2 * i / seg, a2 = Math.PI * 2 * (i + 1) / seg;
                double[] p1 = f.pt(Math.cos(a1) * r1, u1, Math.sin(a1) * r1 + b1);
                double[] p2 = f.pt(Math.cos(a2) * r1, u1, Math.sin(a2) * r1 + b1);
                double[] p3 = f.pt(Math.cos(a2) * r2, u2, Math.sin(a2) * r2 + b2);
                double[] p4 = f.pt(Math.cos(a1) * r2, u2, Math.sin(a1) * r2 + b2);
                quad(bb, m, p1, p2, p3, p4, (i % 2 == 0) ? c : dim(c, 0.88f), 250);
            }
        }
    }

    // ---------- capa ----------
    private static void cape(BufferBuilder bb, Matrix4f m, Frame f, PlayerEntity p, float height, Module c, float time) {
        double len = Math.max(0.6, height * 0.62) * c.f("comprimento");
        double half = 0.27 * c.f("largura");
        double top = height * 0.83;
        double speed = Math.hypot(p.getX() - p.prevX, p.getZ() - p.prevZ);
        double sway = Math.min(0.5, speed * 1.8);
        int n = 6, rows = 6;
        int[] c1 = rgb(c, 0f), c2 = rgbOf(c.rgb("cor2"));
        double[][][] g = new double[n + 1][rows + 1][];
        for (int i = 0; i <= n; i++) {
            double r = (i / (double) n - 0.5) * 2 * half;
            for (int j = 0; j <= rows; j++) {
                double t = j / (double) rows;
                double back = 0.13 + sway * t * t + 0.02 * t
                        + Math.sin(time * 2.2 + t * 3 + i * 0.3) * 0.015 * (1 + speed * 10) * t;
                g[i][j] = f.pt(r, top - len * t * (1 - 0.25 * sway), -back);
            }
        }
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < rows; j++) {
                float t = (j + 0.5f) / rows;
                int[] col = c.b("arco") ? rgb(c, i / (float) n + t * 0.2f) : mixc(c1, c2, t);
                quad(bb, m, g[i][j], g[i + 1][j], g[i + 1][j + 1], g[i][j + 1], col, 240);
            }
        }
    }

    // ---------- cauda ----------
    private static void tail(BufferBuilder bb, Matrix4f m, Frame f, float height, Module t, float time) {
        float sz = t.f("tamanho");
        float vel = t.f("vel");
        int n = 12;
        double[] prev = f.pt(0, height * 0.42, -0.16);
        for (int k = 1; k <= n; k++) {
            double s = k / (double) n;
            double r = Math.sin(time * vel * 2 - k * 0.5) * (0.04 + 0.12 * s) * sz;
            double u = height * 0.40 + Math.sin(s * Math.PI * 0.9) * 0.22 * sz;
            double fw = -0.16 - 0.75 * s * sz;
            double[] cur = f.pt(r, u, fw);
            int[] col = rgb(t, (float) s * 0.6f);
            if (k > n - 3) col = mixc(col, new int[]{255, 255, 255}, 0.6f);
            ln(bb, m, prev, cur, (float) ((0.075 - 0.04 * s) * sz), col, 245);
            prev = cur;
        }
    }

    // ---------- esfera de energia ----------
    private static void sphere(BufferBuilder bb, Matrix4f m, double cx, double cy, double cz, float height,
                               Module s, float time) {
        double R = s.f("raio");
        double mid = cy + height * 0.5;
        int al = s.i("opacidade");
        float vel = s.f("vel");
        int seg = 28;
        double[] lats = {-0.6, 0, 0.6};
        for (double lat : lats) {
            double y = mid + R * lat, rr = R * Math.sqrt(1 - lat * lat);
            for (int i = 0; i < seg; i++) {
                double a1 = Math.PI * 2 * i / seg + time * vel, a2 = Math.PI * 2 * (i + 1) / seg + time * vel;
                int[] c = rgb(s, i / (float) seg);
                line(bb, m, cx + Math.cos(a1) * rr, y, cz + Math.sin(a1) * rr,
                        cx + Math.cos(a2) * rr, y, cz + Math.sin(a2) * rr, 0.022f, c, al);
            }
        }
        for (int k = 0; k < 4; k++) {
            double phi = time * vel * 0.7 + k * Math.PI / 4;
            for (int i = 0; i < seg; i++) {
                double t1 = Math.PI * 2 * i / seg, t2 = Math.PI * 2 * (i + 1) / seg;
                int[] c = rgb(s, i / (float) seg);
                line(bb, m,
                        cx + R * Math.cos(t1) * Math.cos(phi), mid + R * Math.sin(t1), cz + R * Math.cos(t1) * Math.sin(phi),
                        cx + R * Math.cos(t2) * Math.cos(phi), mid + R * Math.sin(t2), cz + R * Math.cos(t2) * Math.sin(phi),
                        0.022f, c, al);
            }
        }
    }

    // ---------- aureola ----------
    private static void halo(BufferBuilder bb, Matrix4f m, double cx, double cy, double cz, float height, Module h) {
        double r = h.f("raio"), y = cy + height + h.f("altura");
        int seg = 36;
        for (int i = 0; i < seg; i++) {
            double a1 = Math.PI * 2 * i / seg, a2 = Math.PI * 2 * (i + 1) / seg;
            int[] c = rgb(h, i / (float) seg);
            line(bb, m, cx + Math.cos(a1) * r, y, cz + Math.sin(a1) * r,
                    cx + Math.cos(a2) * r, y, cz + Math.sin(a2) * r, 0.035f, c, 235);
            line(bb, m, cx + Math.cos(a1) * r * 1.07, y, cz + Math.sin(a1) * r * 1.07,
                    cx + Math.cos(a2) * r * 1.07, y, cz + Math.sin(a2) * r * 1.07, 0.08f, c, 55);   // brilho
        }
    }

    // ---------- coroa ----------
    private static void crown(BufferBuilder bb, Matrix4f m, double cx, double cy, double cz, float height, Module cr) {
        float sz = cr.f("tamanho");
        double r = 0.27 * sz, y0 = cy + height + 0.03;
        int spikes = 5;
        for (int k = 0; k < spikes; k++) {
            double aP = Math.PI * 2 * k / spikes, aV = Math.PI * 2 * (k + 0.5) / spikes, aN = Math.PI * 2 * (k + 1) / spikes;
            int[] c = rgb(cr, k / (float) spikes);
            double px = cx + Math.cos(aP) * r, pz = cz + Math.sin(aP) * r, py = y0 + 0.2 * sz;
            double vx = cx + Math.cos(aV) * r, vz = cz + Math.sin(aV) * r, vy = y0 + 0.06 * sz;
            double nx = cx + Math.cos(aN) * r, nz = cz + Math.sin(aN) * r, ny = y0 + 0.2 * sz;
            line(bb, m, px, py, pz, vx, vy, vz, 0.035f, c, 240);
            line(bb, m, vx, vy, vz, nx, ny, nz, 0.035f, c, 240);
            // base
            double bx = cx + Math.cos(aP) * r, bz = cz + Math.sin(aP) * r;
            double b2x = cx + Math.cos(aV) * r, b2z = cz + Math.sin(aV) * r;
            line(bb, m, bx, y0, bz, b2x, y0, b2z, 0.045f, c, 240);
            double b3x = cx + Math.cos(aN) * r, b3z = cz + Math.sin(aN) * r;
            line(bb, m, b2x, y0, b2z, b3x, y0, b3z, 0.045f, c, 240);
            // pontinha brilhante
            line(bb, m, px, py, pz, px, py + 0.04, pz, 0.06f, new int[]{255, 255, 255}, 220);
        }
    }

    // ---------- asas ----------
    private static void wings(BufferBuilder bb, Matrix4f m, double cx, double cy, double cz, float yawDeg,
                              float height, Module w, float time) {
        float size = w.f("tamanho");
        double yaw = Math.toRadians(yawDeg);
        double fx = -Math.sin(yaw), fz = Math.cos(yaw);        // frente
        double rx = -Math.cos(yaw), rz = -Math.sin(yaw);       // direita
        double bx = -fx, bz = -fz;                              // tras
        double baseY = cy + height * 0.72;
        double ox = cx + bx * 0.2, oz = cz + bz * 0.2;
        double flap = Math.sin(time * w.f("batida") * 2.0) * 0.35;
        int n = 7;

        for (int side = -1; side <= 1; side += 2) {
            double[][] tip = new double[n][3];
            for (int i = 0; i < n; i++) {
                double a = Math.toRadians(-15 + i * (110.0 / (n - 1))) + flap;
                double len = size * (0.55 + 0.7 * Math.sin(Math.PI * (i + 0.5) / n));
                double back = 0.45 - 0.25 * Math.sin(a);
                double norm = Math.sqrt(1 + back * back);
                double lat = Math.cos(a) * side, up = Math.sin(a);
                tip[i][0] = ox + (lat * rx + back * bx) / norm * len;
                tip[i][1] = baseY + up / norm * len;
                tip[i][2] = oz + (lat * rz + back * bz) / norm * len;
            }
            for (int i = 0; i < n - 1; i++) {
                int[] c = rgb(w, (i + (side > 0 ? 0 : n)) / (float) (2 * n));
                // membrana (triangulo origem, ponta i, ponta i+1)
                v(bb, m, ox, baseY, oz, c, 200);
                v(bb, m, tip[i][0], tip[i][1], tip[i][2], c, 90);
                v(bb, m, tip[i + 1][0], tip[i + 1][1], tip[i + 1][2], c, 90);
                v(bb, m, tip[i + 1][0], tip[i + 1][1], tip[i + 1][2], c, 90);
                quads++;
            }
            for (int i = 0; i < n; i++) {
                int[] c = rgb(w, (i + (side > 0 ? 0 : n)) / (float) (2 * n));
                int[] dark = {c[0] * 6 / 10, c[1] * 6 / 10, c[2] * 6 / 10};
                line(bb, m, ox, baseY, oz, tip[i][0], tip[i][1], tip[i][2], 0.028f, dark, 230);
            }
        }
    }

    // ---------- aura no chao ----------
    private static void aura(BufferBuilder bb, Matrix4f m, double cx, double cy, double cz, Module a, float time) {
        int rings = a.i("aneis");
        double base = a.f("raio");
        float vel = a.f("vel");
        for (int k = 0; k < rings; k++) {
            double rr = base * (0.55 + 0.45 * (k + 1) / rings) * (1 + 0.04 * Math.sin(time * 2 + k));
            double rot = time * vel * (k % 2 == 0 ? 1 : -1) + k * 0.7;
            int dashes = 8 + k * 2;
            double step = Math.PI * 2 / dashes;
            for (int d = 0; d < dashes; d++) {
                double s = rot + d * step, e = s + step * 0.6;
                int[] c = rgb(a, d / (float) dashes + k * 0.1f);
                int parts = 4;
                for (int q = 0; q < parts; q++) {
                    double a1 = s + (e - s) * q / parts, a2 = s + (e - s) * (q + 1) / parts;
                    line(bb, m, cx + Math.cos(a1) * rr, cy + 0.03, cz + Math.sin(a1) * rr,
                            cx + Math.cos(a2) * rr, cy + 0.03, cz + Math.sin(a2) * rr, 0.05f, c, 210);
                }
            }
        }
    }

    // ---------- orbes ----------
    private static void orbs(BufferBuilder bb, Matrix4f m, double cx, double cy, double cz, float height,
                             Module o, float time) {
        int n = o.i("qtd");
        double radius = o.f("raio");
        float vel = o.f("vel");
        float sz = 0.07f * o.f("tamanho");
        for (int i = 0; i < n; i++) {
            double ang = time * vel + i * Math.PI * 2 / n;
            double ox = cx + Math.cos(ang) * radius, oz = cz + Math.sin(ang) * radius;
            double oy = cy + height * 0.55 + Math.sin(time * 2 + i * 1.3) * 0.25;
            int[] c = rgb(o, i / (float) n);
            for (int pass = 0; pass < 2; pass++) {
                double s = pass == 0 ? sz * 1.9 : sz;
                float th = pass == 0 ? 0.07f * o.f("tamanho") : 0.03f * o.f("tamanho");
                int al = pass == 0 ? 70 : 245;
                int[] cc = pass == 0 ? c : new int[]{Math.min(255, c[0] + 60), Math.min(255, c[1] + 60), Math.min(255, c[2] + 60)};
                line(bb, m, ox - s, oy, oz, ox + s, oy, oz, th, cc, al);
                line(bb, m, ox, oy - s, oz, ox, oy + s, oz, th, cc, al);
                line(bb, m, ox, oy, oz - s, ox, oy, oz + s, th, cc, al);
            }
        }
    }

    // ---------- fita arco-iris ----------
    private static void ribbon(BufferBuilder bb, Matrix4f m, MinecraftClient mc, Vec3d cam, float td) {
        Module r = Modules.RIBBON;
        List<double[]> pts = new ArrayList<>(Cosmetics.HISTORY);
        Entity p = mc.player;
        pts.add(new double[]{WorldRender.lerp(td, p.prevX, p.getX()), WorldRender.lerp(td, p.prevY, p.getY()),
                WorldRender.lerp(td, p.prevZ, p.getZ())});
        int n = pts.size();
        if (n < 2) return;
        float width = r.f("altura");
        for (int i = 0; i < n - 1; i++) {
            double[] a = pts.get(i), b = pts.get(i + 1);
            float t1 = i / (float) (n - 1), t2 = (i + 1) / (float) (n - 1);
            int[] c1 = rgb(r, t1 * 0.8f), c2 = rgb(r, t2 * 0.8f);
            int al1 = (int) (30 + 200 * t1), al2 = (int) (30 + 200 * t2);
            double h1 = width * (0.3 + 0.7 * t1), h2 = width * (0.3 + 0.7 * t2);
            double y1 = 0.15;
            v(bb, m, a[0] - cam.x, a[1] + y1 - cam.y, a[2] - cam.z, c1, al1);
            v(bb, m, b[0] - cam.x, b[1] + y1 - cam.y, b[2] - cam.z, c2, al2);
            v(bb, m, b[0] - cam.x, b[1] + y1 + h2 - cam.y, b[2] - cam.z, c2, al2);
            v(bb, m, a[0] - cam.x, a[1] + y1 + h1 - cam.y, a[2] - cam.z, c1, al1);
            quads++;
        }
    }
}
