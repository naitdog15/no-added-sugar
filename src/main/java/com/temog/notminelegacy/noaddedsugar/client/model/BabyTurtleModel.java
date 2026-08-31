package com.temog.notminelegacy.noaddedsugar.client.model;

import net.minecraft.client.model.QuadrupedModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.animal.Turtle;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Backport of the new vanilla baby turtle model — a bespoke, tiny 16x16 mesh (round shell, small
 * head, flat flipper legs), <em>not</em> the 1.20.1 adult model dramatically young-scaled. Geometry
 * from the modern {@code BabyTurtleModel}; see the analysis notes. The baby has no {@code egg_belly}
 * (only adults lay eggs), so it extends {@link QuadrupedModel} directly rather than the 1.20.1
 * {@code TurtleModel} (whose constructor requires an egg-belly part and bakes huge young-scaling).
 *
 * <p>The mesh is already hatchling-sized, so the super constructor neutralizes the young transform.
 * {@code setupAnim} reproduces the turtle flipper animation (the lazy swim paddle in water; the
 * faster shuffle on land), matching 1.20.1 {@code TurtleModel}. Babies scurry 3x (the entity
 * walk-animation is not age-scaled in 1.20.1), so {@code limbSwing} is tripled into the flipper terms.
 *
 * <p>Baby turtle SOUNDS are already vanilla in 1.20.1 ({@code Turtle} returns the {@code *_BABY}
 * hurt/death/shamble events), so this is a model + texture backport only.
 */
@OnlyIn(Dist.CLIENT)
public class BabyTurtleModel<T extends Turtle> extends QuadrupedModel<T> {

    private static final float PI = (float) Math.PI;

    public BabyTurtleModel(ModelPart root) {
        // scaleHead=false, babyYHeadOffset=0, babyZHeadOffset=0, babyHeadScale=1, babyBodyScale=1, bodyYOffset=0
        super(root, false, 0.0F, 0.0F, 1.0F, 1.0F, 0);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        root.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(0, 0).addBox(-2.0F, -1.0F, -2.0F, 4.0F, 2.0F, 4.0F),
                PartPose.offset(0.0F, 22.9F, 1.0F));
        root.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(0, 6).addBox(-1.5F, -2.0F, -3.0F, 3.0F, 3.0F, 3.0F),
                PartPose.offset(0.0F, 22.9F, -1.0F));

        root.addOrReplaceChild("right_hind_leg",
                CubeListBuilder.create().texOffs(-1, 0).addBox(-2.0F, 0.0F, -0.5F, 2.0F, 0.0F, 1.0F),
                PartPose.offset(-2.0F, 23.9F, 2.5F));
        root.addOrReplaceChild("left_hind_leg",
                CubeListBuilder.create().texOffs(-1, 1).addBox(0.0F, 0.0F, -0.5F, 2.0F, 0.0F, 1.0F),
                PartPose.offset(2.0F, 23.9F, 2.5F));
        root.addOrReplaceChild("right_front_leg",
                CubeListBuilder.create().texOffs(8, 6).addBox(-2.0F, 0.0F, -0.5F, 2.0F, 0.0F, 1.0F),
                PartPose.offset(-2.0F, 23.9F, -0.5F));
        root.addOrReplaceChild("left_front_leg",
                CubeListBuilder.create().texOffs(8, 7).addBox(0.0F, 0.0F, -0.5F, 2.0F, 0.0F, 1.0F),
                PartPose.offset(2.0F, 23.9F, -0.5F));

        return LayerDefinition.create(mesh, 16, 16);
    }

    @Override
    public void setupAnim(T turtle, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        super.setupAnim(turtle, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);

        float pos = limbSwing * 3.0F; // babies scurry 3x (not age-scaled by the 1.20.1 entity)
        float speed = limbSwingAmount;

        // In-water paddle (also the base pose on land before the land override below).
        this.rightHindLeg.xRot = Mth.cos(pos * 0.6662F * 0.6F) * 0.5F * speed;
        this.leftHindLeg.xRot = Mth.cos(pos * 0.6662F * 0.6F + PI) * 0.5F * speed;
        this.rightFrontLeg.zRot = Mth.cos(pos * 0.6662F * 0.6F + PI) * 0.5F * speed;
        this.leftFrontLeg.zRot = Mth.cos(pos * 0.6662F * 0.6F) * 0.5F * speed;
        this.rightFrontLeg.xRot = 0.0F;
        this.leftFrontLeg.xRot = 0.0F;
        this.rightFrontLeg.yRot = 0.0F;
        this.leftFrontLeg.yRot = 0.0F;
        this.rightHindLeg.yRot = 0.0F;
        this.leftHindLeg.yRot = 0.0F;

        if (!turtle.isInWater() && turtle.onGround()) {
            float f = turtle.isLayingEgg() ? 4.0F : 1.0F;
            float f1 = turtle.isLayingEgg() ? 2.0F : 1.0F;
            this.rightFrontLeg.yRot = Mth.cos(f * pos * 5.0F + PI) * 8.0F * speed * f1;
            this.rightFrontLeg.zRot = 0.0F;
            this.leftFrontLeg.yRot = Mth.cos(f * pos * 5.0F) * 8.0F * speed * f1;
            this.leftFrontLeg.zRot = 0.0F;
            this.rightHindLeg.yRot = Mth.cos(pos * 5.0F + PI) * 3.0F * speed;
            this.rightHindLeg.xRot = 0.0F;
            this.leftHindLeg.yRot = Mth.cos(pos * 5.0F) * 3.0F * speed;
            this.leftHindLeg.xRot = 0.0F;
        }
    }
}
