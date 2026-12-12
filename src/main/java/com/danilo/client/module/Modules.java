package com.danilo.client.module;

import net.minecraft.item.Item;
import net.minecraft.item.Items;

import java.util.ArrayList;
import java.util.List;

public class Modules {
    public static final List<Module> ALL = new ArrayList<>();

    // ---------- Tema (cor de destaque do menu/HUD + acoes em massa) ----------
    public static final Module THEME = reg(new Module("tema", "Tema", "Tema", Items.PAINTING, true)
            .add(Setting.color("cor", "Cor de destaque (menu e HUD)", 0xF08A24))
            .add(Setting.color("texto", "Cor padrão do texto do HUD", 0xFFFFFF))
            .add(Setting.num("fundo", "Opacidade do fundo do HUD", 110, 0, 255, 5))
            .add(Setting.bool("barra", "Barrinha de destaque nos blocos", true))
            .add(Setting.bool("sombra", "Sombra nos textos", true))
            .add(Setting.action("pintar", "Pintar TODOS os mods com a cor de destaque", Modules::paintAll))
            .add(Setting.action("resetar", "Voltar todas as cores ao padrão", Modules::resetColors)));

    // ---------- PvP ----------
    public static final Module VIEWMODEL = reg(new Module("viewmodel", "Viewmodel", "PvP", Items.TRIDENT, true)
            .add(Setting.num("x", "Posição X", 0, -1.5, 1.5, 0.05))
            .add(Setting.num("y", "Posição Y", 0, -1.5, 1.5, 0.05))
            .add(Setting.num("z", "Posição Z", 0, -1.5, 1.5, 0.05))
            .add(Setting.num("escala", "Tamanho", 1, 0.2, 2, 0.05))
            .add(Setting.num("rx", "Rotação X", 0, -180, 180, 1))
            .add(Setting.num("ry", "Rotação Y", 0, -180, 180, 1))
            .add(Setting.num("rz", "Rotação Z", 0, -180, 180, 1))
            .add(Setting.bool("esquerda", "Aplicar na mão esquerda", true)));

    // ---------- HUD: vida ----------
    public static final Module BARS = reg(new Module("barras", "Barras de Status", "HUD", Items.GOLDEN_APPLE, true)
            .add(Setting.bool("esconder", "Esconder os ícones do Minecraft", true))
            .add(Setting.num("largura", "Largura de cada grupo", 82, 50, 88, 2))
            .add(Setting.num("altura", "Altura da barra de vida", 9, 6, 14, 1))
            .add(Setting.num("subir", "Subir / descer", 0, -20, 40, 1))
            .add(Setting.bool("icones", "Ícone ao lado da barra", true))
            .add(Setting.bool("numeros", "Mostrar números", true))
            .add(Setting.bool("vida", "Barra de vida", true))
            .add(Setting.bool("armadura", "Barra de armadura", true))
            .add(Setting.bool("fome", "Barra de fome", true))
            .add(Setting.bool("ar", "Barra de ar (debaixo d'água)", true))
            .add(Setting.bool("montaria", "Vida da montaria", true))
            .add(Setting.bool("absorcao", "Absorção (dourado)", true))
            .add(Setting.bool("saturacao", "Saturação da fome", true))
            .add(Setting.bool("estados", "Cor para veneno, wither e gelo", true))
            .add(Setting.bool("dinamica", "Cor da vida muda conforme a vida", false))
            .add(Setting.bool("piscar", "Piscar com pouca vida", true))
            .add(Setting.bool("rastro", "Rastro de dano", true))
            .add(Setting.color("cor_vida", "Cor da vida", 0xE8434B))
            .add(Setting.color("cor_armadura", "Cor da armadura", 0x9FB4CC))
            .add(Setting.color("cor_fome", "Cor da fome", 0xE8923A))
            .add(Setting.color("cor_ar", "Cor do ar", 0x4DB8FF)));

