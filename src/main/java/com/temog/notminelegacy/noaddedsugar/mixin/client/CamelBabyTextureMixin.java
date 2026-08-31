package com.temog.notminelegacy.noaddedsugar.mixin.client;

import net.minecraft.client.renderer.entity.CamelRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.camel.Camel;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Gives baby camels the new vanilla baby texture, matching the baby camel model swap. Single plain
 * vanilla (26.x) asset; camels have no variants.
 */
@Mixin(value = CamelRenderer.class, priority = 400)
public abstract class CamelBabyTextureMixin {

    private static final ResourceLocation NAS_CAMEL_BABY =
            new ResourceLocation("noaddedsugar", "textures/entity/camel/camel_baby.png");

    @Inject(
            method = "getTextureLocation(Lnet/minecraft/world/entity/animal/camel/Camel;)Lnet/minecraft/resources/ResourceLocation;",
            at = @At("HEAD"), cancellable = true)
    private void noAddedSugar$babyCamelTexture(Camel camel, CallbackInfoReturnable<ResourceLocation> cir) {
        if (camel.isBaby()) {
            cir.setReturnValue(NAS_CAMEL_BABY);
        }
    }
}
