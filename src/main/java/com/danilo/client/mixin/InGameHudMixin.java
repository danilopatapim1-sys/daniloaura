package com.danilo.client.mixin;

import com.danilo.client.module.Modules;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public class InGameHudMixin {
    @Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true, require = 0)
    private void danilo$crosshair(DrawContext context, CallbackInfo ci) {
        if (Modules.CROSSHAIR.enabled) ci.cancel();
    }

    /** Esconde vida, armadura, fome e ar do Minecraft quando as Barras de Status estao ligadas. */
    @Inject(method = "renderStatusBars", at = @At("HEAD"), cancellable = true, require = 0)
    private void danilo$statusBars(DrawContext context, CallbackInfo ci) {
        if (Modules.BARS.enabled && Modules.BARS.b("esconder")) ci.cancel();
    }

    @Inject(method = "renderMountHealth", at = @At("HEAD"), cancellable = true, require = 0)
    private void danilo$mountHealth(DrawContext context, CallbackInfo ci) {
        if (Modules.BARS.enabled && Modules.BARS.b("esconder")) ci.cancel();
    }
}
