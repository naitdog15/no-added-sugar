package com.temog.notminelegacy.noaddedsugar.mixin.client;

import net.minecraft.client.renderer.entity.SnifferRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.sniffer.Sniffer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Gives baby sniffers the new vanilla baby texture ({@code snifflet.png}), matching the Snifflet
 * model swap. Single plain vanilla (26.x) asset; the adult keeps {@code sniffer.png}.
 */
@Mixin(value = SnifferRenderer.class, priority = 400)
public abstract class SnifferBabyTextureMixin {

    private static final ResourceLocation NAS_SNIFFLET =
            new ResourceLocation("noaddedsugar", "textures/entity/sniffer/snifflet.png");

    @Inject(
            method = "getTextureLocation(Lnet/minecraft/world/entity/animal/sniffer/Sniffer;)Lnet/minecraft/resources/ResourceLocation;",
            at = @At("HEAD"), cancellable = true)
    private void noAddedSugar$sniffletTexture(Sniffer sniffer, CallbackInfoReturnable<ResourceLocation> cir) {
        if (sniffer.isBaby()) {
            cir.setReturnValue(NAS_SNIFFLET);
        }
    }
}
