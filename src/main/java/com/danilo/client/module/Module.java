package com.danilo.client.module;

import net.minecraft.item.Item;

import java.util.ArrayList;
import java.util.List;

public class Module {
    public final String id, name, category;
    public final Item icon;
    public boolean enabled;
    public final List<Setting> settings = new ArrayList<>();

    public Module(String id, String name, String category, Item icon, boolean enabled) {
        this.id = id; this.name = name; this.category = category;
        this.icon = icon; this.enabled = enabled;
    }

    public Module add(Setting s) { settings.add(s); return this; }

    public Setting get(String key) {
        for (Setting s : settings) if (s.key.equals(key)) return s;
        throw new IllegalArgumentException("Setting nao existe: " + key);
    }

    public boolean has(String key) {
        for (Setting s : settings) if (s.key.equals(key)) return true;
        return false;
    }

    public float f(String key) { return get(key).f(); }
    public int rgb(String key) { return get(key).rgb(); }
    public boolean b(String key) { return get(key).b(); }
    public int i(String key) { return get(key).i(); }
}
