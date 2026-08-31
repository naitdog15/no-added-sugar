package com.temog.notminelegacy.noaddedsugar.mixin.client;

import net.minecraft.client.renderer.entity.OcelotRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.Ocelot;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Gives baby ocelots the new vanilla (26.1.2) baby texture, matching the baby feline model swap.
 */
@Mixin(value = OcelotRenderer.class, priority = 400)
public abstract class OcelotBabyTextureMixin {

    private static final ResourceLocation NAS_OCELOT_BABY =
            new ResourceLocation("noaddedsugar", "textures/entity/cat/ocelot_baby.png");

    @Inject(
            method = "getTextureLocation(Lnet/minecraft/world/entity/animal/Ocelot;)Lnet/minecraft/resources/ResourceLocation;",
            at = @At("HEAD"), cancellable = true)
    private void noAddedSugar$babyOcelotTexture(Ocelot ocelot, CallbackInfoReturnable<ResourceLocation> cir) {
        if (ocelot.isBaby()) {
            cir.setReturnValue(NAS_OCELOT_BABY);
        }
    }
}
