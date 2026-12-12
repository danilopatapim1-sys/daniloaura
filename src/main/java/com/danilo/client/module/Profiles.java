package com.danilo.client.module;

import net.fabricmc.loader.api.FabricLoader;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

public class Profiles {
    public static final String PREFIX = "DAN1:";
    private static final int MAX_CODE = 60_000, MAX_JSON = 200_000;
    public static String current = null;

    public static Path dir() {
        Path p = FabricLoader.getInstance().getConfigDir().resolve("danilo-profiles");
        try { Files.createDirectories(p); } catch (Exception ignored) {}
        return p;
    }

    public static List<String> list() {
        List<String> out = new ArrayList<>();
        try (var stream = Files.list(dir())) {
            stream.forEach(f -> {
                String n = f.getFileName().toString();
                if (n.endsWith(".json")) out.add(n.substring(0, n.length() - 5));
            });
        } catch (Exception ignored) {}
        Collections.sort(out, String.CASE_INSENSITIVE_ORDER);
        return out;
    }

    /** Deixa so letras, numeros, espaco, - e _ (nome de arquivo seguro). */
    public static String clean(String name) {
        if (name == null) return null;
        StringBuilder sb = new StringBuilder();
        for (char c : name.toCharArray()) {
            if (Character.isLetterOrDigit(c) || c == ' ' || c == '-' || c == '_') sb.append(c);
        }
        String s = sb.toString().trim();
        if (s.length() > 24) s = s.substring(0, 24).trim();
        return s.isEmpty() ? null : s;
    }

    private static Path file(String name) { return dir().resolve(name + ".json"); }

    public static boolean save(String name) {
        name = clean(name);
        if (name == null) return false;
        try {
            Files.writeString(file(name), Config.GSON.toJson(Config.snapshot()));
            current = name;
            return true;
        } catch (Exception e) { return false; }
    }

    public static boolean load(String name) {
        name = clean(name);
        if (name == null) return false;
        try {
            Map<String, Double> map = Config.GSON.fromJson(Files.readString(file(name)), Config.MAP_TYPE);
            if (map == null) return false;
            Config.apply(map);
            Config.save();
            current = name;
            return true;
        } catch (Exception e) { return false; }
    }

    public static boolean delete(String name) {
        name = clean(name);
        if (name == null) return false;
        try {
            boolean ok = Files.deleteIfExists(file(name));
            if (name.equals(current)) current = null;
            return ok;
        } catch (Exception e) { return false; }
    }

    /** Codigo para compartilhar (cole no Discord): "DAN1:" + gzip + base64. */
    public static String export(String name) {
        name = clean(name);
        if (name == null) return null;
        try {
            Map<String, Double> map = Config.GSON.fromJson(Files.readString(file(name)), Config.MAP_TYPE);
            return encode(map);
        } catch (Exception e) { return null; }
    }

    private static String encode(Map<String, Double> map) throws Exception {
        byte[] json = Config.GSON.toJson(map).getBytes(StandardCharsets.UTF_8);
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        try (GZIPOutputStream gz = new GZIPOutputStream(bos)) { gz.write(json); }
        return PREFIX + Base64.getEncoder().encodeToString(bos.toByteArray());
    }

    /** Importa um codigo e salva como perfil. Devolve o nome salvo, ou null se o codigo for invalido. */
    public static String importCode(String code, String wantedName) {
        try {
            if (code == null) return null;
            code = code.trim();
            if (!code.startsWith(PREFIX) || code.length() > MAX_CODE) return null;
            byte[] raw = Base64.getDecoder().decode(code.substring(PREFIX.length()).trim());
            byte[] json;
            try (GZIPInputStream gz = new GZIPInputStream(new ByteArrayInputStream(raw))) {
                json = gz.readNBytes(MAX_JSON + 1);
            }
            if (json.length > MAX_JSON) return null;
            Map<String, Double> parsed = Config.GSON.fromJson(new String(json, StandardCharsets.UTF_8), Config.MAP_TYPE);
            if (parsed == null) return null;

            // guarda so chaves que existem e valores validos
            Map<String, Double> clean = new LinkedHashMap<>();
            for (Module m : Modules.ALL) {
                Double e = parsed.get(m.id + ".enabled");
                if (e != null) clean.put(m.id + ".enabled", e > 0.5 ? 1.0 : 0.0);
                for (Setting s : m.settings) {
                    if (s.action) continue;
                    Double v = parsed.get(m.id + "." + s.key);
                    if (v != null && !v.isNaN() && !v.isInfinite()) clean.put(m.id + "." + s.key, v);
                }
                // codigos antigos: cor em 3 sliders (r, g, b) - a config converte ao carregar
                if (m.has("cor")) {
                    for (String leg : new String[]{"r", "g", "b"}) {
                        Double v = parsed.get(m.id + "." + leg);
                        if (v != null && !v.isNaN() && !v.isInfinite()) clean.put(m.id + "." + leg, v);
                    }
                }
            }
            if (clean.isEmpty()) return null;

            String base = clean(wantedName);
            if (base == null) base = "importado";
            String name = base;
            int n = 2;
            while (Files.exists(file(name))) name = base + "-" + (n++);
            Files.writeString(file(name), Config.GSON.toJson(clean));
            return name;
        } catch (Exception e) {
            return null;
        }
    }
}
