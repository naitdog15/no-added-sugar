package com.temog.notminelegacy.noaddedsugar.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import twilightforest.client.renderer.entity.MistWolfRenderer;
import twilightforest.client.renderer.entity.WinterWolfRenderer;
import twilightforest.entity.monster.HostileWolf;

/**
 * Mist/Winter wolf renderers scale the model 1.9× (these are big wolves). Skip that for babies so the
 * wolf-pup model renders at pup size instead of a 1.9× giant pup. Gated {@code twilightforest},
 * {@code remap = false}.
 */
@Mixin(value = {MistWolfRenderer.class, WinterWolfRenderer.class}, remap = false)
public abstract class MistWinterWolfBabyScaleMixin {

    @Inject(
            method = "scale(Ltwilightforest/entity/monster/HostileWolf;Lcom/mojang/blaze3d/vertex/PoseStack;F)V",
            at = @At("HEAD"), cancellable = true, remap = false)
    private void noAddedSugar$skipBabyScale(HostileWolf entity, PoseStack stack, float partialTicks, CallbackInfo ci) {
        if (entity.isBaby()) {
            ci.cancel();
        }
    }
}
