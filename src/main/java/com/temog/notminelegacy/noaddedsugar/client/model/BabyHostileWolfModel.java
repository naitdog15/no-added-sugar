package com.temog.notminelegacy.noaddedsugar.client.model;

import com.google.common.collect.ImmutableList;

import net.minecraft.client.model.AgeableListModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;

/**
 * Baby model for Twilight Forest's Hostile/Mist/Winter wolves — the same 26.x wolf-pup mesh as
 * {@link BabyWolfModel} (baked from the shared {@code WOLF_BABY} layer) but typed {@code <T extends Entity>}
 * and with a simpler {@code setupAnim} that uses NO {@code Wolf}-specific getters. TF's wolves are
 * {@code Monster}s (not {@code Wolf}s), so {@code BabyWolfModel}'s {@code setupAnim(Wolf,…)} bridge would
 * {@code (Wolf)}-cast-CCE on them; this model avoids that. The water-shake roll and sit pose are dropped
 * (TF wolves don't do either); the tail droop comes from the {@code ageInTicks} slot, which the TF wolf
 * renderers fill with {@code getTailAngle()} via {@code getBob}.
 */
public class BabyHostileWolfModel<T extends Entity> extends AgeableListModel<T> {

    private final ModelPart head;
    private final ModelPart body;
    private final ModelPart tail;
    private final ModelPart rightHindLeg;
    private final ModelPart leftHindLeg;
    private final ModelPart rightFrontLeg;
    private final ModelPart leftFrontLeg;

    public BabyHostileWolfModel(ModelPart root) {
        super(false, 0.0F, 0.0F, 1.0F, 1.0F, 0.0F);
        this.head = root.getChild("head");
        this.body = root.getChild("body");
        this.tail = root.getChild("tail");
        this.rightHindLeg = root.getChild("right_hind_leg");
        this.leftHindLeg = root.getChild("left_hind_leg");
        this.rightFrontLeg = root.getChild("right_front_leg");
        this.leftFrontLeg = root.getChild("left_front_leg");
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
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        this.head.resetPose();
        this.body.resetPose();
        this.tail.resetPose();
        this.rightHindLeg.resetPose();
        this.leftHindLeg.resetPose();
        this.rightFrontLeg.resetPose();
        this.leftFrontLeg.resetPose();

        float pos = limbSwing * 3.0F; // baby scurry
        float speed = limbSwingAmount;
        this.rightHindLeg.xRot = Mth.cos(pos * 0.6662F) * 1.4F * speed;
        this.leftHindLeg.xRot = Mth.cos(pos * 0.6662F + (float) Math.PI) * 1.4F * speed;
        this.rightFrontLeg.xRot = Mth.cos(pos * 0.6662F + (float) Math.PI) * 1.4F * speed;
        this.leftFrontLeg.xRot = Mth.cos(pos * 0.6662F) * 1.4F * speed;

        this.head.xRot = headPitch * ((float) Math.PI / 180F);
        this.head.yRot = netHeadYaw * ((float) Math.PI / 180F);
        this.tail.xRot = ageInTicks; // tail droop angle (renderer getBob → getTailAngle)
        this.tail.yRot = Mth.cos(pos * 0.6662F) * 1.4F * speed; // wag with the gait
    }
}
