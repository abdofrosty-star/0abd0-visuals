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
        if (Config.Fx.SKY.on) state.skyColor = 0xFF000000 | Config.design.sky;
    }
}
