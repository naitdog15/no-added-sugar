package com.temog.notminelegacy.noaddedsugar.client.model;

import com.google.common.collect.ImmutableList;

import net.minecraft.client.model.AgeableListModel;
import net.minecraft.client.model.ModelUtils;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.animal.Bee;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Backport of the new vanilla baby bee model — a bespoke, rounder 32x32 mesh, <em>not</em> the
 * 1.20.1 adult model young-scaled. Geometry + animation from the modern {@code BabyBeeModel} /
 * {@code BeeModel} base; see the analysis notes.
 *
 * <p>Extends {@link AgeableListModel} directly (not 1.20.1 {@code BeeModel}, whose ctor requires the
 * {@code left_antenna}/{@code right_antenna} parts the 26.x baby bee doesn't have — its antennae are
 * baked into the {@code bone}). Young-scaling neutralized via the super constructor.
 *
 * <p>{@code setupAnim} reproduces the 26.x bee animation (wing flap + leg tuck while flying; folded
 * rest pose on the ground; gentle up/down bob when calm; the angry back-tilt "roll"). The stinger is
 * a model part toggled by {@code !hasStung} (1.20.1 keeps the stinger in the model; the 26.x stinger
 * layer is not needed). The 26.x offsets {@code bone.y} relative to the base pose, so the animated
 * parts are reset each frame (1.20.1 has no per-frame reset). Baby bees have no dedicated sounds.
 */
@OnlyIn(Dist.CLIENT)
public class BabyBeeModel<T extends Bee> extends AgeableListModel<T> {

    private static final float PI = (float) Math.PI;

    private final ModelPart bone;
    private final ModelPart stinger;
    private final ModelPart rightWing;
    private final ModelPart leftWing;
    private final ModelPart frontLeg;
    private final ModelPart midLeg;
    private final ModelPart backLeg;

    private float rollAmount;

    public BabyBeeModel(ModelPart root) {
        super(false, 0.0F, 0.0F, 1.0F, 1.0F, 0.0F);
        this.bone = root.getChild("bone");
        ModelPart body = this.bone.getChild("body");
        this.stinger = body.getChild("stinger");
        this.rightWing = this.bone.getChild("right_wing");
        this.leftWing = this.bone.getChild("left_wing");
        this.frontLeg = this.bone.getChild("front_legs");
        this.midLeg = this.bone.getChild("middle_legs");
        this.backLeg = this.bone.getChild("back_legs");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition bone = root.addOrReplaceChild("bone",
                CubeListBuilder.create()
                        .texOffs(6, 12).addBox(1.0F, -1.6667F, -2.1633F, 1.0F, 2.0F, 2.0F)
                        .texOffs(0, 12).addBox(-2.0F, -1.6667F, -2.1933F, 1.0F, 2.0F, 2.0F),
                PartPose.offset(0.0F, 19.6667F, -1.8567F));

        PartDefinition body = bone.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(0, 0).addBox(-2.0F, -2.0F, -2.5F, 4.0F, 4.0F, 5.0F),
                PartPose.offset(0.0F, 1.3333F, 2.3567F));
        body.addOrReplaceChild("stinger",
                CubeListBuilder.create().texOffs(13, 2).addBox(0.0F, -0.5F, 0.0F, 0.0F, 1.0F, 1.0F),
                PartPose.offset(0.0F, 0.5F, 2.5F));

        bone.addOrReplaceChild("right_wing",
                CubeListBuilder.create().texOffs(3, 9).addBox(-3.0F, 0.0F, 0.0F, 3.0F, 0.0F, 3.0F),
                PartPose.offsetAndRotation(-1.0F, -0.6667F, 0.8567F, 0.2182F, 0.3491F, 0.0F));
        bone.addOrReplaceChild("left_wing",
                CubeListBuilder.create().texOffs(-3, 9).mirror().addBox(0.0F, 0.0F, 0.0F, 3.0F, 0.0F, 3.0F).mirror(false),
                PartPose.offsetAndRotation(1.0F, -0.6667F, 0.8567F, 0.2182F, -0.3491F, 0.0F));

        bone.addOrReplaceChild("front_legs",
                CubeListBuilder.create().texOffs(13, 0).addBox(-1.5F, 0.0F, 0.0F, 3.0F, 1.0F, 0.0F),
                PartPose.offset(0.0F, 3.3333F, 1.8567F));
        bone.addOrReplaceChild("middle_legs",
                CubeListBuilder.create().texOffs(13, 1).addBox(-1.5F, 0.0F, 0.0F, 3.0F, 1.0F, 0.0F),
                PartPose.offset(0.0F, 3.3333F, 2.8567F));
        bone.addOrReplaceChild("back_legs",
                CubeListBuilder.create().texOffs(13, 2).addBox(-1.5F, 0.0F, 0.0F, 3.0F, 1.0F, 0.0F),
                PartPose.offset(0.0F, 3.3333F, 3.8567F));

        return LayerDefinition.create(mesh, 32, 32);
    }

    @Override
    protected Iterable<ModelPart> headParts() {
        return ImmutableList.of();
    }

    @Override
    protected Iterable<ModelPart> bodyParts() {
        return ImmutableList.of(this.bone);
    }

    @Override
    public void prepareMobModel(T bee, float limbSwing, float limbSwingAmount, float partialTick) {
        super.prepareMobModel(bee, limbSwing, limbSwingAmount, partialTick);
        this.rollAmount = bee.getRollAmount(partialTick);
    }

    @Override
    public void setupAnim(T bee, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        // The bob offsets bone.y relative to the base pose, and the rest pose relies on the baked
        // wing/leg poses, so reset the animated parts first (1.20.1 has no per-frame reset).
        this.bone.resetPose();
        this.rightWing.resetPose();
        this.leftWing.resetPose();
        this.frontLeg.resetPose();
        this.midLeg.resetPose();
        this.backLeg.resetPose();

        this.stinger.visible = !bee.hasStung();

        boolean resting = bee.onGround() && bee.getDeltaMovement().lengthSqr() < 1.0E-7D;
        if (!resting) {
            float flap = ageInTicks * 120.32113F * (PI / 180.0F);
            this.rightWing.yRot = 0.0F;
            this.rightWing.zRot = Mth.cos(flap) * PI * 0.15F;
            this.leftWing.xRot = this.rightWing.xRot;
            this.leftWing.yRot = this.rightWing.yRot;
            this.leftWing.zRot = -this.rightWing.zRot;
            this.frontLeg.xRot = PI / 4.0F;
            this.midLeg.xRot = PI / 4.0F;
            this.backLeg.xRot = PI / 4.0F;
        }

        if (!bee.isAngry() && !resting) {
            float speed = Mth.cos(ageInTicks * 0.18F);
            this.bone.xRot = 0.1F + speed * PI * 0.025F;
            this.bone.y -= Mth.cos(ageInTicks * 0.18F) * 0.9F;
            this.frontLeg.xRot = -speed * PI * 0.1F + (PI / 8.0F);
            this.backLeg.xRot = -speed * PI * 0.05F + (PI / 4.0F);
        }

        if (this.rollAmount > 0.0F) {
            this.bone.xRot = ModelUtils.rotlerpRad(this.bone.xRot, 3.0915928F, this.rollAmount);
        }
    }
}
