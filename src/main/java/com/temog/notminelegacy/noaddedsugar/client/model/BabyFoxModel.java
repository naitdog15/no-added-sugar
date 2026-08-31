package com.temog.notminelegacy.noaddedsugar.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.model.FoxModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.animal.Fox;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Backport of the new vanilla baby fox (kit) model — a bespoke, chibi-proportioned 32x32 mesh,
 * <em>not</em> the 1.20.1 adult model young-scaled. Geometry + pose constants from the modern
 * {@code BabyFoxModel} / {@code FoxModel} base; see the analysis notes.
 *
 * <p>Extends 1.20.1 {@link FoxModel} (so the held-item layer, which casts the renderer's model to
 * {@code FoxModel} and reads {@code head}, keeps working for kits carrying items). Because that base
 * bakes adult young-scaling (which would shrink the already-kit-sized mesh), {@link #renderToBuffer}
 * forces {@code young=false} so {@code AgeableListModel} renders at the authored size.
 *
 * <p>{@code setupAnim} reproduces the 26.x fox animation (walk + sit / sleep / crouch / faceplant /
 * head-look) with the baby-tuned pose constants, which offset parts relative to the base pose — so
 * the parts are {@code resetPose}-reset each frame (1.20.1 has no per-frame reset). The kit's
 * keyframe-based walk in 26.x is reproduced here as the standard leg-swing (the held-item-layer
 * requirement forces {@code AgeableListModel}, which has no {@code animateWalk}), with the 3x baby
 * scurry. The pounce/faceplant body pitch is handled by {@code FoxRenderer.setupRotations}.
 *
 * <p>Baby foxes have no dedicated sounds, so this is a model + texture backport only.
 */
@OnlyIn(Dist.CLIENT)
public class BabyFoxModel<T extends Fox> extends FoxModel<T> {

    private static final float DEG = (float) Math.PI / 180.0F;
    private static final float PI = (float) Math.PI;

    private final ModelPart body;
    private final ModelPart rightHindLeg;
    private final ModelPart leftHindLeg;
    private final ModelPart rightFrontLeg;
    private final ModelPart leftFrontLeg;
    private final ModelPart tail;

    private float legMotionPos;
    private float crouchAmount;
    private float headRollAngle;

    public BabyFoxModel(ModelPart root) {
        super(root); // FoxModel grabs the public `head` (and its own private parts) from the same root
        this.body = root.getChild("body");
        this.rightHindLeg = root.getChild("right_hind_leg");
        this.leftHindLeg = root.getChild("left_hind_leg");
        this.rightFrontLeg = root.getChild("right_front_leg");
        this.leftFrontLeg = root.getChild("left_front_leg");
        this.tail = this.body.getChild("tail");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        CubeDeformation none = new CubeDeformation(0.0F);

        root.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-3.0F, -2.125F, -5.125F, 6.0F, 5.0F, 5.0F, none)
                        .texOffs(18, 20).addBox(-1.0F, 0.875F, -7.125F, 2.0F, 2.0F, 2.0F, none)
                        .texOffs(22, 8).addBox(-3.0F, -4.125F, -4.125F, 2.0F, 2.0F, 1.0F, none)
                        .texOffs(22, 11).addBox(1.0F, -4.125F, -4.125F, 2.0F, 2.0F, 1.0F, none),
                PartPose.offset(0.0F, 18.125F, 0.125F));

        root.addOrReplaceChild("right_hind_leg",
                CubeListBuilder.create().texOffs(22, 4).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.0F, 2.0F, none),
                PartPose.offset(-1.5F, 22.0F, 4.0F));
        root.addOrReplaceChild("left_hind_leg",
                CubeListBuilder.create().texOffs(22, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.0F, 2.0F, none),
                PartPose.offset(1.5F, 22.0F, 4.0F));
        root.addOrReplaceChild("right_front_leg",
                CubeListBuilder.create().texOffs(22, 4).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.0F, 2.0F, none),
                PartPose.offset(-1.5F, 22.0F, 0.0F));
        root.addOrReplaceChild("left_front_leg",
                CubeListBuilder.create().texOffs(22, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.0F, 2.0F, none),
                PartPose.offset(1.5F, 22.0F, 0.0F));

        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(0, 10).addBox(-2.5F, -2.0F, -3.0F, 5.0F, 4.0F, 6.0F, none),
                PartPose.offset(0.0F, 20.0F, 2.0F));
        body.addOrReplaceChild("tail",
                CubeListBuilder.create().texOffs(0, 20).addBox(-1.5F, -1.48F, -1.0F, 3.0F, 3.0F, 6.0F, none),
                PartPose.offset(0.0F, -0.5F, 3.0F));

        return LayerDefinition.create(mesh, 32, 32);
    }

    /** Render at the authored kit size — the bespoke mesh is already baby-sized, so skip young-scaling. */
    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer consumer, int packedLight, int overlay,
                               float r, float g, float b, float a) {
        boolean wasYoung = this.young;
        this.young = false;
        super.renderToBuffer(poseStack, consumer, packedLight, overlay, r, g, b, a);
        this.young = wasYoung;
    }

    @Override
    public void prepareMobModel(T fox, float limbSwing, float limbSwingAmount, float partialTick) {
        // Capture the values needing partial tick; all part posing happens in setupAnim.
        this.crouchAmount = fox.getCrouchAmount(partialTick);
        this.headRollAngle = fox.getHeadRollAngle(partialTick);
    }

    @Override
    public void setupAnim(T fox, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        // The baby poses offset parts relative to the baked pose, so reset first.
        this.head.resetPose();
        this.body.resetPose();
        this.tail.resetPose();
        this.rightHindLeg.resetPose();
        this.leftHindLeg.resetPose();
        this.rightFrontLeg.resetPose();
        this.leftFrontLeg.resetPose();

        // --- walking pose ---
        this.head.zRot = this.headRollAngle;
        this.rightHindLeg.visible = true;
        this.leftHindLeg.visible = true;
        this.rightFrontLeg.visible = true;
        this.leftFrontLeg.visible = true;
        float pos = limbSwing * 3.0F; // babies scurry 3x
        this.rightHindLeg.xRot = Mth.cos(pos * 0.6662F) * 1.4F * limbSwingAmount;
        this.leftHindLeg.xRot = Mth.cos(pos * 0.6662F + PI) * 1.4F * limbSwingAmount;
        this.rightFrontLeg.xRot = Mth.cos(pos * 0.6662F + PI) * 1.4F * limbSwingAmount;
        this.leftFrontLeg.xRot = Mth.cos(pos * 0.6662F) * 1.4F * limbSwingAmount;

        boolean crouching = fox.isCrouching();
        boolean sleeping = fox.isSleeping();
        boolean sitting = fox.isSitting();
        boolean faceplanted = fox.isFaceplanted();

        if (crouching) {
            // base crouch + baby body lift
            this.body.xRot += 0.10471976F;
            this.head.y += this.crouchAmount;
            this.body.y += this.crouchAmount / 6.0F;
            float wiggle = Mth.cos(ageInTicks) * 0.05F;
            this.body.yRot = wiggle;
            this.rightHindLeg.zRot = wiggle;
            this.leftHindLeg.zRot = wiggle;
            this.rightFrontLeg.zRot = wiggle / 2.0F;
            this.leftFrontLeg.zRot = wiggle / 2.0F;
        } else if (sleeping) {
            this.rightHindLeg.visible = false;
            this.leftHindLeg.visible = false;
            this.rightFrontLeg.visible = false;
            this.leftFrontLeg.visible = false;
            this.body.zRot = -PI / 2.0F;
            this.body.xRot = -0.17453292F;
            this.body.y += 1.0F;
            this.body.z -= 1.0F;
            this.body.x -= 1.0F;
            this.tail.xRot = -2.1816616F;
            this.tail.x -= 0.7F;
            this.tail.z += 0.6F;
            this.tail.y += 0.9F;
            this.head.x -= 2.0F;
            this.head.y += 2.8F;
            this.head.z -= 4.0F;
            this.head.yRot = -2.0943952F;
            this.head.zRot = 0.0F;
        } else if (sitting) {
            this.head.xRot = 0.0F;
            this.head.yRot = 0.0F;
            this.body.xRot = -0.959931F;
            this.body.z -= 4.5F;
            this.body.y += 3.0F;
            this.tail.y -= 0.6F;
            this.tail.z -= 2.0F;
            this.tail.xRot = 0.95993114F;
            this.head.y -= 0.75F;
            this.rightFrontLeg.xRot = -0.2617994F;
            this.leftFrontLeg.xRot = -0.2617994F;
            this.rightFrontLeg.z -= 1.0F;
            this.leftFrontLeg.z -= 1.0F;
            this.rightFrontLeg.x += 0.01F;
            this.leftFrontLeg.x -= 0.01F;
            this.rightHindLeg.z -= 3.75F;
            this.leftHindLeg.z -= 3.75F;
            this.rightHindLeg.x += 0.01F;
            this.leftHindLeg.x -= 0.01F;
        }

        // --- head look (when not in a fixed-head pose) ---
        if (!sleeping && !faceplanted && !crouching) {
            this.head.xRot = headPitch * DEG;
            this.head.yRot = netHeadYaw * DEG;
        }

        if (sleeping) {
            this.head.xRot = 0.0F;
            this.head.yRot = -2.0943952F;
            this.head.zRot = Mth.cos(ageInTicks * 0.027F) / 22.0F;
        }

        if (faceplanted) {
            this.legMotionPos += 0.67F;
            this.rightHindLeg.xRot = Mth.cos(this.legMotionPos * 0.4662F) * 0.1F;
            this.leftHindLeg.xRot = Mth.cos(this.legMotionPos * 0.4662F + PI) * 0.1F;
            this.rightFrontLeg.xRot = Mth.cos(this.legMotionPos * 0.4662F + PI) * 0.1F;
            this.leftFrontLeg.xRot = Mth.cos(this.legMotionPos * 0.4662F) * 0.1F;
        }
    }
}
