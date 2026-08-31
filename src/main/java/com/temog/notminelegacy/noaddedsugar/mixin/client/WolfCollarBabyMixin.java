package com.temog.notminelegacy.noaddedsugar.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.layers.WolfCollarLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.Wolf;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Gives tamed baby wolves the new vanilla baby collar overlay (26.x ships {@code wolf_collar_baby.png}),
 * shaped to the puppy model. Same trick as the baby cat/horse-markings: during the model swap the
 * renderer's model is already the posed baby model, so for babies we render that ({@code getParentModel()})
 * with the baby collar texture and cancel the vanilla (adult-collar) path.
 */
@Mixin(WolfCollarLayer.class)
public abstract class WolfCollarBabyMixin {

    private static final ResourceLocation NAS_WOLF_COLLAR_BABY =
            new ResourceLocation("noaddedsugar", "textures/entity/wolf/wolf_collar_baby.png");

    @Inject(
            method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/world/entity/animal/Wolf;FFFFFF)V",
            at = @At("HEAD"), cancellable = true)
    private void noAddedSugar$babyWolfCollar(PoseStack poseStack, MultiBufferSource buffer, int packedLight,
                                             Wolf wolf, float limbSwing, float limbSwingAmount, float partialTick,
                                             float ageInTicks, float netHeadYaw, float headPitch, CallbackInfo ci) {
        if (!wolf.isBaby()) {
            return;
        }
        if (wolf.isTame() && !wolf.isInvisible()) {
            float[] rgb = wolf.getCollarColor().getTextureDiffuseColors();
            @SuppressWarnings({"unchecked", "rawtypes"})
            EntityModel<?> parent = ((RenderLayer) (Object) this).getParentModel();
            VertexConsumer vc = buffer.getBuffer(RenderType.entityCutoutNoCull(NAS_WOLF_COLLAR_BABY));
            parent.renderToBuffer(poseStack, vc, packedLight,
                    LivingEntityRenderer.getOverlayCoords(wolf, 0.0F), rgb[0], rgb[1], rgb[2], 1.0F);
        }
        ci.cancel();
    }
}
