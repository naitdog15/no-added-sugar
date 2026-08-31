package com.temog.notminelegacy.noaddedsugar.mixin.client;

import net.minecraft.resources.ResourceLocation;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import twilightforest.client.renderer.entity.HostileWolfRenderer;
import twilightforest.entity.monster.HostileWolf;

/**
 * Baby Twilight Forest Hostile Wolf → the vanilla wolf-pup texture (it's a normal-coloured wolf). Babies
 * are passive (never angry), so just the calm {@code wolf_baby}. Winter/Mist override
 * {@code getTextureLocation}, so this only affects the plain Hostile Wolf. Gated {@code twilightforest},
 * {@code remap = false}.
 */
@Mixin(value = HostileWolfRenderer.class, remap = false)
public abstract class HostileWolfBabyTextureMixin {

    private static final ResourceLocation NAS_WOLF_BABY =
            new ResourceLocation("noaddedsugar", "textures/entity/wolf/wolf_baby.png");

    @Inject(
            method = "getTextureLocation(Ltwilightforest/entity/monster/HostileWolf;)Lnet/minecraft/resources/ResourceLocation;",
            at = @At("HEAD"), cancellable = true, remap = false)
    private void noAddedSugar$babyHostileWolfTexture(HostileWolf wolf, CallbackInfoReturnable<ResourceLocation> cir) {
        if (wolf.isBaby()) {
            cir.setReturnValue(NAS_WOLF_BABY);
        }
    }
}
