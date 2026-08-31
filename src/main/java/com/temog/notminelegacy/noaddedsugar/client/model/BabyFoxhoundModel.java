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
import net.minecraft.world.entity.animal.Wolf;

/**
 * Baby Quark Foxhound (puppy). Per the user's direction the foxhound baby IS our {@link BabyWolfModel}
 * wolf-pup body — identical head/ears/snout/body/legs and their UV (so the foxhound puppy texture is a
 * recolour of the wolf-pup texture) — but with a bushier <b>fox-style tail</b> ("nether fox × wolf").
 * The tail box lives in an extended UV region ({@code texOffs(0,32)} on a 32×48 atlas; kept in sync with
 * {@code gen_foxhound_baby.py}) and is baked drooping; {@code setupAnim} wags/shakes it but never sets
 * {@code tail.xRot}, so the baked droop survives.
 *
 * <p>Typed {@code <T extends Wolf>} (Foxhound extends Wolf) so this stays free of any Quark reference and
 * can be registered/baked unconditionally. Extends {@link AgeableListModel} directly (no young-scaling).
 */
public class BabyFoxhoundModel<T extends Wolf> extends AgeableListModel<T> {

    private final ModelPart head;
    private final ModelPart body;
    private final ModelPart rightHindLeg;
    private final ModelPart leftHindLeg;
    private final ModelPart rightFrontLeg;
    private final ModelPart leftFrontLeg;
    private final ModelPart tail;

    private float headRollAngle;
    private float bodyRoll0;
    private float bodyRollBody;
    private float bodyRollTail;

