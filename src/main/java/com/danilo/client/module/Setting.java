package com.danilo.client.module;

import java.util.Locale;

public class Setting {
    public final String key, name;
    /** Tipo: liga/desliga, cor (guardada como 0xRRGGBB) ou botao de acao. Se nenhum, e um slider. */
    public final boolean bool, color, action;
    public final double min, max, step, def;
    public double value;
    public String[] labels;
    public Runnable run;

    private Setting(String key, String name, boolean bool, boolean color, boolean action,
                    double def, double min, double max, double step) {
        this.key = key; this.name = name;
        this.bool = bool; this.color = color; this.action = action;
        this.value = def; this.def = def;
        this.min = min; this.max = max; this.step = step;
    }

    public static Setting bool(String key, String name, boolean def) {
        return new Setting(key, name, true, false, false, def ? 1 : 0, 0, 1, 1);
    }

    public static Setting num(String key, String name, double def, double min, double max, double step) {
        return new Setting(key, name, false, false, false, def, min, max, step);
    }

    /** Cor escolhida no seletor de cores (hue, brilho, paleta, HEX). */
    public static Setting color(String key, String name, int rgb) {
        return new Setting(key, name, false, true, false, rgb & 0xFFFFFF, 0, 0xFFFFFF, 1);
    }

    /** Botao que executa uma acao (nao e salvo na config). */
    public static Setting action(String key, String name, Runnable run) {
        Setting s = new Setting(key, name, false, false, true, 0, 0, 1, 1);
        s.run = run;
        return s;
    }

    public Setting labels(String... l) { this.labels = l; return this; }

    public boolean b() { return value > 0.5; }
    public float f() { return (float) value; }
    public int i() { return (int) Math.round(value); }
    public int rgb() { return ((int) Math.round(value)) & 0xFFFFFF; }

    public void set(double v) {
        if (action) return;
        if (bool) { value = v > 0.5 ? 1 : 0; return; }
        if (color) { value = Math.round(v) & 0xFFFFFFL; return; }
        v = Math.max(min, Math.min(max, v));
        if (step > 0) v = Math.round((v - min) / step) * step + min;
        value = Math.max(min, Math.min(max, v));
    }

    public void reset() { set(def); }

    public String display() {
        if (action) return "";
        if (bool) return b() ? "ON" : "OFF";
        if (color) return String.format(Locale.ROOT, "#%06X", rgb());
        if (labels != null) {
            int idx = Math.max(0, Math.min(labels.length - 1, i()));
            return labels[idx];
        }
        return step >= 1 ? String.valueOf(i()) : String.format(Locale.ROOT, "%.2f", value);
    }
}
