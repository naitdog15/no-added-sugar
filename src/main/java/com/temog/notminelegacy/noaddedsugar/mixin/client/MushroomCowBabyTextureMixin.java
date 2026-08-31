package com.temog.notminelegacy.noaddedsugar.mixin.client;

import net.minecraft.client.renderer.entity.MushroomCowRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.MushroomCow;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Gives baby mooshrooms the new vanilla baby texture (red/brown), matching the baby cow model swap.
 * Unlike the regular cow this needs no variant source — the red/brown baby textures are plain vanilla
 * (26.x) assets shipped by this module. The mushroom layer already skips babies in 1.20.1, so baby
 * mooshrooms render the bare baby cow with the mooshroom skin (no mushrooms), as in vanilla.
 */
@Mixin(value = MushroomCowRenderer.class, priority = 400)
public abstract class MushroomCowBabyTextureMixin {

    private static final ResourceLocation NAS_RED_BABY =
            new ResourceLocation("noaddedsugar", "textures/entity/cow/mooshroom_red_baby.png");
    private static final ResourceLocation NAS_BROWN_BABY =
            new ResourceLocation("noaddedsugar", "textures/entity/cow/mooshroom_brown_baby.png");

    @Inject(
            method = "getTextureLocation(Lnet/minecraft/world/entity/animal/MushroomCow;)Lnet/minecraft/resources/ResourceLocation;",
            at = @At("HEAD"), cancellable = true)
    private void noAddedSugar$babyMooshroomTexture(MushroomCow cow, CallbackInfoReturnable<ResourceLocation> cir) {
        if (cow.isBaby()) {
            cir.setReturnValue(cow.getVariant() == MushroomCow.MushroomType.BROWN ? NAS_BROWN_BABY : NAS_RED_BABY);
        }
    }
}
