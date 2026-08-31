package com.temog.notminelegacy.noaddedsugar.mixin.client;

import net.minecraft.client.renderer.entity.SquidRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.Squid;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Gives baby squids the new vanilla (26.1.2) baby texture, matching the baby squid model swap.
 * {@code GlowSquidRenderer} overrides {@code getTextureLocation}, so this only affects plain squids;
 * baby glow squids are handled by {@code GlowSquidBabyTextureMixin}.
 */
@Mixin(value = SquidRenderer.class, priority = 400)
public abstract class SquidBabyTextureMixin {

    private static final ResourceLocation NAS_SQUID_BABY =
            new ResourceLocation("noaddedsugar", "textures/entity/squid/squid_baby.png");

    @Inject(
            method = "getTextureLocation(Lnet/minecraft/world/entity/animal/Squid;)Lnet/minecraft/resources/ResourceLocation;",
            at = @At("HEAD"), cancellable = true)
    private void noAddedSugar$babySquidTexture(Squid squid, CallbackInfoReturnable<ResourceLocation> cir) {
        if (squid.isBaby()) {
            cir.setReturnValue(NAS_SQUID_BABY);
        }
    }
}
