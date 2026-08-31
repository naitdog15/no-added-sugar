package com.temog.notminelegacy.noaddedsugar.mixin.client;

import net.minecraft.client.renderer.entity.ZoglinRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.Zoglin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Gives baby zoglins the new vanilla baby texture, matching the baby hoglin model swap (baby zoglins
 * reuse the baby hoglin mesh). Plain vanilla 26.x asset; static-final RL.
 */
@Mixin(value = ZoglinRenderer.class, priority = 400)
public abstract class ZoglinBabyTextureMixin {

    private static final ResourceLocation NAS_ZOGLIN_BABY =
            new ResourceLocation("noaddedsugar", "textures/entity/hoglin/zoglin_baby.png");

    @Inject(
            method = "getTextureLocation(Lnet/minecraft/world/entity/monster/Zoglin;)Lnet/minecraft/resources/ResourceLocation;",
            at = @At("HEAD"), cancellable = true)
    private void noAddedSugar$babyZoglinTexture(Zoglin zoglin, CallbackInfoReturnable<ResourceLocation> cir) {
        if (zoglin.isBaby()) {
            cir.setReturnValue(NAS_ZOGLIN_BABY);
        }
    }
}
