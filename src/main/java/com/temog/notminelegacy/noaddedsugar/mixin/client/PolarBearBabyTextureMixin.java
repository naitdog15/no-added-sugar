package com.temog.notminelegacy.noaddedsugar.mixin.client;

import net.minecraft.client.renderer.entity.PolarBearRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.PolarBear;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Gives baby polar bears the new vanilla baby texture, matching the baby polar bear model swap.
 * Single plain vanilla (26.x) asset; polar bears have no variants.
 */
@Mixin(value = PolarBearRenderer.class, priority = 400)
public abstract class PolarBearBabyTextureMixin {

    private static final ResourceLocation NAS_POLAR_BEAR_BABY =
            new ResourceLocation("noaddedsugar", "textures/entity/bear/polarbear_baby.png");

    @Inject(
            method = "getTextureLocation(Lnet/minecraft/world/entity/animal/PolarBear;)Lnet/minecraft/resources/ResourceLocation;",
            at = @At("HEAD"), cancellable = true)
    private void noAddedSugar$babyPolarBearTexture(PolarBear bear, CallbackInfoReturnable<ResourceLocation> cir) {
        if (bear.isBaby()) {
            cir.setReturnValue(NAS_POLAR_BEAR_BABY);
        }
    }
}
