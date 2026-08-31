package com.temog.notminelegacy.noaddedsugar.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.MultiBufferSource;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.violetmoon.quark.content.mobs.client.layer.shiba.ShibaMouthItemLayer;
import org.violetmoon.quark.content.mobs.entity.Shiba;

/**
 * Skips the Shiba mouth-item layer for babies. The layer casts {@code getParentModel()} to
 * {@code ShibaModel} and calls {@code transformToHead}; during our baby model swap the parent model is
 * the bespoke {@code BabyShibaModel} (not a {@code ShibaModel}), which would CCE — and baby shibas don't
 * carry mouth items anyway. Gated on {@code quark}; {@code remap = false}.
 */
@Mixin(value = ShibaMouthItemLayer.class, remap = false)
public abstract class ShibaMouthItemBabyMixin {

    @Inject(
            method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILorg/violetmoon/quark/content/mobs/entity/Shiba;FFFFFF)V",
            at = @At("HEAD"), cancellable = true, remap = false)
    private void noAddedSugar$skipBabyShibaMouthItem(PoseStack poseStack, MultiBufferSource buffer, int packedLight,
                                                     Shiba shiba, float limbSwing, float limbSwingAmount,
                                                     float partialTick, float ageInTicks, float netHeadYaw,
                                                     float headPitch, CallbackInfo ci) {
        if (shiba.isBaby()) {
            ci.cancel();
        }
    }
}