    public BabyFoxhoundModel(ModelPart root) {
        super(false, 0.0F, 0.0F, 1.0F, 1.0F, 0.0F);
        this.head = root.getChild("head");
        this.body = root.getChild("body");
        this.rightHindLeg = root.getChild("right_hind_leg");
        this.leftHindLeg = root.getChild("left_hind_leg");
        this.rightFrontLeg = root.getChild("right_front_leg");
        this.leftFrontLeg = root.getChild("left_front_leg");
        this.tail = root.getChild("tail");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        // --- wolf-pup body (verbatim from BabyWolfModel, same UV) ---
        PartDefinition head = root.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(0, 12).addBox(-2.99F, -3.25F, -3.0F, 6.0F, 5.0F, 5.0F, new CubeDeformation(0.025F))
                        .texOffs(17, 12).addBox(-1.5F, -0.24F, -5.0F, 3.0F, 2.0F, 2.0F),
                PartPose.offset(0.0F, 18.25F, -4.0F));
        head.addOrReplaceChild("right_ear",
                CubeListBuilder.create().texOffs(0, 5).addBox(-1.0F, -1.0F, -0.5F, 2.0F, 2.0F, 1.0F),
                PartPose.offset(-2.0F, -4.25F, -0.5F));
        head.addOrReplaceChild("left_ear",
                CubeListBuilder.create().texOffs(20, 5).addBox(-1.0F, -1.0F, -0.5F, 2.0F, 2.0F, 1.0F),
                PartPose.offset(2.0F, -4.25F, -0.5F));
        root.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(0, 0).addBox(-3.0F, -2.0F, -4.0F, 6.0F, 4.0F, 8.0F),
                PartPose.offset(0.0F, 19.0F, 0.0F));
        root.addOrReplaceChild("right_hind_leg",
                CubeListBuilder.create().texOffs(0, 22).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 2.0F),
                PartPose.offset(-1.5F, 21.0F, 3.0F));
        root.addOrReplaceChild("left_hind_leg",
                CubeListBuilder.create().texOffs(8, 22).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 2.0F),
                PartPose.offset(1.5F, 21.0F, 3.0F));
        root.addOrReplaceChild("right_front_leg",
                CubeListBuilder.create().texOffs(0, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 2.0F),
                PartPose.offset(-1.5F, 21.0F, -3.0F));
        root.addOrReplaceChild("left_front_leg",
                CubeListBuilder.create().texOffs(20, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 2.0F),
                PartPose.offset(1.5F, 21.0F, -3.0F));
        // --- bushy fox tail (extended UV region) ---
        root.addOrReplaceChild("tail",
                CubeListBuilder.create().texOffs(0, 32).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 6.0F),
                PartPose.offsetAndRotation(0.0F, 18.0F, 4.0F, 0.6F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 32, 48);
    }

    @Override
    public void prepareMobModel(T wolf, float limbSwing, float limbSwingAmount, float partialTick) {
        this.headRollAngle = wolf.getHeadRollAngle(partialTick);
        this.bodyRoll0 = wolf.getBodyRollAngle(partialTick, 0.0F);
        this.bodyRollBody = wolf.getBodyRollAngle(partialTick, -0.16F);
        this.bodyRollTail = wolf.getBodyRollAngle(partialTick, -0.2F);
        super.prepareMobModel(wolf, limbSwing, limbSwingAmount, partialTick);
    }

    @Override
    protected Iterable<ModelPart> headParts() {
        return ImmutableList.of(this.head);
    }

    @Override
    protected Iterable<ModelPart> bodyParts() {
        return ImmutableList.of(this.body, this.rightHindLeg, this.leftHindLeg,
                this.rightFrontLeg, this.leftFrontLeg, this.tail);
    }

    @Override
    public void setupAnim(T wolf, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        this.head.resetPose();
        this.body.resetPose();
        this.tail.resetPose();
        this.rightHindLeg.resetPose();
        this.leftHindLeg.resetPose();
        this.rightFrontLeg.resetPose();
        this.leftFrontLeg.resetPose();

        final float ageScale = 1.0F;
        float pos = limbSwing * 3.0F;
        float speed = limbSwingAmount;

        // fox tail wag (yRot); the baked droop (xRot) is preserved — never overwritten
        this.tail.yRot = wolf.isAngry() ? 0.0F : Mth.cos(pos * 0.6662F) * 1.4F * speed;

        if (wolf.isInSittingPose()) {
            this.body.y += 4.0F * ageScale;
            this.body.z -= 2.0F * ageScale;
            this.body.xRot = ((float) Math.PI / 4F) - 1.0F;
            this.tail.y += 9.0F * ageScale;
            this.tail.z -= 2.0F * ageScale;
            this.rightHindLeg.y += 6.7F * ageScale;
            this.rightHindLeg.z -= 5.0F * ageScale;
            this.rightHindLeg.xRot = ((float) Math.PI * 1.5F);
            this.leftHindLeg.y += 6.7F * ageScale;
            this.leftHindLeg.z -= 5.0F * ageScale;
            this.leftHindLeg.xRot = ((float) Math.PI * 1.5F);
            this.rightFrontLeg.xRot = 5.811947F;
            this.rightFrontLeg.x += 0.01F * ageScale;
            this.rightFrontLeg.y += 1.0F * ageScale;
            this.leftFrontLeg.xRot = 5.811947F;
            this.leftFrontLeg.x -= 0.01F * ageScale;
            this.leftFrontLeg.y += 1.0F * ageScale;
        } else {
            this.rightHindLeg.xRot = Mth.cos(pos * 0.6662F) * 1.4F * speed;
            this.leftHindLeg.xRot = Mth.cos(pos * 0.6662F + (float) Math.PI) * 1.4F * speed;
            this.rightFrontLeg.xRot = Mth.cos(pos * 0.6662F + (float) Math.PI) * 1.4F * speed;
            this.leftFrontLeg.xRot = Mth.cos(pos * 0.6662F) * 1.4F * speed;
        }

        // shake-off-water roll
        this.body.zRot = this.bodyRollBody;
        this.head.zRot = this.headRollAngle + this.bodyRoll0;
        this.tail.zRot = this.bodyRollTail;

        // head look
        this.head.xRot = headPitch * ((float) Math.PI / 180F);
        this.head.yRot = netHeadYaw * ((float) Math.PI / 180F);
    }
}
