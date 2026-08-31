package com.temog.notminelegacy.noaddedsugar.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.temog.notminelegacy.noaddedsugar.client.NoAddedSugarClient;
import com.temog.notminelegacy.noaddedsugar.client.model.BabyHorseModel;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.horse.Horse;
import net.minecraft.world.entity.animal.horse.Markings;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Draws baby horse markings with the new vanilla baby markings textures. The bare body is handled by
 * the model swap + {@code HorseBabyTextureMixin}; this overlay layer normally draws the adult markings
 * texture onto the renderer's parent model. For babies we render the (already-swapped, already-posed)
 * baby horse model with the matching {@code horse_markings_*_baby.png}, mirroring vanilla
 * {@code HorseMarkingLayer.render}, and cancel the adult path.
 */
@Mixin(targets = "net.minecraft.client.renderer.entity.layers.HorseMarkingLayer")
public abstract class HorseBabyMarkingMixin {

    @Unique
    private static ResourceLocation noAddedSugar$baby(Markings markings) {
        switch (markings) {
            case WHITE:
                return new ResourceLocation("noaddedsugar", "textures/entity/horse/horse_markings_white_baby.png");
            case WHITE_FIELD:
                return new ResourceLocation("noaddedsugar", "textures/entity/horse/horse_markings_whitefield_baby.png");
            case WHITE_DOTS:
                return new ResourceLocation("noaddedsugar", "textures/entity/horse/horse_markings_whitedots_baby.png");
            case BLACK_DOTS:
                return new ResourceLocation("noaddedsugar", "textures/entity/horse/horse_markings_blackdots_baby.png");
            case NONE:
            default:
                return null;
        }
    }

    @Inject(
            method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/world/entity/animal/horse/Horse;FFFFFF)V",
            at = @At("HEAD"), cancellable = true)
    private void noAddedSugar$babyMarkings(PoseStack poseStack, MultiBufferSource buffer, int packedLight,
                                           Horse horse, float limbSwing, float limbSwingAmount, float partialTick,
                                           float ageInTicks, float netHeadYaw, float headPitch, CallbackInfo ci) {
        if (!horse.isBaby()) {
            return; // adults: vanilla markings path
        }
        BabyHorseModel<Horse> model = NoAddedSugarClient.horseBabyModel();
        if (model == null) {
            return; // model swap also didn't happen; let vanilla draw adult markings on the adult model
        }
        ci.cancel();
        ResourceLocation texture = noAddedSugar$baby(horse.getMarkings());
        if (texture == null || horse.isInvisible()) {
            return; // no markings / invisible
        }
        VertexConsumer consumer = buffer.getBuffer(RenderType.entityTranslucent(texture));
        model.renderToBuffer(poseStack, consumer, packedLight,
                LivingEntityRenderer.getOverlayCoords(horse, 0.0F), 1.0F, 1.0F, 1.0F, 1.0F);
    }
}
