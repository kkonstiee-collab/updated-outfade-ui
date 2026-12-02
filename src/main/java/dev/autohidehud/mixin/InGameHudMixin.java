package dev.autohidehud.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.autohidehud.HudFade;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public class InGameHudMixin {

    @Unique
    private boolean autohidehud$pushed = false;

    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void autohidehud$start(DrawContext context, float tickDelta, CallbackInfo ci) {
        HudFade.updateAnimation();

        float a = HudFade.rawAlpha();
        if (a <= 0.003f) {
            // komplett versteckt: gesamtes HUD ueberspringen (Hand bleibt, die wird nicht vom HUD gezeichnet)
            ci.cancel();
            return;
        }

        if (a < 1f) {
            float e = HudFade.eased();
            context.getMatrices().push();
            context.getMatrices().translate(0f, (1f - e) * HudFade.SLIDE_PIXELS, 0f);
            HudFade.rendering = true;
            autohidehud$pushed = true;
        }
    }

    @Inject(method = "render", at = @At("RETURN"))
    private void autohidehud$end(DrawContext context, float tickDelta, CallbackInfo ci) {
        if (autohidehud$pushed) {
            context.getMatrices().pop();
            autohidehud$pushed = false;
        }
        HudFade.rendering = false;
        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
    }
}
