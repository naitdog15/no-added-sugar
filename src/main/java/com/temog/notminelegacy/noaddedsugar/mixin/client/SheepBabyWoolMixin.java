package com.temog.notminelegacy.noaddedsugar.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.temog.notminelegacy.noaddedsugar.client.NoAddedSugarClient;
import com.temog.notminelegacy.noaddedsugar.client.model.BabySheepModel;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.item.DyeColor;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Renders the baby sheep's wool overlay using the new-vanilla approach. In 26.x the baby wool layer
 * does <em>not</em> use the inflated adult fur mesh — it reuses the plain baby body mesh drawn with
 * {@code sheep_wool_baby.png}, dyed by the wool colour. So for baby sheep we take over
 * {@code SheepFurLayer.render} entirely: cancel the vanilla (adult-fur) path and draw a second
 * {@link BabySheepModel} instance with the baby wool texture. The dye/jeb_/sheared colour logic
 * mirrors vanilla exactly. No wool undercoat is rendered for babies (that 26.x layer is adult-only).
 *
 * <p>Runs inside {@code LivingEntityRenderer.render} while {@code SheepBabyModelMixin} has swapped in
 * the baby body model, so the bare body and this wool overlay stay in sync.
 */
@Mixin(targets = "net.minecraft.client.renderer.entity.layers.SheepFurLayer")
public abstract class SheepBabyWoolMixin {

    @Unique
    private static final ResourceLocation NAS_BABY_WOOL =
            new ResourceLocation("noaddedsugar", "textures/entity/sheep/sheep_wool_baby.png");

    @Unique
    private static final int NAS_JEB_PERIOD = 25;

    @Inject(
            method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/world/entity/animal/Sheep;FFFFFF)V",
            at = @At("HEAD"), cancellable = true)
    private void noAddedSugar$babyWool(PoseStack poseStack, MultiBufferSource buffer, int packedLight,
                                       Sheep sheep, float limbSwing, float limbSwingAmount, float partialTick,
                                       float ageInTicks, float netHeadYaw, float headPitch, CallbackInfo ci) {
        if (!sheep.isBaby()) {
            return; // adults: leave the vanilla fur layer untouched
        }
        ci.cancel(); // we own baby wool rendering
        if (sheep.isSheared() || sheep.isInvisible()) {
            return; // sheared → no wool; skip the rare invisible/glowing-outline edge for babies
        }
        BabySheepModel<Sheep> wool = NoAddedSugarClient.sheepBabyWoolModel();
        if (wool == null) {
            return;
        }

        float r;
        float g;
        float b;
        if (sheep.hasCustomName() && "jeb_".equals(sheep.getName().getString())) {
            int index = sheep.tickCount / NAS_JEB_PERIOD + sheep.getId();
            int count = DyeColor.values().length;
            float t = ((float) (sheep.tickCount % NAS_JEB_PERIOD) + partialTick) / NAS_JEB_PERIOD;
            float[] from = Sheep.getColorArray(DyeColor.byId(index % count));
            float[] to = Sheep.getColorArray(DyeColor.byId((index + 1) % count));
            r = from[0] * (1.0F - t) + to[0] * t;
            g = from[1] * (1.0F - t) + to[1] * t;
            b = from[2] * (1.0F - t) + to[2] * t;
        } else {
            float[] color = Sheep.getColorArray(sheep.getColor());
            r = color[0];
            g = color[1];
            b = color[2];
        }

        wool.prepareMobModel(sheep, limbSwing, limbSwingAmount, partialTick);
        wool.setupAnim(sheep, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        VertexConsumer consumer = buffer.getBuffer(RenderType.entityCutoutNoCull(NAS_BABY_WOOL));
        wool.renderToBuffer(poseStack, consumer, packedLight,
                LivingEntityRenderer.getOverlayCoords(sheep, 0.0F), r, g, b, 1.0F);
    }
}
