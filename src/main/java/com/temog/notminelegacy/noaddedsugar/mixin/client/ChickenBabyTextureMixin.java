package com.temog.notminelegacy.noaddedsugar.mixin.client;

import com.temog.notminelegacy.noaddedsugar.client.ChickenVariantResolver;

import net.minecraft.client.renderer.entity.ChickenRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.Chicken;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Gives baby chickens a baby texture matching the variant chosen by whichever providers are present
 * (see {@link ChickenVariantResolver}). Priority 400 — ahead of Building Bridges (500) and
 * Quark/VB (1000). Babies → baby texture + cancel; adults / no-source fall through.
 */
@Mixin(value = ChickenRenderer.class, priority = 400)
public abstract class ChickenBabyTextureMixin {

    @Inject(
            method = "getTextureLocation(Lnet/minecraft/world/entity/animal/Chicken;)Lnet/minecraft/resources/ResourceLocation;",
            at = @At("HEAD"), cancellable = true)
    private void noAddedSugar$babyChickenTexture(Chicken chicken, CallbackInfoReturnable<ResourceLocation> cir) {
        if (!chicken.isBaby()) {
            return;
        }
        ResourceLocation babyTexture = ChickenVariantResolver.resolveBabyTexture(chicken);
        if (babyTexture != null) {
            cir.setReturnValue(babyTexture);
        }
    }
}
