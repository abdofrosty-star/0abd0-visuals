package de.abd0.visuals.mixin;

import de.abd0.visuals.SkyDome;
import net.minecraft.client.render.SkyRendering;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SkyRendering.class)
public class SkyMixin {
    @Inject(method = "renderCelestialBodies", at = @At("TAIL"))
    private void abd0$sky(CallbackInfo ci) {
        SkyDome.render();
    }
}
