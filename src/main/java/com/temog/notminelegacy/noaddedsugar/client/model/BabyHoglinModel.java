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
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.hoglin.HoglinBase;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Backport of the new vanilla baby hoglin model — a bespoke, chibi 64x64 mesh (big head + tusks,
 * stubby legs, mane baked into the body), <em>not</em> the 1.20.1 adult model young-scaled. Shared by
 * baby <b>hoglins and zoglins</b> (both render with the vanilla {@code HoglinModel} and implement
 * {@code HoglinBase}). Geometry from the modern {@code BabyHoglinModel}; see notes.
 *
 * <p>Extends {@link AgeableListModel}{@code <Mob>} (not the 1.20.1 {@code HoglinModel<T extends Mob &
 * HoglinBase>}) so a single instance drives both species without the generic {@code setupAnim} bridge
 * casting a {@code Zoglin} to {@code Hoglin} — the entity is cast to {@link HoglinBase} for the attack
 * (head-butt) timer. Young-scaling neutralized via the super constructor (the mesh is already baby-sized).
 *
 * <p>{@code setupAnim} reproduces the hoglin animation (ear sway, head yaw, head-butt thrust + the
 * baby head-lift, leg walk) with baby head positions folded in absolutely (no per-frame reset needed).
 * Babies move 3x. No baby-specific sounds.
 */
@OnlyIn(Dist.CLIENT)
public class BabyHoglinModel extends AgeableListModel<Mob> {

    private static final float PI = (float) Math.PI;
    private static final float DEG = (float) Math.PI / 180.0F;
    private static final float HEAD_BASE_Y = 13.0F;

    private final ModelPart head;
    private final ModelPart rightEar;
    private final ModelPart leftEar;
    private final ModelPart body;
    private final ModelPart rightFrontLeg;
    private final ModelPart leftFrontLeg;
    private final ModelPart rightHindLeg;
    private final ModelPart leftHindLeg;

    public BabyHoglinModel(ModelPart root) {
        super(false, 0.0F, 0.0F, 1.0F, 1.0F, 0.0F);
        this.head = root.getChild("head");
        this.rightEar = this.head.getChild("right_ear");
        this.leftEar = this.head.getChild("left_ear");
        this.body = root.getChild("body");
        this.rightFrontLeg = root.getChild("right_front_leg");
        this.leftFrontLeg = root.getChild("left_front_leg");
        this.rightHindLeg = root.getChild("right_hind_leg");
        this.leftHindLeg = root.getChild("left_hind_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition head = root.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-5.0F, -2.2605F, -10.547F, 10.0F, 4.0F, 12.0F)
                        .texOffs(44, 29).addBox(-7.0F, -4.0981F, -8.4879F, 2.0F, 5.0F, 2.0F)
                        .texOffs(52, 29).addBox(5.0F, -4.0981F, -8.4879F, 2.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, HEAD_BASE_Y, -7.0F, 0.8727F, 0.0F, 0.0F));

        root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(0, 16).addBox(-4.0F, -14.0F, -7.0F, 8.0F, 8.0F, 14.0F, new CubeDeformation(0.02F))
                        .texOffs(24, 39).addBox(0.0F, -18.0F, -8.0F, 0.0F, 6.0F, 11.0F, new CubeDeformation(0.02F)),
                PartPose.offset(0.0F, 24.0F, 0.0F));

        head.addOrReplaceChild("right_ear",
                CubeListBuilder.create().texOffs(32, 5).addBox(-5.1F, -0.5F, -2.0F, 6.0F, 1.0F, 4.0F),
                PartPose.offsetAndRotation(-5.0F, -1.0F, -1.5F, 0.0F, 0.0F, -0.8727F));
        head.addOrReplaceChild("left_ear",
                CubeListBuilder.create().texOffs(32, 0).mirror().addBox(-0.9F, -0.5F, -2.0F, 6.0F, 1.0F, 4.0F).mirror(false),
                PartPose.offsetAndRotation(5.0F, -1.0F, -1.5F, 0.0F, 0.0F, 0.8727F));

        root.addOrReplaceChild("right_hind_leg",
                CubeListBuilder.create().texOffs(0, 47).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 6.0F, 3.0F),
                PartPose.offset(-2.5F, 18.0F, 4.5F));
        root.addOrReplaceChild("left_hind_leg",
                CubeListBuilder.create().texOffs(12, 47).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 6.0F, 3.0F),
                PartPose.offset(2.5F, 18.0F, 4.5F));
        root.addOrReplaceChild("right_front_leg",
                CubeListBuilder.create().texOffs(0, 38).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 6.0F, 3.0F),
                PartPose.offset(-2.5F, 18.0F, -4.5F));
        root.addOrReplaceChild("left_front_leg",
                CubeListBuilder.create().texOffs(12, 38).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 6.0F, 3.0F),
                PartPose.offset(2.5F, 18.0F, -4.5F));

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    protected Iterable<ModelPart> headParts() {
        return ImmutableList.of(this.head);
    }

    @Override
    protected Iterable<ModelPart> bodyParts() {
        return ImmutableList.of(this.body, this.rightFrontLeg, this.leftFrontLeg,
                this.rightHindLeg, this.leftHindLeg);
    }

    @Override
    public void setupAnim(Mob entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        float pos = limbSwing * 3.0F; // babies move 3x

        this.rightEar.zRot = -0.6981317F - limbSwingAmount * Mth.sin(pos);
        this.leftEar.zRot = 0.6981317F + limbSwingAmount * Mth.sin(pos);
        this.head.yRot = netHeadYaw * DEG;

        int attackTicks = ((HoglinBase) entity).getAttackAnimationRemainingTicks();
        float f = 1.0F - (float) Mth.abs(10 - 2 * attackTicks) / 10.0F;
        this.head.xRot = Mth.lerp(f, 0.87266463F, -0.34906584F);
        this.head.y = HEAD_BASE_Y + f * 2.5F; // baby head-lift during the head-butt

        this.rightFrontLeg.xRot = Mth.cos(pos) * 1.2F * limbSwingAmount;
        this.leftFrontLeg.xRot = Mth.cos(pos + PI) * 1.2F * limbSwingAmount;
        this.rightHindLeg.xRot = this.leftFrontLeg.xRot;
        this.leftHindLeg.xRot = this.rightFrontLeg.xRot;
    }
}
