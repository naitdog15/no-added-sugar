package com.temog.notminelegacy.noaddedsugar.mixin.client;

import net.minecraft.client.renderer.entity.SheepRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.Sheep;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Gives baby sheep the new vanilla bare-body baby texture (the skin shown on the face/legs and when
 * sheared), matching the baby sheep model swap. The dyed wool overlay is supplied separately by
 * {@code SheepBabyWoolMixin}. Plain vanilla (26.x) asset shipped by this module.
 */
@Mixin(value = SheepRenderer.class, priority = 400)
public abstract class SheepBabyTextureMixin {

    private static final ResourceLocation NAS_SHEEP_BABY =
            new ResourceLocation("noaddedsugar", "textures/entity/sheep/sheep_baby.png");

    @Inject(
            method = "getTextureLocation(Lnet/minecraft/world/entity/animal/Sheep;)Lnet/minecraft/resources/ResourceLocation;",
            at = @At("HEAD"), cancellable = true)
    private void noAddedSugar$babySheepTexture(Sheep sheep, CallbackInfoReturnable<ResourceLocation> cir) {
        if (sheep.isBaby()) {
            cir.setReturnValue(NAS_SHEEP_BABY);
        }
    }
}