    public static final Module HEALTH = reg(new Module("vida", "Vida dos Jogadores", "HUD", Items.ENCHANTED_GOLDEN_APPLE, true)
            .add(Setting.num("largura", "Largura", 50, 20, 120, 1))
            .add(Setting.num("altura", "Altura", 10, 5, 20, 1))
            .add(Setting.num("escala", "Tamanho", 1, 0.5, 3, 0.1))
            .add(Setting.num("offset", "Altura acima da cabeça", 0.35, 0, 1.5, 0.05))
            .add(Setting.num("fundo", "Fundo (transparência)", 50, 0, 255, 5))
            .add(Setting.num("distancia", "Distância máxima", 64, 8, 128, 4))
            .add(Setting.color("cor", "Cor da barra", 0x3DDC5A))
            .add(Setting.bool("numero", "Mostrar número", true))
            .add(Setting.bool("contorno", "Contorno branco no número", true))
            .add(Setting.bool("rastro_dano", "Rastro de dano", true))
            .add(Setting.bool("cor_dinamica", "Cor muda com a vida", false))
            .add(Setting.bool("segmentos", "Divisórias (a cada 2 de vida)", true))
            .add(Setting.bool("icone", "Coração ao lado", true))
            .add(Setting.bool("estados", "Cor para veneno, wither e gelo", true))
            .add(Setting.bool("absorcao", "Mostrar absorção (dourado)", true))
            .add(Setting.bool("paredes", "Ver pelas paredes", true)));

    public static final Module HITBOX = reg(new Module("hitbox", "Hitbox", "PvP", Items.SHULKER_BOX, false)
            .add(Setting.num("grossura", "Grossura da linha", 3, 1, 10, 1))
            .add(Setting.color("cor", "Cor", 0xFFFFFF))
            .add(Setting.num("a", "Opacidade", 255, 30, 255, 5))
            .add(Setting.bool("todos", "Mostrar em mobs também", false))
            .add(Setting.bool("paredes", "Ver pelas paredes", true)));

    // ---------- HUD: informacoes ----------
    public static final Module FPS = reg(hud("fps", "FPS", Items.LIGHTNING_ROD, 1, 1, true));
    public static final Module CPS = reg(hud("cps", "CPS", Items.SLIME_BALL, 1, 5.8, true));
    public static final Module PING = reg(hud("ping", "Ping", Items.SCULK_SENSOR, 1, 10.6, true));
    public static final Module COORDS = reg(hud("coords", "Coordenadas", Items.RECOVERY_COMPASS, 1, 15.4, false));
    public static final Module DIRECTION = reg(hud("direcao", "Direção (bússola)", Items.COMPASS, 1, 20.2, false));
    public static final Module BIOME = reg(hud("bioma", "Bioma", Items.GRASS_BLOCK, 1, 25, false));
    public static final Module CLOCK = reg(hud("relogio", "Relógio", Items.CLOCK, 1, 29.8, false));
    public static final Module GAMETIME = reg(hud("horajogo", "Hora do jogo", Items.SUNFLOWER, 1, 34.6, false));
    public static final Module SPEED = reg(hud("velocidade", "Velocidade", Items.SUGAR, 1, 39.4, false));
    public static final Module STATE = reg(hud("estado", "Estado do movimento", Items.LEATHER_BOOTS, 1, 44.2, false));
    public static final Module RAM = reg(hud("ram", "Memória (RAM)", Items.COMPARATOR, 1, 49, false));
    public static final Module SERVER = reg(hud("servidor", "Servidor", Items.NAME_TAG, 1, 53.8, false));
    public static final Module NEARBY = reg(hud("perto", "Jogadores por perto", Items.PLAYER_HEAD, 1, 58.6, false)
            .add(Setting.num("raio", "Raio de busca", 64, 16, 128, 4)));
    public static final Module HELD = reg(hud("itemmao", "Item na mão", Items.IRON_PICKAXE, 40, 84, false));

    public static final Module ARMOR = reg(hud("armadura", "Armadura", Items.SHIELD, 88.5, 24, true));
    public static final Module EFFECTS = reg(hud("efeitos", "Efeitos de poção", Items.DRAGON_BREATH, 76, 1, false));
    public static final Module KEYS = reg(hud("keys", "Keystrokes", Items.TRIPWIRE_HOOK, 1, 68, false));
    public static final Module ITEMS = reg(hud("itens", "Contador de itens", Items.ENDER_CHEST, 88.5, 56, false)
            .add(Setting.bool("totem", "Totem", true))
            .add(Setting.bool("gapple", "Maçã dourada", true))
            .add(Setting.bool("perola", "Pérola do Ender", true))
            .add(Setting.bool("pocao", "Poção arremessável", true))
            .add(Setting.bool("cristal", "Cristal", false))
            .add(Setting.bool("flecha", "Flecha", false))
            .add(Setting.bool("teia", "Teia", false))
            .add(Setting.bool("balde", "Balde de água", false))
            .add(Setting.bool("obsidiana", "Obsidiana", false)));

