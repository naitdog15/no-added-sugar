package com.temog.notminelegacy.noaddedsugar.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.temog.notminelegacy.noaddedsugar.client.NoAddedSugarClient;

import net.minecraft.client.renderer.entity.StriderRenderer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Suppresses the renderer's baby 0.5x model scale for baby striders. 1.20.1 renders baby striders by
 * scaling the (full-size) adult model 0.5x in {@code StriderRenderer.scale}; the new bespoke baby
 * model ({@code BabyStriderModel}) is already baby-sized, so that 0.5x would render it quarter-size.
 *
 * <p>The {@code poseStack.scale(0.5,0.5,0.5)} call lives only in the renderer's baby branch, so we
 * {@code @Redirect} it to a no-op when the baby model is active — the bespoke mesh then renders at its
 * authored size, while the renderer's {@code shadowRadius = 0.25} assignment (the smaller baby shadow)
 * still runs. ({@code @Redirect} avoids touching the inherited {@code shadowRadius} field, which a
 * {@code @Shadow} cannot resolve from {@code StriderRenderer} in this no-refmap dev setup.)
 */
@Mixin(StriderRenderer.class)
public abstract class StriderBabyScaleMixin {

    @Redirect(
            method = "scale(Lnet/minecraft/world/entity/monster/Strider;Lcom/mojang/blaze3d/vertex/PoseStack;F)V",
            at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;scale(FFF)V"))
    private void noAddedSugar$skipBabyStriderScale(PoseStack instance, float x, float y, float z) {
        // This invocation only fires for babies. Skip it when our bespoke (already baby-sized) model is
        // present; otherwise keep vanilla's 0.5x (the adult model is still in use).
        if (NoAddedSugarClient.striderBabyModel() == null) {
            instance.scale(x, y, z);
        }
    }
}
