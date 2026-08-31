package com.temog.notminelegacy.noaddedsugar.mixin.client;

import net.minecraft.client.renderer.entity.StriderRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.Strider;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Gives baby striders the new vanilla baby textures (warm/cold), matching the baby strider model
 * swap. Mirrors {@code StriderRenderer.getTextureLocation} (cold when suffocating off lava). Plain
 * vanilla 26.x assets; static-final RLs (no per-frame allocation).
 */
@Mixin(value = StriderRenderer.class, priority = 400)
public abstract class StriderBabyTextureMixin {

    private static final ResourceLocation NAS_BABY =
            new ResourceLocation("noaddedsugar", "textures/entity/strider/strider_baby.png");
    private static final ResourceLocation NAS_COLD_BABY =
            new ResourceLocation("noaddedsugar", "textures/entity/strider/strider_cold_baby.png");

    @Inject(
            method = "getTextureLocation(Lnet/minecraft/world/entity/monster/Strider;)Lnet/minecraft/resources/ResourceLocation;",
            at = @At("HEAD"), cancellable = true)
    private void noAddedSugar$babyStriderTexture(Strider strider, CallbackInfoReturnable<ResourceLocation> cir) {
        if (strider.isBaby()) {
            cir.setReturnValue(strider.isSuffocating() ? NAS_COLD_BABY : NAS_BABY);
        }
    }
}