    // ---------- PvP: informacoes de combate ----------
    public static final Module COMBO = reg(hud("combo", "Combo", "PvP", Items.IRON_SWORD, 44.5, 56, false));
    public static final Module REACH = reg(hud("reach", "Alcance (reach)", "PvP", Items.SPYGLASS, 44.5, 60.8, false));
    public static final Module TARGET = reg(hud("alvohud", "Alvo (vida do inimigo)", "PvP", Items.SKELETON_SKULL, 58, 44, false)
            .add(Setting.bool("mirar", "Mostrar também ao mirar no inimigo", true)));

    public static final Module ALERT = reg(new Module("alerta", "Alerta de vida baixa", "PvP", Items.REDSTONE, false)
            .add(Setting.num("limite", "Avisar com até (corações)", 5, 1, 10, 1))
            .add(Setting.num("forca", "Intensidade", 60, 20, 100, 5))
            .add(Setting.num("borda", "Tamanho da borda", 40, 15, 90, 5))
            .add(Setting.color("cor", "Cor do alerta", 0xFF1E1E)));

    public static final Module CROSSHAIR = reg(new Module("mira", "Mira", "PvP", Items.TARGET, false)
            .add(Setting.num("estilo", "Estilo", 0, 0, 3, 1).labels("Cruz", "Círculo", "Ponto", "Quadrado"))
            .add(Setting.num("tamanho", "Tamanho", 6, 1, 20, 1))
            .add(Setting.num("espaco", "Espaço no meio (cruz)", 3, 0, 10, 1))
            .add(Setting.num("grossura", "Grossura", 1, 1, 4, 1))
            .add(Setting.color("cor", "Cor", 0xFFFFFF))
            .add(Setting.bool("ponto", "Ponto no centro", true))
            .add(Setting.bool("contorno", "Contorno preto", true))
            .add(Setting.bool("alvo", "Muda de cor ao mirar num alvo", true))
            .add(Setting.color("cor_alvo", "Cor ao mirar num alvo", 0xFF3B3B)));

    public static final Module SPRINT = reg(new Module("sprint", "Sprint automático", "PvP", Items.RABBIT_FOOT, false));

    public static final Module ZOOM = reg(new Module("zoom", "Zoom (tecla C)", "PvP", Items.ENDER_EYE, true)
            .add(Setting.num("fator", "Força do zoom", 4, 1.5, 10, 0.5)));

    public static final Module LOWFIRE = reg(new Module("fogobaixo", "Fogo baixo", "PvP", Items.FIRE_CHARGE, true)
            .add(Setting.num("baixar", "Quanto baixar", 0.3, 0.05, 0.6, 0.05)));

    public static final Module NOHURT = reg(new Module("semtremor", "Sem tremor de dano", "PvP", Items.CHAINMAIL_HELMET, false));
    public static final Module NOBOB = reg(new Module("sembalanco", "Sem balanço ao andar", "PvP", Items.FEATHER, false));

    // ---------- Cosmetics ----------
    public static final Module HALO = reg(new Module("aureola", "Auréola", "Cosmetics", Items.NETHER_STAR, false)
            .add(Setting.num("raio", "Tamanho", 0.28, 0.15, 0.7, 0.01))
            .add(Setting.num("altura", "Altura", 0.3, 0.05, 1, 0.05))
            .add(Setting.color("cor", "Cor", 0xFFC828))
            .add(Setting.bool("arco", "Cor arco-íris", false))
            .add(Setting.bool("outros", "Mostrar nos outros jogadores", false)));

    public static final Module WINGS = reg(new Module("asas", "Asas", "Cosmetics", Items.PHANTOM_MEMBRANE, false)
            .add(Setting.num("tamanho", "Tamanho", 1, 0.5, 2.5, 0.1))
            .add(Setting.num("batida", "Velocidade das asas", 3, 0, 10, 0.5))
            .add(Setting.color("cor", "Cor", 0x78C8FF))
            .add(Setting.bool("arco", "Cor arco-íris", false))
            .add(Setting.bool("outros", "Mostrar nos outros jogadores", false)));

    public static final Module CROWN = reg(new Module("coroa", "Coroa", "Cosmetics", Items.GOLDEN_HELMET, false)
            .add(Setting.num("tamanho", "Tamanho", 1, 0.5, 2, 0.1))
            .add(Setting.color("cor", "Cor", 0xFFC828))
            .add(Setting.bool("arco", "Cor arco-íris", false))
            .add(Setting.bool("outros", "Mostrar nos outros jogadores", false)));

    public static final Module EARS = reg(new Module("orelhas", "Orelhas de gato", "Cosmetics", Items.COD, false)
            .add(Setting.num("tamanho", "Tamanho", 1, 0.6, 2, 0.1))
            .add(Setting.color("cor", "Cor", 0x2B2B33))
            .add(Setting.color("interno", "Cor de dentro", 0xFF8FB8))
            .add(Setting.bool("arco", "Cor arco-íris", false))
            .add(Setting.bool("outros", "Mostrar nos outros jogadores", false)));

