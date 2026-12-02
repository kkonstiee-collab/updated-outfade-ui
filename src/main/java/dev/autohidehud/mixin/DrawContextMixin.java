package dev.autohidehud.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.autohidehud.HudFade;
import net.minecraft.client.gui.DrawContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Alle HUD-Texturen (Hotbar, Herzen, Hunger, Ruestung, XP, Fadenkreuz ...)
 * laufen durch drawTexturedQuad. Waehrend des HUD-Renderns wird hier die Transparenz gesetzt.
 */
@Mixin(DrawContext.class)
public class DrawContextMixin {

    @Inject(method = "drawTexturedQuad", at = @At("HEAD"), require = 0)
    private void autohidehud$alphaOn(CallbackInfo ci) {
        if (HudFade.rendering) {
            RenderSystem.setShaderColor(1f, 1f, 1f, HudFade.eased());
        }
    }

    @Inject(method = "drawTexturedQuad", at = @At("RETURN"), require = 0)
    private void autohidehud$alphaOff(CallbackInfo ci) {
        if (HudFade.rendering) {
            RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        }
    }
}
