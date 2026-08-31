package com.temog.notminelegacy.noaddedsugar.mixin.client;

import net.minecraft.resources.ResourceLocation;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import twilightforest.client.renderer.entity.WinterWolfRenderer;
import twilightforest.entity.monster.HostileWolf;

/**
 * Baby Twilight Forest Winter Wolf → the pale-silver recoloured wolf-pup texture (see
 * {@code gen_tf_wolf_baby.py}). Gated {@code twilightforest}, {@code remap = false}.
 */
@Mixin(value = WinterWolfRenderer.class, remap = false)
public abstract class WinterWolfBabyTextureMixin {

    private static final ResourceLocation NAS_WINTER_WOLF_BABY =
            new ResourceLocation("noaddedsugar", "textures/entity/twilightforest/winter_wolf_baby.png");

    @Inject(
            method = "getTextureLocation(Ltwilightforest/entity/monster/HostileWolf;)Lnet/minecraft/resources/ResourceLocation;",
            at = @At("HEAD"), cancellable = true, remap = false)
    private void noAddedSugar$babyWinterWolfTexture(HostileWolf wolf, CallbackInfoReturnable<ResourceLocation> cir) {
        if (wolf.isBaby()) {
            cir.setReturnValue(NAS_WINTER_WOLF_BABY);
        }
    }
}