    public static final Module WITCH = reg(new Module("bruxa", "Chapéu de bruxa", "Cosmetics", Items.CARVED_PUMPKIN, false)
            .add(Setting.num("tamanho", "Tamanho", 1, 0.6, 2, 0.1))
            .add(Setting.num("dobra", "Ponta torta", 0.5, 0, 1, 0.05))
            .add(Setting.color("cor", "Cor do chapéu", 0x5B2A86))
            .add(Setting.color("faixa", "Cor da faixa", 0xFFC828))
            .add(Setting.bool("arco", "Cor arco-íris", false))
            .add(Setting.bool("outros", "Mostrar nos outros jogadores", false)));

    public static final Module CAPE = reg(new Module("capa", "Capa", "Cosmetics", Items.LEATHER, false)
            .add(Setting.num("comprimento", "Comprimento", 1, 0.5, 1.6, 0.1))
            .add(Setting.num("largura", "Largura", 1, 0.6, 1.5, 0.1))
            .add(Setting.color("cor", "Cor de cima", 0x7C3AED))
            .add(Setting.color("cor2", "Cor de baixo", 0x2563EB))
            .add(Setting.bool("arco", "Cor arco-íris", false))
            .add(Setting.bool("outros", "Mostrar nos outros jogadores", false)));

    public static final Module TAIL = reg(new Module("cauda", "Cauda", "Cosmetics", Items.BLAZE_ROD, false)
            .add(Setting.num("tamanho", "Tamanho", 1, 0.5, 2, 0.1))
            .add(Setting.num("vel", "Velocidade do balanço", 1.5, 0.2, 5, 0.1))
            .add(Setting.color("cor", "Cor", 0xFF8A3D))
            .add(Setting.bool("arco", "Cor arco-íris", false))
            .add(Setting.bool("outros", "Mostrar nos outros jogadores", false)));

    public static final Module SPHERE = reg(new Module("esfera", "Esfera de energia", "Cosmetics", Items.HEART_OF_THE_SEA, false)
            .add(Setting.num("raio", "Tamanho", 1.1, 0.7, 2.2, 0.05))
            .add(Setting.num("vel", "Velocidade", 1, 0.1, 4, 0.1))
            .add(Setting.num("opacidade", "Opacidade", 120, 30, 255, 5))
            .add(Setting.color("cor", "Cor", 0x4DD2FF))
            .add(Setting.bool("arco", "Cor arco-íris", false))
            .add(Setting.bool("outros", "Mostrar nos outros jogadores", false)));

    public static final Module AURA = reg(new Module("aura", "Aura no chão", "Cosmetics", Items.BEACON, true)
            .add(Setting.num("raio", "Tamanho", 1, 0.5, 3, 0.1))
            .add(Setting.num("aneis", "Anéis", 2, 1, 4, 1))
            .add(Setting.num("vel", "Velocidade", 1, 0.2, 4, 0.1))
            .add(Setting.color("cor", "Cor", 0x8C5AFF))
            .add(Setting.bool("arco", "Cor arco-íris", true))
            .add(Setting.bool("outros", "Mostrar nos outros jogadores", false)));

    public static final Module ORBS = reg(new Module("orbes", "Orbes girando", "Cosmetics", Items.AMETHYST_CLUSTER, true)
            .add(Setting.num("qtd", "Quantidade", 3, 1, 8, 1))
            .add(Setting.num("raio", "Distância", 0.9, 0.5, 2, 0.05))
            .add(Setting.num("vel", "Velocidade", 1.5, 0.2, 5, 0.1))
            .add(Setting.num("tamanho", "Tamanho", 1, 0.5, 2.5, 0.1))
            .add(Setting.color("cor", "Cor", 0xFF78FF))
            .add(Setting.bool("arco", "Cor arco-íris", true))
            .add(Setting.bool("outros", "Mostrar nos outros jogadores", false)));

    public static final Module RIBBON = reg(new Module("fita", "Rastro arco-íris", "Cosmetics", Items.FIREWORK_STAR, false)
            .add(Setting.num("tamanho", "Comprimento", 30, 10, 80, 1))
            .add(Setting.num("altura", "Largura da fita", 0.5, 0.1, 1.2, 0.05))
            .add(Setting.color("cor", "Cor", 0xFFFFFF))
            .add(Setting.bool("arco", "Cor arco-íris", true)));

