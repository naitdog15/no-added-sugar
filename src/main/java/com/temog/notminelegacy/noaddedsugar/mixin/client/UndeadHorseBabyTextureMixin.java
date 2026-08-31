package com.temog.notminelegacy.noaddedsugar.mixin.client;

import net.minecraft.client.renderer.entity.UndeadHorseRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.horse.AbstractHorse;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Gives baby skeleton/zombie horses their new vanilla baby textures, matching the baby horse model
 * swap on {@code UndeadHorseRenderer}. Mirrors its {@code getTextureLocation} (by entity type). Plain
 * vanilla 26.x assets; static-final RLs.
 */
@Mixin(value = UndeadHorseRenderer.class, priority = 400)
public abstract class UndeadHorseBabyTextureMixin {

    private static final ResourceLocation NAS_SKELETON_BABY =
            new ResourceLocation("noaddedsugar", "textures/entity/horse/horse_skeleton_baby.png");
    private static final ResourceLocation NAS_ZOMBIE_BABY =
            new ResourceLocation("noaddedsugar", "textures/entity/horse/horse_zombie_baby.png");

    @Inject(
            method = "getTextureLocation(Lnet/minecraft/world/entity/animal/horse/AbstractHorse;)Lnet/minecraft/resources/ResourceLocation;",
            at = @At("HEAD"), cancellable = true)
    private void noAddedSugar$babyUndeadHorseTexture(AbstractHorse horse, CallbackInfoReturnable<ResourceLocation> cir) {
        if (horse.isBaby()) {
            cir.setReturnValue(horse.getType() == EntityType.SKELETON_HORSE ? NAS_SKELETON_BABY : NAS_ZOMBIE_BABY);
        }
    }
}
