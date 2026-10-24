package com.temog.notminelegacy.noaddedsugar.mixin.client;

import com.blackgear.vanillabackport.client.level.renderer.entity.mob.ArmadilloRenderer;
import com.blackgear.vanillabackport.common.level.entities.mob.animal.armadillo.Armadillo;

import net.minecraft.resources.ResourceLocation;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Gives baby Vanilla Backport armadillos the new vanilla (26.1.2) baby texture, matching the baby model
 * swap. Gated on {@code vanillabackport}; {@code remap = false} (VB mod-class method + parameter).
 */
@Mixin(value = ArmadilloRenderer.class, remap = false)
public abstract class ArmadilloBabyTextureMixin {

    private static final ResourceLocation NAS_ARMADILLO_BABY =
            new ResourceLocation("noaddedsugar", "textures/entity/armadillo/armadillo_baby.png");

    @Inject(
            method = "getTextureLocation(Lcom/blackgear/vanillabackport/common/level/entities/mob/animal/armadillo/Armadillo;)Lnet/minecraft/resources/ResourceLocation;",
            at = @At("HEAD"), cancellable = true, remap = false)
    private void noAddedSugar$babyArmadilloTexture(Armadillo armadillo, CallbackInfoReturnable<ResourceLocation> cir) {
        if (armadillo.isBaby()) {
            cir.setReturnValue(NAS_ARMADILLO_BABY);
        }
    }
}
