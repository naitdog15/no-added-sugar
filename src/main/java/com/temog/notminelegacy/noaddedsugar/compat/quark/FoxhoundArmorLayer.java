package com.temog.notminelegacy.noaddedsugar.compat.quark;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;

import org.violetmoon.quark.content.mobs.client.model.FoxhoundModel;
import org.violetmoon.quark.content.mobs.entity.Foxhound;

/**
 * Renders Vanilla Backport's wolf armor on adult Quark Foxhounds. VB stores wolf body armor in the
 * {@code CHEST} equipment slot and equipping already works on foxhounds (Foxhound.mobInteract chains
 * {@code super} into Wolf.mobInteract, where VB's equip injection lives), so this only handles the
 * visual: it overlays {@code foxhound_armor.png} (from Quark 1.21.1) on the already-posed parent model
 * when the foxhound has something in its chest slot.
 *
 * <p>Rendering the parent model again with a different texture (the same trick as the collar/sheep-wool
 * layers) is z-fight-free: identical geometry drawn after the body wins the {@code <=} depth test.
 * Baby foxhounds are skipped — our baby model uses the wolf-pup UV, which {@code foxhound_armor.png}
 * (sized for {@code FoxhoundModel}) would not map to; guarding {@code isBaby()} before
 * {@code getParentModel()} also avoids a CCE when the baby model is swapped in.
 */
public class FoxhoundArmorLayer extends RenderLayer<Foxhound, FoxhoundModel> {

    private static final ResourceLocation FOXHOUND_ARMOR =
            new ResourceLocation("noaddedsugar", "textures/entity/foxhound/foxhound_armor.png");

    public FoxhoundArmorLayer(RenderLayerParent<Foxhound, FoxhoundModel> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Foxhound foxhound,
                       float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks,
                       float netHeadYaw, float headPitch) {
        if (foxhound.isBaby()) {
            return;
        }
        if (foxhound.getItemBySlot(EquipmentSlot.CHEST).isEmpty()) {
            return;
        }
        VertexConsumer vc = buffer.getBuffer(RenderType.entityCutoutNoCull(FOXHOUND_ARMOR));
        this.getParentModel().renderToBuffer(poseStack, vc, packedLight, OverlayTexture.NO_OVERLAY,
                1.0F, 1.0F, 1.0F, 1.0F);
    }
}
