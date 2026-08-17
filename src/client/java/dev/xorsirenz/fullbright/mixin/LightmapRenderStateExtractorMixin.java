package dev.xorsirenz.fullbright.mixin;

import dev.xorsirenz.fullbright.FullbrightClient;
import net.minecraft.client.renderer.LightmapRenderStateExtractor;
import net.minecraft.client.renderer.state.LightmapRenderState;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LightmapRenderStateExtractor.class)
public class LightmapRenderStateExtractorMixin {

    private static final Vector3fc WHITE = new Vector3f(1.0F, 1.0F, 1.0F);

    @Inject(method = "extract", at = @At("TAIL"))
    private void fullbright$apply(
            LightmapRenderState state,
            float partialTick,
            CallbackInfo ci) {

        if (!FullbrightClient.isEnabled()) {
            return;
        }

        state.ambientColor = WHITE;
        state.skyLightColor = WHITE;
        state.blockLightTint = WHITE;

        state.skyFactor = 1.0F;
        state.blockFactor = 1.0F;
        state.brightness = 1.0F;

        state.darknessEffectScale = 0.0F;
        state.bossOverlayWorldDarkening = 0.0F;
        state.nightVisionEffectIntensity = 0.0F;

        state.needsUpdate = true;
    }
}
