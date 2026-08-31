package com.temog.notminelegacy.noaddedsugar.mixin.client;

import com.aetherteam.aether.client.renderer.entity.FlyingCowRenderer;
import com.aetherteam.aether.entity.passive.FlyingCow;

import net.minecraft.resources.ResourceLocation;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Baby Aether Flying Cow -> an Aether-palette baby texture matching the swapped 26.x BabyCowModel
 * UV; Aether's {@code flying_cow.png} is on the adult cow UV and would not map. Gated {@code aether};
 * {@code remap = false} (Aether mod-class method + parameter).
 */
@Mixin(value = FlyingCowRenderer.class, remap = false)
public abstract class FlyingCowBabyTextureMixin {

    private static final ResourceLocation NAS_BABY_FLYING_COW =
            new ResourceLocation("noaddedsugar", "textures/entity/cow/flying_cow_baby.png");

    @Inject(
            method = "getTextureLocation(Lcom/aetherteam/aether/entity/passive/FlyingCow;)Lnet/minecraft/resources/ResourceLocation;",
            at = @At("HEAD"), cancellable = true, remap = false)
    private void noAddedSugar$babyFlyingCowTexture(FlyingCow cow, CallbackInfoReturnable<ResourceLocation> cir) {
        if (cow.isBaby()) {
            cir.setReturnValue(NAS_BABY_FLYING_COW);
        }
    }
}
