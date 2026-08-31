package com.temog.notminelegacy.noaddedsugar.mixin.client;

import net.minecraft.client.renderer.entity.FoxRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.Fox;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Gives baby foxes the new vanilla baby textures, matching the baby fox model swap. Selection mirrors
 * {@code FoxRenderer.getTextureLocation} (red/snow variant × awake/sleeping). Plain vanilla 26.x assets.
 */
@Mixin(value = FoxRenderer.class, priority = 400)
public abstract class FoxBabyTextureMixin {

    private static final ResourceLocation NAS_RED = nas("fox_baby");
    private static final ResourceLocation NAS_RED_SLEEP = nas("fox_sleep_baby");
    private static final ResourceLocation NAS_SNOW = nas("fox_snow_baby");
    private static final ResourceLocation NAS_SNOW_SLEEP = nas("fox_snow_sleep_baby");

    private static ResourceLocation nas(String name) {
        return new ResourceLocation("noaddedsugar", "textures/entity/fox/" + name + ".png");
    }

    @Inject(
            method = "getTextureLocation(Lnet/minecraft/world/entity/animal/Fox;)Lnet/minecraft/resources/ResourceLocation;",
            at = @At("HEAD"), cancellable = true)
    private void noAddedSugar$babyFoxTexture(Fox fox, CallbackInfoReturnable<ResourceLocation> cir) {
        if (!fox.isBaby()) {
            return;
        }
        boolean sleeping = fox.isSleeping();
        if (fox.getVariant() == Fox.Type.RED) {
            cir.setReturnValue(sleeping ? NAS_RED_SLEEP : NAS_RED);
        } else {
            cir.setReturnValue(sleeping ? NAS_SNOW_SLEEP : NAS_SNOW);
        }
    }
}
