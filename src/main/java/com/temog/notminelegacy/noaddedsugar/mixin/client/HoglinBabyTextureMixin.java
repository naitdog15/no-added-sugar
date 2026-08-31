package com.temog.notminelegacy.noaddedsugar.mixin.client;

import net.minecraft.client.renderer.entity.HoglinRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.hoglin.Hoglin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Gives baby hoglins the new vanilla baby texture, matching the baby hoglin model swap. Plain vanilla
 * 26.x asset; static-final RL.
 */
@Mixin(value = HoglinRenderer.class, priority = 400)
public abstract class HoglinBabyTextureMixin {

    private static final ResourceLocation NAS_HOGLIN_BABY =
            new ResourceLocation("noaddedsugar", "textures/entity/hoglin/hoglin_baby.png");

    @Inject(
            method = "getTextureLocation(Lnet/minecraft/world/entity/monster/hoglin/Hoglin;)Lnet/minecraft/resources/ResourceLocation;",
            at = @At("HEAD"), cancellable = true)
    private void noAddedSugar$babyHoglinTexture(Hoglin hoglin, CallbackInfoReturnable<ResourceLocation> cir) {
        if (hoglin.isBaby()) {
            cir.setReturnValue(NAS_HOGLIN_BABY);
        }
    }
}
