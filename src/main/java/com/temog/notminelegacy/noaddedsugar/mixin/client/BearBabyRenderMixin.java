package com.temog.notminelegacy.noaddedsugar.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.starfish_studios.naturalist.client.renderer.BearRenderer;
import com.starfish_studios.naturalist.common.entity.Bear;
import com.temog.notminelegacy.noaddedsugar.compat.naturalist.CubRenderer;
import com.temog.notminelegacy.noaddedsugar.config.NoAddedSugarConfig;

import net.minecraft.client.renderer.MultiBufferSource;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Replaces rendering of Naturalist's <em>baby</em> bears with the bespoke chibi
 * {@link CubRenderer}/{@code BabyBearModel}. Naturalist's {@code BearRenderer} is a GeckoLib
 * {@code GeoEntityRenderer}; for cubs we cancel its {@code render} at HEAD and draw with a
 * vanilla {@code MobRenderer} instead. Adults are untouched.
 *
 * <p>Gated on {@code naturalist} by {@code NoAddedSugarMixinPlugin}. {@code remap = false}:
 * the method name {@code render} is the one BearRenderer declares against GeckoLib's API,
 * and the descriptor uses the Naturalist {@code Bear} type — no SRG remap applies.
 */
@Mixin(value = BearRenderer.class, remap = false)
public abstract class BearBabyRenderMixin {

    @Inject(
            method = "render(Lcom/starfish_studios/naturalist/common/entity/Bear;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At("HEAD"), cancellable = true, remap = false)
    private void noAddedSugar$renderBabyCub(Bear entity, float entityYaw, float partialTick,
                                            PoseStack poseStack, MultiBufferSource bufferSource,
                                            int packedLight, CallbackInfo ci) {
        if (!NoAddedSugarConfig.BEAR_CUB_ENHANCEMENTS_ENABLED.get()) return;
        if (entity.isBaby()) {
            CubRenderer.renderBaby(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
            ci.cancel();
        }
    }
}
