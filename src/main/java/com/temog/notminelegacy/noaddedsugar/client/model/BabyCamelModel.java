package com.temog.notminelegacy.noaddedsugar.client.model;

import com.temog.notminelegacy.noaddedsugar.client.animation.CamelBabyAnimation;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.animal.camel.Camel;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Backport of the new vanilla baby camel model — a bespoke, chibi-proportioned 64x64 mesh (no hump,
 * shorter legs, big head), <em>not</em> the 1.20.1 adult model scaled to 0.45. Geometry + animation
 * wiring decompiled from the modern {@code BabyCamelModel} / {@code CamelModel} base; see
 * {@code reference/no_added_sugar_analysis/} notes.
 *
 * <p>Extends {@link HierarchicalModel} directly (not 1.20.1 {@code CamelModel}, whose constructor
 * grabs saddle/bridle/reins parts the baby mesh lacks and whose {@code renderToBuffer} scales babies
 * by 0.45). The bespoke mesh is already foal-sized, so the default {@code HierarchicalModel}
 * render path (no young-scaling) is used as-is.
 *
 * <p>Animation mirrors 1.20.1 {@code CamelModel.setupAnim} (reset → head rotation → walk + the
 * sit/sit-pose/standup/idle/dash keyframe states), but driven by the baby-specific
 * {@link CamelBabyAnimation} keyframes (ported 1:1 from 26.x). No saddle/reins toggling — baby camels
 * cannot be saddled. Babies scurry 3x via the entity walk-animation, which arrives through the
 * {@code limbSwing} the keyframe walk consumes.
 */
@OnlyIn(Dist.CLIENT)
public class BabyCamelModel<T extends Camel> extends HierarchicalModel<T> {

    private static final float DEG = (float) Math.PI / 180.0F;

    private final ModelPart root;
    private final ModelPart head;

    public BabyCamelModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("body").getChild("head");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(0, 14).addBox(-4.5F, -4.0F, -8.0F, 9.0F, 8.0F, 16.0F),
                PartPose.offset(0.0F, 7.0F, 0.0F));
        body.addOrReplaceChild("tail",
                CubeListBuilder.create().texOffs(50, 38).addBox(-1.5F, -0.5F, 0.0F, 3.0F, 9.0F, 0.0F),
                PartPose.offset(0.0F, -1.5F, 8.05F));
        PartDefinition head = body.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(20, 0).addBox(-2.5F, -3.0F, -7.5F, 5.0F, 5.0F, 7.0F)
                        .texOffs(0, 0).addBox(-2.5F, -12.0F, -7.5F, 5.0F, 9.0F, 5.0F)
                        .texOffs(0, 14).addBox(-2.5F, -12.0F, -10.5F, 5.0F, 4.0F, 3.0F),
                PartPose.offset(0.0F, 1.0F, -7.5F));
        head.addOrReplaceChild("right_ear",
                CubeListBuilder.create().texOffs(37, 0).addBox(-3.0F, -0.5F, -1.0F, 3.0F, 1.0F, 2.0F),
                PartPose.offset(-2.5F, -11.0F, -4.0F));
        head.addOrReplaceChild("left_ear",
                CubeListBuilder.create().texOffs(47, 0).addBox(0.0F, -0.5F, -1.0F, 3.0F, 1.0F, 2.0F),
                PartPose.offset(2.5F, -11.0F, -4.0F));

        root.addOrReplaceChild("right_front_leg",
                CubeListBuilder.create().texOffs(36, 14).addBox(-1.5F, -0.5F, -1.5F, 3.0F, 13.0F, 3.0F),
                PartPose.offset(-3.0F, 11.5F, -5.5F));
        root.addOrReplaceChild("left_front_leg",
                CubeListBuilder.create().texOffs(48, 14).addBox(-1.5F, -0.5F, -1.5F, 3.0F, 13.0F, 3.0F),
                PartPose.offset(3.0F, 11.5F, -5.5F));
        root.addOrReplaceChild("left_hind_leg",
                CubeListBuilder.create().texOffs(12, 38).addBox(-1.5F, -0.5F, -1.5F, 3.0F, 13.0F, 3.0F),
                PartPose.offset(3.0F, 11.5F, 5.5F));
        root.addOrReplaceChild("right_hind_leg",
                CubeListBuilder.create().texOffs(0, 38).addBox(-1.5F, -0.5F, -1.5F, 3.0F, 13.0F, 3.0F),
                PartPose.offset(-3.0F, 11.5F, 5.5F));

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(T camel, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        this.root().getAllParts().forEach(ModelPart::resetPose);
        this.applyHeadRotation(camel, netHeadYaw, headPitch, ageInTicks);
        this.animateWalk(CamelBabyAnimation.CAMEL_BABY_WALK, limbSwing, limbSwingAmount, 2.0F, 2.5F);
        this.animate(camel.sitAnimationState, CamelBabyAnimation.CAMEL_BABY_SIT, ageInTicks, 1.0F);
        this.animate(camel.sitPoseAnimationState, CamelBabyAnimation.CAMEL_BABY_SIT_POSE, ageInTicks, 1.0F);
        this.animate(camel.sitUpAnimationState, CamelBabyAnimation.CAMEL_BABY_STANDUP, ageInTicks, 1.0F);
        this.animate(camel.idleAnimationState, CamelBabyAnimation.CAMEL_BABY_IDLE, ageInTicks, 1.0F);
        this.animate(camel.dashAnimationState, CamelBabyAnimation.CAMEL_BABY_DASH, ageInTicks, 1.0F);
    }

    private void applyHeadRotation(T camel, float netHeadYaw, float headPitch, float ageInTicks) {
        netHeadYaw = Mth.clamp(netHeadYaw, -30.0F, 30.0F);
        headPitch = Mth.clamp(headPitch, -25.0F, 45.0F);
        if (camel.getJumpCooldown() > 0) {
            float f = ageInTicks - (float) camel.tickCount;
            float f1 = 45.0F * ((float) camel.getJumpCooldown() - f) / 55.0F;
            headPitch = Mth.clamp(headPitch + f1, -25.0F, 70.0F);
        }
        this.head.yRot = netHeadYaw * DEG;
        this.head.xRot = headPitch * DEG;
    }

    @Override
    public ModelPart root() {
        return this.root;
    }
}
