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
import org.violetmoon.quark.content.mobs.client.layer.shiba.ShibaCollarLayer;
import org.violetmoon.quark.content.mobs.entity.Shiba;

/**
 * Gives tamed baby Shibas the chibi baby collar overlay (remapped from Quark's shiba collar; see
 * {@code gen_shiba_baby.py}). Same trick as the wolf/cat collar: render the already-posed swapped baby
 * model with the baby collar texture dyed by the collar colour, then cancel the vanilla path. Gated on
 * {@code quark}; {@code remap = false}.
 */
@Mixin(value = ShibaCollarLayer.class, remap = false)
public abstract class ShibaCollarBabyMixin {

    private static final ResourceLocation NAS_SHIBA_COLLAR_BABY =
            new ResourceLocation("noaddedsugar", "textures/entity/shiba/shiba_collar_baby.png");

    @Inject(
            method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILorg/violetmoon/quark/content/mobs/entity/Shiba;FFFFFF)V",
            at = @At("HEAD"), cancellable = true, remap = false)
    private void noAddedSugar$babyShibaCollar(PoseStack poseStack, MultiBufferSource buffer, int packedLight,
                                              Shiba shiba, float limbSwing, float limbSwingAmount,
                                              float partialTick, float ageInTicks, float netHeadYaw,
                                              float headPitch, CallbackInfo ci) {
        if (!shiba.isBaby()) {
            return;
        }
        if (shiba.isTame() && !shiba.isInvisible()) {
            float[] rgb = shiba.getCollarColor().getTextureDiffuseColors();
            @SuppressWarnings({"unchecked", "rawtypes"})
            EntityModel<?> parent = ((RenderLayer) (Object) this).getParentModel();
            VertexConsumer vc = buffer.getBuffer(RenderType.entityCutoutNoCull(NAS_SHIBA_COLLAR_BABY));
            parent.renderToBuffer(poseStack, vc, packedLight,
                    LivingEntityRenderer.getOverlayCoords(shiba, 0.0F), rgb[0], rgb[1], rgb[2], 1.0F);
        }
        ci.cancel();
    }
}
