package com.temog.notminelegacy.noaddedsugar.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.violetmoon.quark.content.mobs.client.layer.FoxhoundCollarLayer;
import org.violetmoon.quark.content.mobs.entity.Foxhound;

/**
 * Gives tamed baby Foxhounds the baby collar overlay. Same trick as the wolf/cat collar: during the
 * model swap the renderer's model is already the posed baby foxhound model, so for babies we render that
 * ({@code getParentModel()}) with the (wolf-pup-UV) baby collar texture dyed by the collar colour and
 * cancel the vanilla path. Reuses {@code wolf_collar_baby.png} because the baby foxhound shares the
 * wolf-pup body UV. Gated on {@code quark}; {@code remap = false} (mod-class method + parameter).
 */
@Mixin(value = FoxhoundCollarLayer.class, remap = false)
public abstract class FoxhoundCollarBabyMixin {

    private static final ResourceLocation NAS_COLLAR_BABY =
            new ResourceLocation("noaddedsugar", "textures/entity/wolf/wolf_collar_baby.png");

    @Inject(
            method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILorg/violetmoon/quark/content/mobs/entity/Foxhound;FFFFFF)V",
            at = @At("HEAD"), cancellable = true, remap = false)
    private void noAddedSugar$babyFoxhoundCollar(PoseStack poseStack, MultiBufferSource buffer, int packedLight,
                                                 Foxhound foxhound, float limbSwing, float limbSwingAmount,
                                                 float partialTick, float ageInTicks, float netHeadYaw,
                                                 float headPitch, CallbackInfo ci) {
        if (!foxhound.isBaby()) {
            return;
        }
        if (foxhound.isTame() && !foxhound.isInvisible()) {
            float[] rgb = foxhound.getCollarColor().getTextureDiffuseColors();
            @SuppressWarnings({"unchecked", "rawtypes"})
            EntityModel<?> parent = ((RenderLayer) (Object) this).getParentModel();
            VertexConsumer vc = buffer.getBuffer(RenderType.entityCutoutNoCull(NAS_COLLAR_BABY));
            parent.renderToBuffer(poseStack, vc, packedLight,
                    LivingEntityRenderer.getOverlayCoords(foxhound, 0.0F), rgb[0], rgb[1], rgb[2], 1.0F);
        }
        ci.cancel();
    }
}
