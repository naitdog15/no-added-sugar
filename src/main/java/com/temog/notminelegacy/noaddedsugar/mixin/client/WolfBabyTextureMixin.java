package com.temog.notminelegacy.noaddedsugar.mixin.client;

import com.temog.notminelegacy.noaddedsugar.client.WolfVariantResolver;

import net.minecraft.client.renderer.entity.WolfRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.Wolf;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Gives baby wolves the new vanilla (26.1.2) puppy texture, matching the variant + state (wild/angry/
 * tame) chosen by Vanilla Backport — or the default {@code wolf_baby} when VB is absent (see
 * {@link WolfVariantResolver}).
 *
 * <p>Priority 400 places this <em>before</em> Vanilla Backport's wolf texture mixin (priority 1000):
 * for baby wolves we resolve the baby texture and cancel (so VB's adult-variant path never runs); for
 * adults we fall through unchanged.
 */
@Mixin(value = WolfRenderer.class, priority = 400)
public abstract class WolfBabyTextureMixin {

    @Inject(
            method = "getTextureLocation(Lnet/minecraft/world/entity/animal/Wolf;)Lnet/minecraft/resources/ResourceLocation;",
            at = @At("HEAD"), cancellable = true)
    private void noAddedSugar$babyWolfTexture(Wolf wolf, CallbackInfoReturnable<ResourceLocation> cir) {
        if (!wolf.isBaby()) {
            return;
        }
        ResourceLocation baby = WolfVariantResolver.resolveBabyTexture(wolf);
        if (baby != null) {
            cir.setReturnValue(baby);
        }
    }
}
