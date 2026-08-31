package com.temog.notminelegacy.noaddedsugar.mixin.client;

import net.minecraft.client.renderer.entity.ChestedHorseRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.horse.AbstractChestedHorse;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Gives baby donkeys and mules their new vanilla baby textures, matching the baby donkey model swap.
 * Mirrors {@code ChestedHorseRenderer.getTextureLocation} (by entity type). Plain vanilla assets.
 */
@Mixin(value = ChestedHorseRenderer.class, priority = 400)
public abstract class ChestedHorseBabyTextureMixin {

    private static final ResourceLocation NAS_DONKEY_BABY =
            new ResourceLocation("noaddedsugar", "textures/entity/horse/donkey_baby.png");
    private static final ResourceLocation NAS_MULE_BABY =
            new ResourceLocation("noaddedsugar", "textures/entity/horse/mule_baby.png");

    @Inject(
            method = "getTextureLocation(Lnet/minecraft/world/entity/animal/horse/AbstractChestedHorse;)Lnet/minecraft/resources/ResourceLocation;",
            at = @At("HEAD"), cancellable = true)
    private void noAddedSugar$babyChestedHorseTexture(AbstractChestedHorse entity,
                                                      CallbackInfoReturnable<ResourceLocation> cir) {
        if (entity.isBaby()) {
            cir.setReturnValue(entity.getType() == EntityType.MULE ? NAS_MULE_BABY : NAS_DONKEY_BABY);
        }
    }
}
