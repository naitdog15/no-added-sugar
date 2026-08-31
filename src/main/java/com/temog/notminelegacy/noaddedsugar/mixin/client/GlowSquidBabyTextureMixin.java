package com.temog.notminelegacy.noaddedsugar.mixin.client;

import net.minecraft.client.renderer.entity.GlowSquidRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.GlowSquid;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Gives baby glow squids the new vanilla (26.1.2) baby texture. {@code GlowSquidRenderer} overrides
 * {@code getTextureLocation(GlowSquid)}, so this targets that override (not the inherited squid one).
 */
@Mixin(value = GlowSquidRenderer.class, priority = 400)
public abstract class GlowSquidBabyTextureMixin {

    private static final ResourceLocation NAS_GLOW_SQUID_BABY =
            new ResourceLocation("noaddedsugar", "textures/entity/squid/glow_squid_baby.png");

    @Inject(
            method = "getTextureLocation(Lnet/minecraft/world/entity/GlowSquid;)Lnet/minecraft/resources/ResourceLocation;",
            at = @At("HEAD"), cancellable = true)
    private void noAddedSugar$babyGlowSquidTexture(GlowSquid glowSquid, CallbackInfoReturnable<ResourceLocation> cir) {
        if (glowSquid.isBaby()) {
            cir.setReturnValue(NAS_GLOW_SQUID_BABY);
        }
    }
}
