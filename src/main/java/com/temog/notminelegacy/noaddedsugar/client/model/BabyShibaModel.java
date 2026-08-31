package com.temog.notminelegacy.noaddedsugar.client.model;

import com.google.common.collect.ImmutableList;

import net.minecraft.client.model.AgeableListModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;

/**
 * Bespoke baby Quark Shiba (puppy) — a chibi shiba: same stubby-pup build as {@link BabyWolfModel} but in
 * unmistakable Shiba style: oversized round head, small <em>upright triangular</em> ears, a short fox
 * snout, chunky body, stubby legs and a fat <em>curled-up</em> tail. The box UV layout is the single
 * source of truth in {@code gen_shiba_baby.py}, which remaps Quark's real adult shiba art (orange coat +
 * cream urajiro markings) face-by-face onto this UV so the puppy texture keeps that detail.
 *
 * <p>Typed {@code <T extends Entity>} (no Quark reference) so it can be registered/baked unconditionally;
 * the quark-gated swap mixin supplies the Shiba. Extends {@link AgeableListModel} directly,
 * {@code super(false,…,1,1,0)} (no young-scaling — the mesh is already pup-sized). The body is authored
 * flat (the +π/2 torso rotation of the adult is baked into the texture remap, not the model).
 */
public class BabyShibaModel<T extends Entity> extends AgeableListModel<T> {

    private final ModelPart head;
    private final ModelPart body;
    private final ModelPart tail;
    private final ModelPart rightFrontLeg;
    private final ModelPart leftFrontLeg;
    private final ModelPart rightBackLeg;
    private final ModelPart leftBackLeg;
    private final ModelPart rightEar;
    private final ModelPart leftEar;

    public BabyShibaModel(ModelPart root) {
        super(false, 0.0F, 0.0F, 1.0F, 1.0F, 0.0F);
        this.head = root.getChild("head");
        this.body = root.getChild("body");
        this.tail = root.getChild("tail");
        this.rightFrontLeg = root.getChild("right_front_leg");
        this.leftFrontLeg = root.getChild("left_front_leg");
        this.rightBackLeg = root.getChild("right_back_leg");
        this.leftBackLeg = root.getChild("left_back_leg");
        this.rightEar = this.head.getChild("right_ear");
        this.leftEar = this.head.getChild("left_ear");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(0, 0).addBox(-3.0F, -5.0F, -4.0F, 6.0F, 6.0F, 5.0F),
                PartPose.offset(0.0F, 15.0F, -4.0F));
        head.addOrReplaceChild("snout",
                CubeListBuilder.create().texOffs(0, 13).addBox(-1.5F, -1.0F, -2.0F, 3.0F, 2.0F, 3.0F),
                PartPose.offset(0.0F, -1.0F, -4.0F));
        head.addOrReplaceChild("right_ear",
                CubeListBuilder.create().texOffs(14, 13).addBox(-1.0F, -2.0F, -1.0F, 2.0F, 2.0F, 2.0F),
                PartPose.offset(-2.0F, -5.0F, 1.0F));
        head.addOrReplaceChild("left_ear",
                CubeListBuilder.create().texOffs(24, 13).addBox(-1.0F, -2.0F, -1.0F, 2.0F, 2.0F, 2.0F),
                PartPose.offset(2.0F, -5.0F, 1.0F));
        root.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(26, 0).addBox(-2.5F, -2.0F, -4.0F, 5.0F, 4.0F, 7.0F),
                PartPose.offset(0.0F, 17.0F, 0.0F));
        root.addOrReplaceChild("tail",
                CubeListBuilder.create().texOffs(34, 13).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 4.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, 14.0F, 3.5F, -1.35F, 0.0F, 0.0F));
        root.addOrReplaceChild("right_front_leg",
                CubeListBuilder.create().texOffs(0, 20).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F),
                PartPose.offset(-1.5F, 20.0F, -2.5F));
        root.addOrReplaceChild("left_front_leg",
                CubeListBuilder.create().texOffs(10, 20).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F),
                PartPose.offset(1.5F, 20.0F, -2.5F));
        root.addOrReplaceChild("right_back_leg",
                CubeListBuilder.create().texOffs(20, 20).addBox(-1.0F, 0.0F, -1.5F, 2.0F, 5.0F, 3.0F),
                PartPose.offset(-1.5F, 19.0F, 2.5F));
        root.addOrReplaceChild("left_back_leg",
                CubeListBuilder.create().texOffs(32, 20).addBox(-1.0F, 0.0F, -1.5F, 2.0F, 5.0F, 3.0F),
                PartPose.offset(1.5F, 19.0F, 2.5F));
        return LayerDefinition.create(mesh, 64, 32);
    }

    @Override
    protected Iterable<ModelPart> headParts() {
        return ImmutableList.of(this.head);
    }

    @Override
    protected Iterable<ModelPart> bodyParts() {
        return ImmutableList.of(this.body, this.tail, this.rightFrontLeg, this.leftFrontLeg,
                this.rightBackLeg, this.leftBackLeg);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        this.head.resetPose();
        this.tail.resetPose();
        this.rightFrontLeg.resetPose();
        this.leftFrontLeg.resetPose();
        this.rightBackLeg.resetPose();
        this.leftBackLeg.resetPose();
        this.rightEar.resetPose();
        this.leftEar.resetPose();

        float pos = limbSwing * 3.0F; // baby scurry
        float speed = limbSwingAmount;
        this.rightFrontLeg.xRot = Mth.cos(pos * 0.6662F) * 1.4F * speed;
        this.leftFrontLeg.xRot = Mth.cos(pos * 0.6662F + (float) Math.PI) * 1.4F * speed;
        this.rightBackLeg.xRot = Mth.cos(pos * 0.6662F + (float) Math.PI) * 1.4F * speed;
        this.leftBackLeg.xRot = Mth.cos(pos * 0.6662F) * 1.4F * speed;

        // head look + a gentle shiba sway
        this.head.yRot = netHeadYaw * ((float) Math.PI / 180F);
        this.head.xRot = headPitch * ((float) Math.PI / 180F);
        this.head.zRot = Mth.sin(ageInTicks * 0.06F) * 0.06F;
        // perky ear flicks (mirrors the adult shiba)
        this.rightEar.yRot = Mth.sin(ageInTicks * 0.07F) * 0.05F + 0.05F;
        this.leftEar.yRot = Mth.cos(ageInTicks * 0.08F) * 0.05F - 0.05F;
        // lively curled-tail wag — keep the baked up-curl (xRot), wag in yaw/roll
        this.tail.yRot = Mth.sin(ageInTicks * 0.15F) * 0.15F;
        this.tail.zRot = Mth.cos(ageInTicks * 0.3F) * 0.18F;
    }
}
