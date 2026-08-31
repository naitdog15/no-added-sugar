package com.temog.notminelegacy.noaddedsugar.mixin.client;

import com.temog.notminelegacy.noaddedsugar.client.PigVariantResolver;

import net.minecraft.client.renderer.entity.PigRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.Pig;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Gives baby pigs a baby texture matching the variant chosen by whichever providers are present
 * (see {@link PigVariantResolver}).
 *
 * <p>Priority 400 places this <em>before</em> Building Bridges' pig texture mixin (priority 500)
 * and Quark/Vanilla Backport's (priority 1000): for babies we resolve the baby texture and cancel;
 * for adults — or when no variant source is present — we fall through unchanged.
 */
@Mixin(value = PigRenderer.class, priority = 400)
public abstract class PigBabyTextureMixin {

    @Inject(
            method = "getTextureLocation(Lnet/minecraft/world/entity/animal/Pig;)Lnet/minecraft/resources/ResourceLocation;",
            at = @At("HEAD"), cancellable = true)
    private void noAddedSugar$babyPigTexture(Pig pig, CallbackInfoReturnable<ResourceLocation> cir) {
        if (!pig.isBaby()) {
            return;
        }
        ResourceLocation babyTexture = PigVariantResolver.resolveBabyTexture(pig);
        if (babyTexture != null) {
            cir.setReturnValue(babyTexture);
        }
    }
}
