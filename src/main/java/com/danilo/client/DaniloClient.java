package com.danilo.client;

import com.danilo.client.gui.MenuScreen;
import com.danilo.client.module.Config;
import com.danilo.client.module.Modules;
import com.danilo.client.render.Combat;
import com.danilo.client.render.Cosmetics;
import com.danilo.client.render.HudRender;
import com.danilo.client.render.WorldRender;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class DaniloClient implements ClientModInitializer {
    public static KeyBinding openMenu;
    public static KeyBinding zoomKey;
    private static Boolean savedBob = null;

    @Override
    public void onInitializeClient() {
        Config.load();
        Combat.init();
        openMenu = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.danilo.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "key.categories.danilo"));
        zoomKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.danilo.zoom", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_C, "key.categories.danilo"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenu.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new MenuScreen());
            }
            Cosmetics.tick(client);
            Combat.tick(client);
            tickFeatures(client);
        });

        WorldRenderEvents.AFTER_ENTITIES.register(WorldRender::render);
        HudRenderCallback.EVENT.register(HudRender::render);
    }

    private static void tickFeatures(MinecraftClient c) {
        if (c.player == null || c.world == null) return;

        // sprint automatico
        if (Modules.SPRINT.enabled && c.options.forwardKey.isPressed() && !c.player.isSneaking()
                && !c.player.horizontalCollision && !c.player.isUsingItem()
                && c.player.getHungerManager().getFoodLevel() > 6) {
            c.player.setSprinting(true);
        }

        // sem balanco ao andar
        if (Modules.NOBOB.enabled) {
            if (savedBob == null) savedBob = c.options.getBobView().getValue();
            c.options.getBobView().setValue(false);
        } else if (savedBob != null) {
            c.options.getBobView().setValue(savedBob);
            savedBob = null;
        }

        // hora do dia (so visual, no seu cliente)
        if (Modules.TIME.enabled) {
            int idx = Math.max(0, Math.min(Modules.TIME_VALUES.length - 1, Modules.TIME.i("periodo")));
            c.world.setTimeOfDay(Modules.TIME_VALUES[idx]);
        }
    }
}
