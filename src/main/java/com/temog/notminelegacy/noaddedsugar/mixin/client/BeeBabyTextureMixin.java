package com.temog.notminelegacy.noaddedsugar.mixin.client;

import net.minecraft.client.renderer.entity.BeeRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.Bee;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Gives baby bees the new vanilla baby textures, matching the baby bee model swap. Selection mirrors
 * {@code BeeRenderer.getTextureLocation} (angry × nectar). Plain vanilla 26.x assets.
 */
@Mixin(value = BeeRenderer.class, priority = 400)
public abstract class BeeBabyTextureMixin {

    private static final ResourceLocation NAS_BEE = nas("bee_baby");
    private static final ResourceLocation NAS_ANGRY = nas("bee_angry_baby");
    private static final ResourceLocation NAS_NECTAR = nas("bee_nectar_baby");
    private static final ResourceLocation NAS_ANGRY_NECTAR = nas("bee_angry_nectar_baby");

    private static ResourceLocation nas(String name) {
        return new ResourceLocation("noaddedsugar", "textures/entity/bee/" + name + ".png");
    }

    @Inject(
            method = "getTextureLocation(Lnet/minecraft/world/entity/animal/Bee;)Lnet/minecraft/resources/ResourceLocation;",
            at = @At("HEAD"), cancellable = true)
    private void noAddedSugar$babyBeeTexture(Bee bee, CallbackInfoReturnable<ResourceLocation> cir) {
        if (!bee.isBaby()) {
            return;
        }
        if (bee.isAngry()) {
            cir.setReturnValue(bee.hasNectar() ? NAS_ANGRY_NECTAR : NAS_ANGRY);
        } else {
            cir.setReturnValue(bee.hasNectar() ? NAS_NECTAR : NAS_BEE);
        }
    }
}
