package com.temog.notminelegacy.noaddedsugar.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.temog.notminelegacy.noaddedsugar.client.animation.BabyRabbitAnimation;
import com.temog.notminelegacy.noaddedsugar.entity.IRabbitAnimations;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.animal.Rabbit;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Baby rabbit model ported from the NeoForge 26.x BabyRabbitModel geometry.
 * Uses a bespoke chibi skeleton with a 32×32 texture atlas — a proper baby mesh,
 * not the adult geometry scaled down. Geometry drives the same jump-completion
 * animation as the adult model via the shared frontlegs / backlegs group names.
 */
@OnlyIn(Dist.CLIENT)
public class BabyRabbitModel<T extends Rabbit> extends HierarchicalModel<T> {

    private static final float DEG = (float) Math.PI / 180.0F;

    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart frontlegs;
    private final ModelPart backlegs;

    public BabyRabbitModel(ModelPart root) {
        this.root = root;
        ModelPart body = root.getChild("body");
        this.head = body.getChild("head");
        this.frontlegs = body.getChild("frontlegs");
        this.backlegs = root.getChild("backlegs");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create(),
                PartPose.offset(0.0f, 23.0f, 1.6f));

        // body_r1 carries the actual body geometry, pre-rotated ~30° nose-down
        body.addOrReplaceChild("body_r1",
                CubeListBuilder.create().texOffs(0, 8)
                        .addBox(-2.0f, -2.0f, -3.0f, 4.0f, 3.0f, 6.0f),
                PartPose.offsetAndRotation(0.0f, -2.0f, -1.6f, -0.5236f, 0.0f, 0.0f));

        PartDefinition tail = body.addOrReplaceChild("tail",
                CubeListBuilder.create(),
                PartPose.offset(0.0f, -2.2f, 2.0f));

        tail.addOrReplaceChild("tail_r1",
                CubeListBuilder.create().texOffs(0, 21)
                        .addBox(-1.4f, -2.0268f, -1.0177f, 3.0f, 3.0f, 3.0f),
                PartPose.offsetAndRotation(-0.1f, 0.0f, 0.0f, -0.5236f, 0.0f, 0.0f));

        PartDefinition head = body.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(0, 0)
                        .addBox(-2.5f, -3.0f, -3.0f, 5.0f, 4.0f, 4.0f),
                PartPose.offset(0.0f, -5.0f, -2.6f));

        head.addOrReplaceChild("right_ear",
                CubeListBuilder.create().texOffs(18, 0)
                        .addBox(-1.0f, -3.5f, -0.5f, 2.0f, 4.0f, 1.0f),
                PartPose.offset(-1.5f, -3.5f, -0.5f));

        head.addOrReplaceChild("left_ear",
                CubeListBuilder.create().texOffs(24, 0)
                        .addBox(-1.0f, -3.5f, -0.5f, 2.0f, 4.0f, 1.0f),
                PartPose.offset(1.5f, -3.5f, -0.5f));

        PartDefinition frontlegs = body.addOrReplaceChild("frontlegs",
                CubeListBuilder.create(),
                PartPose.offset(0.0f, -2.5f, -2.6f));

        PartDefinition leftFrontLeg = frontlegs.addOrReplaceChild("left_front_leg",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(1.0f, 1.0f, -0.5f, 0.3927f, 0.0f, 0.0f));

        leftFrontLeg.addOrReplaceChild("left_front_leg_r1",
                CubeListBuilder.create().texOffs(18, 8)
                        .addBox(-0.5f, -1.5f, -0.5f, 1.0f, 3.0f, 1.0f),
                PartPose.offsetAndRotation(0.0f, 1.0f, 0.0f, -0.3927f, 0.0f, 0.0f));

        PartDefinition rightFrontLeg = frontlegs.addOrReplaceChild("right_front_leg",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(-1.0f, 1.0f, -0.5f, 0.3927f, 0.0f, 0.0f));

        rightFrontLeg.addOrReplaceChild("right_front_leg_r1",
                CubeListBuilder.create().texOffs(14, 8)
                        .addBox(-0.5f, -1.5f, -0.5f, 1.0f, 3.0f, 1.0f),
                PartPose.offsetAndRotation(0.0f, 1.0f, 0.0f, -0.3927f, 0.0f, 0.0f));

        PartDefinition backlegs = root.addOrReplaceChild("backlegs",
                CubeListBuilder.create(),
                PartPose.offset(0.0f, 23.0f, 2.0f));

        PartDefinition leftHindLeg = backlegs.addOrReplaceChild("left_hind_leg",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(1.5f, 0.5f, 0.5f, 0.0f, Mth.PI, 0.0f));

        leftHindLeg.addOrReplaceChild("left_haunch",
                CubeListBuilder.create().texOffs(10, 17)
                        .addBox(-2.0f, -0.5f, 0.0f, 2.0f, 1.0f, 3.0f),
                PartPose.offsetAndRotation(1.0f, 0.0f, 0.5f, 0.0f, -0.7854f, 0.0f));

        PartDefinition rightHindLeg = backlegs.addOrReplaceChild("right_hind_leg",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(-1.5f, 0.5f, 0.5f, 0.0f, Mth.PI, 0.0f));

        rightHindLeg.addOrReplaceChild("right_haunch",
                CubeListBuilder.create().texOffs(0, 17)
                        .addBox(-2.0f, -0.5f, 0.0f, 2.0f, 1.0f, 3.0f),
                PartPose.offsetAndRotation(0.5f, 0.0f, -0.9f, 0.0f, 0.7854f, 0.0f));

        return LayerDefinition.create(mesh, 32, 32);
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer consumer, int packedLight, int packedOverlay,
                               float r, float g, float b, float a) {
        // Baby mesh is already baby-sized geometry — render at authored scale, no additional scaling.
        this.root().render(poseStack, consumer, packedLight, packedOverlay, r, g, b, a);
    }

    @Override
    public void setupAnim(T rabbit, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        this.root().getAllParts().forEach(ModelPart::resetPose);
        IRabbitAnimations anim = (IRabbitAnimations) rabbit;
        this.animate(anim.noAddedSugar$getHopAnimationState(), BabyRabbitAnimation.HOP, ageInTicks, 1.2F);
        this.animate(anim.noAddedSugar$getIdleHeadTiltAnimationState(), BabyRabbitAnimation.IDLE_HEAD_TILT, ageInTicks, 1.1F);
        this.head.xRot += headPitch * DEG;
        this.head.yRot += netHeadYaw * DEG;
    }

    @Override
    public ModelPart root() {
        return this.root;
    }
}
