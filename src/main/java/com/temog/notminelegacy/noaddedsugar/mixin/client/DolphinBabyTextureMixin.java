package com.temog.notminelegacy.noaddedsugar.mixin.client;

import net.minecraft.client.renderer.entity.DolphinRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.Dolphin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Gives baby dolphins the new vanilla (26.1.2) baby texture, matching the baby dolphin model swap.
 */
@Mixin(value = DolphinRenderer.class, priority = 400)
public abstract class DolphinBabyTextureMixin {

    private static final ResourceLocation NAS_DOLPHIN_BABY =
            new ResourceLocation("noaddedsugar", "textures/entity/dolphin/dolphin_baby.png");

    @Inject(
            method = "getTextureLocation(Lnet/minecraft/world/entity/animal/Dolphin;)Lnet/minecraft/resources/ResourceLocation;",
            at = @At("HEAD"), cancellable = true)
    private void noAddedSugar$babyDolphinTexture(Dolphin dolphin, CallbackInfoReturnable<ResourceLocation> cir) {
        if (dolphin.isBaby()) {
            cir.setReturnValue(NAS_DOLPHIN_BABY);
        }
    }
}
