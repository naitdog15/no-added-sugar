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
import net.minecraft.world.entity.animal.horse.AbstractChestedHorse;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Backport of the new vanilla baby donkey model, shared by baby donkeys and baby mules (they differ
 * by texture only). Bespoke 64x64 mesh (long ears, all parts nested under {@code body}), not the
 * 1.20.1 adult young-scaled. Geometry + animation from the modern {@code BabyDonkeyModel} /
 * {@code DonkeyModel} / {@code AbstractEquineModel}; see
 * {@code reference/no_added_sugar_analysis/new_vanilla_horse_donkey.md}.
 *
 * <p>Same approach as {@link BabyHorseModel}: extend {@link AgeableListModel}, neutralize young
 * scaling, reset to base pose then apply the shared equine animation in {@link #prepareMobModel}.
 * Uses the donkey hook constants and the baby-donkey head override (the foal pins its head pitch to
 * a fixed -30deg and uses a 90deg eat coefficient). Baby donkeys/mules cannot carry a chest, so no
 * chest geometry is included.
 */
@OnlyIn(Dist.CLIENT)
public class BabyDonkeyModel<T extends AbstractChestedHorse> extends AgeableListModel<T> {

    private static final float DEG = (float) Math.PI / 180.0F;
    private static final float PI = (float) Math.PI;

    private final ModelPart body;
    private final ModelPart headParts;
    private final ModelPart tail;
    private final ModelPart leftFrontLeg;
    private final ModelPart rightFrontLeg;
    private final ModelPart leftHindLeg;
    private final ModelPart rightHindLeg;

    public BabyDonkeyModel(ModelPart root) {
        super(false, 0.0F, 0.0F, 1.0F, 1.0F, 0.0F);
        this.body = root.getChild("body");
        this.headParts = this.body.getChild("head_parts");
        this.tail = this.body.getChild("tail");
        this.leftFrontLeg = this.body.getChild("left_front_leg");
        this.rightFrontLeg = this.body.getChild("right_front_leg");
        this.leftHindLeg = this.body.getChild("left_hind_leg");
        this.rightHindLeg = this.body.getChild("right_hind_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(0, 13).addBox(-5.0F, -3.0F, -7.0F, 8.0F, 6.0F, 14.0F),
                PartPose.offset(1.0F, 14.0F, 0.0F));

        PartDefinition tail = body.addOrReplaceChild("tail",
                CubeListBuilder.create(), PartPose.offset(0.0F, -1.5F, 6.5F));
        tail.addOrReplaceChild("tail_r1",
                CubeListBuilder.create().texOffs(24, 33).addBox(-2.5F, -1.0F, -0.5F, 3.0F, 3.0F, 8.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.7418F, 0.0F, 0.0F));

        body.addOrReplaceChild("left_hind_leg",
                CubeListBuilder.create().texOffs(12, 44).addBox(-2.5F, -1.5F, -1.5F, 3.0F, 8.0F, 3.0F),
                PartPose.offset(2.25F, 3.5F, 5.25F));
        body.addOrReplaceChild("right_hind_leg",
                CubeListBuilder.create().texOffs(0, 44).addBox(-2.5F, -1.5F, -1.5F, 3.0F, 8.0F, 3.0F),
                PartPose.offset(-2.4F, 3.5F, 5.4F));
        body.addOrReplaceChild("left_front_leg",
                CubeListBuilder.create().texOffs(12, 33).addBox(-2.5F, -1.5F, -1.5F, 3.0F, 8.0F, 3.0F),
                PartPose.offset(2.4F, 3.5F, -5.3F));
        body.addOrReplaceChild("right_front_leg",
                CubeListBuilder.create().texOffs(0, 33).addBox(-2.5F, -1.5F, -1.5F, 3.0F, 8.0F, 3.0F),
                PartPose.offset(-2.4F, 3.5F, -5.4F));

        PartDefinition headParts = body.addOrReplaceChild("head_parts",
                CubeListBuilder.create(), PartPose.offset(0.0F, -3.0F, -5.0F));
        headParts.addOrReplaceChild("neck_r1",
                CubeListBuilder.create().texOffs(30, 9).addBox(-3.0F, -6.0F, -3.0F, 4.0F, 8.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.3927F, 0.0F, 0.0F));
        PartDefinition head = headParts.addOrReplaceChild("head",
                CubeListBuilder.create(), PartPose.offset(0.0F, -5.0F, -3.0F));
        head.addOrReplaceChild("head_r1",
                CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -3.6F, -8.4F, 6.0F, 4.0F, 9.0F),
                PartPose.offsetAndRotation(0.0F, -1.0F, 1.0F, 0.3927F, 0.0F, 0.0F));
        head.addOrReplaceChild("left_ear",
                CubeListBuilder.create().texOffs(0, 0).addBox(-2.0F, -6.5F, -0.3F, 2.0F, 7.0F, 1.0F),
                PartPose.offsetAndRotation(2.0F, -3.5F, -1.0F, 0.48F, 0.0F, 0.48F));
        head.addOrReplaceChild("right_ear",
                CubeListBuilder.create().texOffs(22, 0).mirror().addBox(-2.0F, -6.5F, -0.3F, 2.0F, 7.0F, 1.0F).mirror(false),
                PartPose.offsetAndRotation(-2.0F, -3.5F, -1.0F, 0.48F, 0.0F, -0.48F));

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    protected Iterable<ModelPart> headParts() {
        return ImmutableList.of();
    }

    @Override
    protected Iterable<ModelPart> bodyParts() {
        return ImmutableList.of(this.body);
    }

    @Override
    public void prepareMobModel(T donkey, float limbSwing, float limbSwingAmount, float partialTick) {
        super.prepareMobModel(donkey, limbSwing, limbSwingAmount, partialTick);
        this.body.resetPose();
        this.headParts.resetPose();
        this.tail.resetPose();
        this.leftFrontLeg.resetPose();
        this.rightFrontLeg.resetPose();
        this.leftHindLeg.resetPose();
        this.rightHindLeg.resetPose();

        float pos = limbSwing * 3.0F;
        float speed = limbSwingAmount;

        float bodyRot = Mth.rotLerp(partialTick, donkey.yBodyRotO, donkey.yBodyRot);
        float headRot = Mth.rotLerp(partialTick, donkey.yHeadRotO, donkey.yHeadRot);
        float headYaw = Mth.clamp(headRot - bodyRot, -20.0F, 20.0F);

        float eat = donkey.getEatAnim(partialTick);
        float stand = donkey.getStandAnim(partialTick);
        float notStand = 1.0F - stand;
        float feed = donkey.getMouthAnim(partialTick);
        boolean animTail = donkey.tailCounter != 0;
        float age = (float) donkey.tickCount + partialTick;

        float yawRad = headYaw * DEG;
        float waterSpeed = donkey.isInWater() ? 0.2F : 1.0F;
        float cosA = Mth.cos(waterSpeed * pos * 0.6662F + PI);
        float legSwing = cosA * 0.8F * speed;

        // Head: baby donkey forces a fixed -30deg pitch and a 90deg eat coefficient.
        float donkeyPitch = -30.0F * DEG;
        float f6 = (1.0F - Math.max(stand, eat))
                * (0.5235988F + donkeyPitch + feed * (Mth.sin(age) * 0.05F));
        this.headParts.xRot = stand * (0.2617994F + donkeyPitch)
                + eat * (1.5707964F + Mth.sin(age) * 0.05F) + f6;
        this.headParts.yRot = stand * yawRad + (1.0F - Math.max(stand, eat)) * yawRad;

        // animateHeadPartsPlacement (donkey hook)
        this.headParts.y = Mth.lerp(eat, this.headParts.y, -1.2F);
        this.headParts.z = Mth.lerp(eat, this.headParts.z, -3.6F);

        this.body.xRot = stand * (-PI / 4.0F) + notStand * this.body.xRot;

        // front legs lift while rearing (donkey: yOffset 1, zOffset 0.5)
        this.leftFrontLeg.y -= 1.0F * stand;
        this.leftFrontLeg.z += 0.5F * stand;
        this.rightFrontLeg.y = this.leftFrontLeg.y;
        this.rightFrontLeg.z = this.leftFrontLeg.z;

        float standAngle = 1.0471976F * stand; // donkey legStandAngle 60deg
        float frontStandCos = Mth.cos(age * 0.6F + PI);
        float xRotOff = 0.0F; // donkey legStandingXRotOffset
        this.leftHindLeg.xRot = standAngle - cosA * 0.5F * speed * notStand;
        this.rightHindLeg.xRot = standAngle + cosA * 0.5F * speed * notStand;
        this.leftFrontLeg.xRot = (xRotOff + frontStandCos) * stand + legSwing * notStand;
        this.rightFrontLeg.xRot = (xRotOff - frontStandCos) * stand - legSwing * notStand;

        // offsetLegPositionWhenStanding (donkey hook: hind legs sink while rearing)
        this.leftHindLeg.y = Mth.lerp(stand, this.leftHindLeg.y, -0.3F);
        this.rightHindLeg.y = Mth.lerp(stand, this.leftHindLeg.y, -0.3F);

        // tail (donkey: tailXRotOffset -45deg)
        this.tail.xRot = -0.7853982F + 0.5235988F + speed * 0.75F;
        this.tail.y += speed;
        this.tail.z += speed * 2.0F;
        this.tail.yRot = animTail ? Mth.cos(age * 0.7F) : 0.0F;
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        // All animation is done in prepareMobModel.
    }
}
