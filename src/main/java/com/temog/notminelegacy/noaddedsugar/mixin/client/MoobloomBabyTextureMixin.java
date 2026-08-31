package com.temog.notminelegacy.noaddedsugar.mixin.client;

import com.teamabnormals.buzzier_bees.client.render.entity.MoobloomRenderer;
import com.teamabnormals.buzzier_bees.common.entity.animal.Moobloom;

import net.minecraft.resources.ResourceLocation;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Gives baby Buzzier Bees Moobloom calves a baby texture (remapped from {@code moobloom.png} onto the
 * baby cow UV) to go with the baby cow model swap. The Moobloom's flower layer already skips babies,
 * so a baby moobloom renders the bare baby cow with the moobloom skin (no flowers). Gated on
 * {@code buzzier_bees} by {@code NoAddedSugarMixinPlugin}; {@code remap = false} because the target is
 * a mod class.
 */
@Mixin(value = MoobloomRenderer.class, remap = false)
public abstract class MoobloomBabyTextureMixin {

    private static final ResourceLocation NAS_MOOBLOOM_BABY =
            new ResourceLocation("noaddedsugar", "textures/entity/cow/moobloom_baby.png");

    @Inject(
            method = "getTextureLocation(Lcom/teamabnormals/buzzier_bees/common/entity/animal/Moobloom;)Lnet/minecraft/resources/ResourceLocation;",
            at = @At("HEAD"), cancellable = true)
    private void noAddedSugar$babyMoobloomTexture(Moobloom moobloom, CallbackInfoReturnable<ResourceLocation> cir) {
        if (moobloom.isBaby()) {
            cir.setReturnValue(NAS_MOOBLOOM_BABY);
        }
    }
}
