package com.temog.notminelegacy.noaddedsugar.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.starfish_studios.naturalist.client.renderer.DuckRenderer;
import com.starfish_studios.naturalist.common.entity.Duck;
import com.temog.notminelegacy.noaddedsugar.compat.naturalist.DucklingRenderer;

import net.minecraft.client.renderer.MultiBufferSource;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Replaces the rendering of Naturalist's <em>baby</em> ducks with our bespoke chick-like
 * {@link DucklingRenderer}/{@code BabyDuckModel}. Naturalist's {@code DuckRenderer} is a GeckoLib
 * {@code GeoEntityRenderer}; for babies we cancel its {@code render} at HEAD and draw the duckling via a
 * vanilla {@code MobRenderer} instead. Adults are untouched.
 *
 * <p>Gated on {@code naturalist} by {@code NoAddedSugarMixinPlugin} (so the mod-class references only
 * load when the mod is present). {@code remap = false}: {@code render} is the official member name a mod
 * class overrides, and the descriptor references the Naturalist {@code Duck} type — no SRG remap applies.
 * The full descriptor disambiguates the real {@code render(Duck, …)} from the synthetic
 * {@code render(Entity, …)} bridge.
 */
@Mixin(value = DuckRenderer.class, remap = false)
public abstract class DuckBabyRenderMixin {

    @Inject(
            method = "render(Lcom/starfish_studios/naturalist/common/entity/Duck;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At("HEAD"), cancellable = true, remap = false)
    private void noAddedSugar$renderBabyDuckling(Duck entity, float entityYaw, float partialTick,
                                                 PoseStack poseStack, MultiBufferSource bufferSource,
                                                 int packedLight, CallbackInfo ci) {
        if (entity.isBaby()) {
            DucklingRenderer.renderBaby(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
            ci.cancel();
        }
    }
}
