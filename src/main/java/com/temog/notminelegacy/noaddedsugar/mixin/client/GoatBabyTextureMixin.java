package com.temog.notminelegacy.noaddedsugar.mixin.client;

import net.minecraft.client.renderer.entity.GoatRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.goat.Goat;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Gives baby goats the new vanilla baby texture, matching the baby goat model swap. Plain vanilla
 * (26.x) asset shipped by this module; there is no screaming-goat texture variant (screaming is
 * behaviour only).
 */
@Mixin(value = GoatRenderer.class, priority = 400)
public abstract class GoatBabyTextureMixin {

    private static final ResourceLocation NAS_GOAT_BABY =
            new ResourceLocation("noaddedsugar", "textures/entity/goat/goat_baby.png");

    @Inject(
            method = "getTextureLocation(Lnet/minecraft/world/entity/animal/goat/Goat;)Lnet/minecraft/resources/ResourceLocation;",
            at = @At("HEAD"), cancellable = true)
    private void noAddedSugar$babyGoatTexture(Goat goat, CallbackInfoReturnable<ResourceLocation> cir) {
        if (goat.isBaby()) {
            cir.setReturnValue(NAS_GOAT_BABY);
        }
    }
}
