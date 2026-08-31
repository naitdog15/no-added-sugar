package com.temog.notminelegacy.noaddedsugar.mixin.client;

import com.aetherteam.aether.client.renderer.entity.PhygRenderer;
import com.aetherteam.aether.entity.passive.Phyg;
import com.temog.notminelegacy.noaddedsugar.compat.aether.NasPhygVariantAccess;
import com.temog.notminelegacy.noaddedsugar.compat.aether.PhygVariant;
import net.minecraft.resources.ResourceLocation;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Aether Phyg variants: adults use the normal Phyg UV, babies use the swapped 26.x BabyPigModel UV.
 * Gated {@code aether}; {@code remap = false}. The halo + wings layers render on top.
 */
@Mixin(value = PhygRenderer.class, remap = false)
public abstract class PhygBabyTextureMixin {

    @Inject(
            method = "getTextureLocation(Lcom/aetherteam/aether/entity/passive/Phyg;)Lnet/minecraft/resources/ResourceLocation;",
            at = @At("HEAD"), cancellable = true, remap = false)
    private void noAddedSugar$babyPhygTexture(Phyg phyg, CallbackInfoReturnable<ResourceLocation> cir) {
        int variantId = ((NasPhygVariantAccess) phyg).noAddedSugar$getPhygVariant();
        cir.setReturnValue(PhygVariant.byId(variantId).texture(phyg.isBaby()));
    }
}
