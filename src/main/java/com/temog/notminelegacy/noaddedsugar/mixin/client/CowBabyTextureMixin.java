package com.temog.notminelegacy.noaddedsugar.mixin.client;

import com.temog.notminelegacy.noaddedsugar.client.CowVariantResolver;

import net.minecraft.client.renderer.entity.CowRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.Cow;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Gives baby cows a baby texture matching the variant chosen by whichever providers are present
 * (see {@link CowVariantResolver}).
 *
 * <p>Priority 400 places this before Building Bridges' cow texture mixin (priority 500) and
 * Quark/Vanilla Backport's (1000): babies → resolve the baby texture and cancel; adults — or when no
 * variant source is present — fall through unchanged. Targets {@code CowRenderer} only, so mooshrooms
 * (a separate renderer) are untouched.
 */
@Mixin(value = CowRenderer.class, priority = 400)
public abstract class CowBabyTextureMixin {

    @Inject(
            method = "getTextureLocation(Lnet/minecraft/world/entity/animal/Cow;)Lnet/minecraft/resources/ResourceLocation;",
            at = @At("HEAD"), cancellable = true)
    private void noAddedSugar$babyCowTexture(Cow cow, CallbackInfoReturnable<ResourceLocation> cir) {
        if (!cow.isBaby()) {
            return;
        }
        ResourceLocation babyTexture = CowVariantResolver.resolveBabyTexture(cow);
        if (babyTexture != null) {
            cir.setReturnValue(babyTexture);
        }
    }
}