    public static final Module TRAIL = reg(new Module("rastro", "Rastro (partículas)", "Cosmetics", Items.ELYTRA, false)
            .add(Setting.num("tipo", "Tipo", 0, 0, 7, 1)
                    .labels("Fogo", "Brilho", "Coração", "Fogo azul", "Notas", "Nuvem", "Crítico", "Dragão"))
            .add(Setting.num("qtd", "Quantidade", 3, 1, 10, 1))
            .add(Setting.num("altura", "Altura", 0.1, 0, 1.8, 0.1)));

    public static final Module SPARKLES = reg(new Module("brilhos", "Brilhos", "Cosmetics", Items.AMETHYST_SHARD, true)
            .add(Setting.num("tipo", "Tipo", 0, 0, 5, 1)
                    .labels("Brilho", "Verde", "Encantado", "Glow", "Faísca", "Cera"))
            .add(Setting.num("qtd", "Quantidade", 4, 1, 12, 1)));

    public static final Module HITFX = reg(new Module("efeitohit", "Efeito ao bater", "Cosmetics", Items.BLAZE_POWDER, false)
            .add(Setting.num("tipo", "Efeito", 0, 0, 7, 1)
                    .labels("Crítico", "Encantado", "Coração", "Fogo", "Faísca", "Alma", "Totem", "Brilho"))
            .add(Setting.num("qtd", "Quantidade", 12, 1, 40, 1)));

    public static final Module WEATHER = reg(new Module("clima", "Clima de partículas", "Cosmetics", Items.SNOWBALL, false)
            .add(Setting.num("tipo", "Tipo", 0, 0, 3, 1).labels("Neve", "Folhas de cerejeira", "Cinzas", "Esporos"))
            .add(Setting.num("densidade", "Quantidade", 3, 1, 10, 1))
            .add(Setting.num("raio", "Área", 8, 3, 16, 1)));

    public static final Module TIME = reg(new Module("hora", "Hora do dia", "Cosmetics", Items.DAYLIGHT_DETECTOR, false)
            .add(Setting.num("periodo", "Período", 0, 0, 5, 1)
                    .labels("Dia", "Meio-dia", "Pôr do sol", "Noite", "Meia-noite", "Amanhecer")));

    public static final Module MENUBG = reg(new Module("fundo", "Fundo do Menu", "Cosmetics", Items.GLOW_ITEM_FRAME, true)
            .add(Setting.num("escuro", "Escurecimento da foto", 35, 0, 80, 5))
            .add(Setting.num("vidro", "Transparência do painel", 75, 30, 100, 5)));

    public static final long[] TIME_VALUES = {1000, 6000, 12500, 14000, 18000, 23000};

    // ---------- ajudantes ----------
    private static Module hud(String id, String name, Item icon, double x, double y, boolean enabled) {
        return hud(id, name, "HUD", icon, x, y, enabled);
    }

    private static Module hud(String id, String name, String category, Item icon, double x, double y, boolean enabled) {
        return new Module(id, name, category, icon, enabled)
                .add(Setting.num("x", "Posição horizontal (%)", x, 0, 100, 0.1))
                .add(Setting.num("y", "Posição vertical (%)", y, 0, 100, 0.1))
                .add(Setting.num("escala", "Tamanho", 1, 0.5, 2.5, 0.1))
                .add(Setting.bool("fundo", "Fundo do bloco", true))
                .add(Setting.bool("cortema", "Usar a cor de texto do Tema", true))
                .add(Setting.color("cor", "Cor do texto", 0xFFFFFF));
    }

    /** Cor do texto de um bloco do HUD (a do Tema ou a propria do modulo). */
    public static int hudTextColor(Module m) {
        int rgb = m.has("cortema") && !m.b("cortema") ? m.rgb("cor") : THEME.rgb("texto");
        return 0xFF000000 | rgb;
    }

    /** Pinta todas as cores de todos os mods com a cor de destaque do Tema. */
    public static void paintAll() {
        int c = THEME.rgb("cor");
        for (Module m : ALL) {
            if (m == THEME) continue;
            for (Setting s : m.settings) if (s.color) s.set(c);
            if (m.has("cortema")) m.get("cortema").set(0);
            if (m.has("arco")) m.get("arco").set(0);
        }
    }

    /** Volta todas as cores dos mods (menos o Tema) ao padrao. */
    public static void resetColors() {
        for (Module m : ALL) {
            if (m == THEME) continue;
            for (Setting s : m.settings) if (s.color) s.reset();
            if (m.has("cortema")) m.get("cortema").reset();
            if (m.has("arco")) m.get("arco").reset();
        }
    }

    private static Module reg(Module m) { ALL.add(m); return m; }
}
