package com.temog.notminelegacy.noaddedsugar.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.CatCollarLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.Cat;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Gives tamed baby cats the new vanilla baby collar overlay (26.x ships {@code cat_collar_baby.png}).
 * The vanilla {@code CatCollarLayer} copies the parent pose onto its own <em>adult</em> collar model;
 * during our model swap the renderer's model is already the posed baby model, so for babies we instead
 * render that (via {@code getParentModel()}) with the baby collar texture — the same trick the baby
 * horse markings use — and cancel the vanilla (adult-collar) path for all babies.
 */
@Mixin(CatCollarLayer.class)
public abstract class CatCollarBabyMixin {

    private static final ResourceLocation NAS_CAT_COLLAR_BABY =
            new ResourceLocation("noaddedsugar", "textures/entity/cat/cat_collar_baby.png");

    @Inject(
            method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/world/entity/animal/Cat;FFFFFF)V",
            at = @At("HEAD"), cancellable = true)
    private void noAddedSugar$babyCatCollar(PoseStack poseStack, MultiBufferSource buffer, int packedLight,
                                            Cat cat, float limbSwing, float limbSwingAmount, float partialTick,
                                            float ageInTicks, float netHeadYaw, float headPitch, CallbackInfo ci) {
        if (!cat.isBaby()) {
            return;
        }
        if (cat.isTame()) {
            float[] rgb = cat.getCollarColor().getTextureDiffuseColors();
            @SuppressWarnings({"unchecked", "rawtypes"})
            EntityModel<?> parent = ((RenderLayer) (Object) this).getParentModel();
            VertexConsumer vc = buffer.getBuffer(RenderType.entityCutoutNoCull(NAS_CAT_COLLAR_BABY));
            parent.renderToBuffer(poseStack, vc, packedLight,
                    LivingEntityRenderer.getOverlayCoords(cat, 0.0F), rgb[0], rgb[1], rgb[2], 1.0F);
        }
        // Cancel the vanilla adult-collar path for all babies (tamed → drew baby collar above).
        ci.cancel();
    }
}
