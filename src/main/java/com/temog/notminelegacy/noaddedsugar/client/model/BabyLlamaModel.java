package com.temog.notminelegacy.noaddedsugar.client.model;

import com.google.common.collect.ImmutableList;

import net.minecraft.client.model.AgeableListModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Backport of the new vanilla baby llama model — a bespoke 64x64 mesh (the adult is 128x64), not
 * the adult scaled down. Geometry reproduced verbatim from the modern {@code BabyLlamaModel}
 * (decompiled cube list); see {@code reference/no_added_sugar_analysis/new_vanilla_sheep_llama_goat.md}.
 *
 * <p>Extends {@link AgeableListModel} directly (rather than the 1.20.1 {@code LlamaModel}, whose
 * constructor bakes adult young-scaling and whose {@code renderToBuffer} re-scales for babies) and
 * neutralizes the young transform via the zero-offset / unit-scale super constructor — the mesh is
 * already baby-proportioned. The {@code right_chest}/{@code left_chest} cargo cubes exist in the
 * mesh for fidelity but are always hidden: baby llamas never carry a chest. Ordinary baby llamas
 * never render carpet (vanilla skips equipped decor on babies; the decor layer's early-return for a
 * non-trader, non-swag baby means our model swap leaves it untouched).
 */
@OnlyIn(Dist.CLIENT)
public class BabyLlamaModel<T extends Entity> extends AgeableListModel<T> {

    private final ModelPart head;
    private final ModelPart body;
    private final ModelPart rightHindLeg;
    private final ModelPart leftHindLeg;
    private final ModelPart rightFrontLeg;
    private final ModelPart leftFrontLeg;
    private final ModelPart rightChest;
    private final ModelPart leftChest;

    public BabyLlamaModel(ModelPart root) {
        super(false, 0.0F, 0.0F, 1.0F, 1.0F, 0.0F);
        this.head = root.getChild("head");
        this.body = root.getChild("body");
        this.rightHindLeg = root.getChild("right_hind_leg");
        this.leftHindLeg = root.getChild("left_hind_leg");
        this.rightFrontLeg = root.getChild("right_front_leg");
        this.leftFrontLeg = root.getChild("left_front_leg");
        this.rightChest = root.getChild("right_chest");
        this.leftChest = root.getChild("left_chest");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        CubeDeformation none = CubeDeformation.NONE;

        root.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-3.0F, -9.0F, -4.0F, 6.0F, 11.0F, 4.0F, none)
                        .texOffs(0, 15).addBox(-1.5F, -7.0F, -7.0F, 3.0F, 3.0F, 3.0F, none)
                        .texOffs(20, 4).addBox(0.5F, -11.0F, -3.0F, 2.0F, 2.0F, 2.0F, none)
                        .texOffs(20, 0).addBox(-2.5F, -11.0F, -3.0F, 2.0F, 2.0F, 2.0F, none),
                PartPose.offset(0.0F, 12.0F, -4.0F));

        root.addOrReplaceChild("right_hind_leg",
                CubeListBuilder.create().texOffs(0, 45).addBox(-1.4F, -0.5F, -1.5F, 3.0F, 8.0F, 3.0F, none),
                PartPose.offset(-2.5F, 16.5F, 4.5F));
        root.addOrReplaceChild("left_hind_leg",
                CubeListBuilder.create().texOffs(12, 45).addBox(-1.6F, -0.5F, -1.5F, 3.0F, 8.0F, 3.0F, none),
                PartPose.offset(2.5F, 16.5F, 4.5F));
        root.addOrReplaceChild("right_front_leg",
                CubeListBuilder.create().texOffs(0, 34).addBox(-1.4F, -0.5F, -1.5F, 3.0F, 8.0F, 3.0F, none),
                PartPose.offset(-2.5F, 16.5F, -3.5F));
        root.addOrReplaceChild("left_front_leg",
                CubeListBuilder.create().texOffs(12, 34).addBox(-1.6F, -0.5F, -1.5F, 3.0F, 8.0F, 3.0F, none),
                PartPose.offset(2.5F, 16.5F, -3.5F));

        root.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(0, 15).addBox(-4.0F, -3.0F, -8.5F, 8.0F, 6.0F, 13.0F, none),
                PartPose.offset(0.0F, 14.0F, 2.5F));

        root.addOrReplaceChild("right_chest",
                CubeListBuilder.create().texOffs(45, 28).addBox(-3.0F, 0.0F, 0.0F, 8.0F, 8.0F, 3.0F, none),
                PartPose.offsetAndRotation(-8.5F, 4.0F, 3.0F, 0.0F, ((float) Math.PI / 2F), 0.0F));
        root.addOrReplaceChild("left_chest",
                CubeListBuilder.create().texOffs(45, 41).addBox(-3.0F, 0.0F, 0.0F, 8.0F, 8.0F, 3.0F, none),
                PartPose.offsetAndRotation(5.5F, 4.0F, 3.0F, 0.0F, ((float) Math.PI / 2F), 0.0F));

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    protected Iterable<ModelPart> headParts() {
        return ImmutableList.of(this.head);
    }

    @Override
    protected Iterable<ModelPart> bodyParts() {
        return ImmutableList.of(this.body, this.rightHindLeg, this.leftHindLeg,
                this.rightFrontLeg, this.leftFrontLeg, this.rightChest, this.leftChest);
    }

    /**
     * Mirrors {@code LlamaModel.setupAnim} (head look + diagonal leg swing) with the new-vanilla 3x
     * baby leg-swing (see {@code BabyPigModel}). Chest cubes are always hidden on babies.
     */
    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        float swing = limbSwing * 3.0F;
        this.head.xRot = headPitch * ((float) Math.PI / 180F);
        this.head.yRot = netHeadYaw * ((float) Math.PI / 180F);
        this.rightHindLeg.xRot = Mth.cos(swing * 0.6662F) * 1.4F * limbSwingAmount;
        this.leftHindLeg.xRot = Mth.cos(swing * 0.6662F + (float) Math.PI) * 1.4F * limbSwingAmount;
        this.rightFrontLeg.xRot = Mth.cos(swing * 0.6662F + (float) Math.PI) * 1.4F * limbSwingAmount;
        this.leftFrontLeg.xRot = Mth.cos(swing * 0.6662F) * 1.4F * limbSwingAmount;
        this.rightChest.visible = false;
        this.leftChest.visible = false;
    }
}
