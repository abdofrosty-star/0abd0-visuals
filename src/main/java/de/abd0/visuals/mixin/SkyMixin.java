package de.abd0.visuals.mixin;

import de.abd0.visuals.Config;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.SkyRendering;
import net.minecraft.client.render.state.SkyRenderState;
import net.minecraft.client.world.ClientWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SkyRendering.class)
public class SkyMixin {
    @Inject(method = "updateRenderState", at = @At("TAIL"))
    private void abd0$sky(ClientWorld world, float tickProgress, Camera camera, SkyRenderState state, CallbackInfo ci) {
        Config.Fx sky = Config.Fx.SKY;
        if (!sky.on) return;
        int rgb = sky.rgb(false);
        if (sky.style == 1) {
            double f = 0.65 + 0.35 * Math.sin(System.currentTimeMillis() / 1000.0 * sky.rate());
            rgb = (int) ((rgb >> 16 & 255) * f) << 16 | (int) ((rgb >> 8 & 255) * f) << 8 | (int) ((rgb & 255) * f);
        }
        state.skyColor = 0xFF000000 | rgb;
    }
}
