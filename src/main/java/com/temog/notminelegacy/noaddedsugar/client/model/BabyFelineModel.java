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
import net.minecraft.world.entity.animal.Cat;

/**
 * Bespoke baby feline (kitten) mesh backported from new vanilla (26.1.2) — shared by baby cats and
 * baby ocelots (in 26.x both {@code BabyCatModel} and {@code BabyOcelotModel} are thin subclasses of
 * a single {@code BabyFelineModel}; only the texture differs). The cat-only lie-down/relax poses are
 * guarded {@code > 0}, which is always false for ocelots (they never lie down), so the one model and
 * one {@code setupAnim} serve both.
 *
 * <p>Extends {@code AgeableListModel} directly (NOT 1.20.1 {@code OcelotModel}, whose ctor bakes adult
 * young-scaling via {@code super(true, 10, 4)}) with {@code super(false, …, 1, 1, 0)} so the bespoke
 * kitten mesh is rendered 1:1. The {@code setupAnim} transcribes 26.x {@code BabyFelineModel.setupAnim}
 * verbatim; since 1.20.1 has no per-frame auto-reset and that code offsets relatively ({@code +=}),
 * every part is {@link ModelPart#resetPose()}-reset at the top. Cat-only amounts are captured in
 * {@link #prepareMobModel} (they need partialTick).
 */
public class BabyFelineModel<T extends Entity> extends AgeableListModel<T> {

    private final ModelPart head;
    private final ModelPart body;
    private final ModelPart tail1;
    private final ModelPart tail2;
    private final ModelPart leftFrontLeg;
    private final ModelPart rightFrontLeg;
    private final ModelPart leftHindLeg;
    private final ModelPart rightHindLeg;

    private boolean sitting;
    private float lieDownAmount;
    private float lieDownAmountTail;
    private float relaxStateOneAmount;

    public BabyFelineModel(ModelPart root) {
        super(false, 0.0F, 0.0F, 1.0F, 1.0F, 0.0F);
        this.head = root.getChild("head");
        this.body = root.getChild("body");
        this.tail1 = root.getChild("tail1");
        this.tail2 = root.getChild("tail2");
        this.leftFrontLeg = root.getChild("left_front_leg");
        this.rightFrontLeg = root.getChild("right_front_leg");
        this.leftHindLeg = root.getChild("left_hind_leg");
        this.rightHindLeg = root.getChild("right_hind_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-2.5F, -3.0F, -2.875F, 5.0F, 4.0F, 4.0F)
                .texOffs(18, 0).addBox(-2.0F, -4.0F, -0.875F, 1.0F, 1.0F, 2.0F)
                .texOffs(24, 0).addBox(1.0F, -4.0F, -0.875F, 1.0F, 1.0F, 2.0F)
                .texOffs(18, 3).addBox(-1.5F, -1.0F, -3.875F, 3.0F, 2.0F, 1.0F),
                PartPose.offset(0.0F, 20.0F, -3.125F));
        root.addOrReplaceChild("left_front_leg",
                CubeListBuilder.create().texOffs(18, 18).addBox(-0.5F, 0.0F, -1.0F, 1.0F, 2.0F, 2.0F),
                PartPose.offset(1.0F, 22.0F, -1.5F));
        root.addOrReplaceChild("right_front_leg",
                CubeListBuilder.create().texOffs(12, 18).addBox(-0.5F, 0.0F, -1.0F, 1.0F, 2.0F, 2.0F),
                PartPose.offset(-1.0F, 22.0F, -1.5F));
        root.addOrReplaceChild("left_hind_leg",
                CubeListBuilder.create().texOffs(18, 22).addBox(-0.5F, 0.0F, -1.0F, 1.0F, 2.0F, 2.0F),
                PartPose.offset(1.0F, 22.0F, 2.5F));
        root.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(0, 8).addBox(-2.0F, -1.5F, -3.5F, 4.0F, 3.0F, 7.0F),
                PartPose.offset(0.0F, 20.5F, 0.5F));
        root.addOrReplaceChild("right_hind_leg",
                CubeListBuilder.create().texOffs(12, 22).addBox(-0.5F, 0.0F, -1.0F, 1.0F, 2.0F, 2.0F),
                PartPose.offset(-1.0F, 22.0F, 2.5F));
        root.addOrReplaceChild("tail1",
                CubeListBuilder.create().texOffs(0, 18).addBox(-0.5F, -0.107F, 0.0849F, 1.0F, 1.0F, 5.0F),
                PartPose.offsetAndRotation(0.0F, 19.107F, 3.9151F, -0.567232F, 0.0F, 0.0F));
        root.addOrReplaceChild("tail2", CubeListBuilder.create(), PartPose.ZERO);
        return LayerDefinition.create(mesh, 32, 32);
    }

    @Override
    public void prepareMobModel(T entity, float limbSwing, float limbSwingAmount, float partialTick) {
        if (entity instanceof Cat cat) {
            this.sitting = cat.isInSittingPose();
            this.lieDownAmount = cat.getLieDownAmount(partialTick);
            this.lieDownAmountTail = cat.getLieDownAmountTail(partialTick);
            this.relaxStateOneAmount = cat.getRelaxStateOneAmount(partialTick);
        } else {
            this.sitting = false;
            this.lieDownAmount = 0.0F;
            this.lieDownAmountTail = 0.0F;
            this.relaxStateOneAmount = 0.0F;
        }
        super.prepareMobModel(entity, limbSwing, limbSwingAmount, partialTick);
    }

    @Override
    protected Iterable<ModelPart> headParts() {
        return ImmutableList.of(this.head);
    }

    @Override
    protected Iterable<ModelPart> bodyParts() {
        return ImmutableList.of(this.body, this.leftFrontLeg, this.rightFrontLeg,
                this.leftHindLeg, this.rightHindLeg, this.tail1, this.tail2);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        // 1.20.1 has no per-frame auto-reset; the 26.x logic offsets relatively, so restore the
        // baked initial pose first.
        this.head.resetPose();
        this.body.resetPose();
        this.tail1.resetPose();
        this.tail2.resetPose();
        this.leftFrontLeg.resetPose();
        this.rightFrontLeg.resetPose();
        this.leftHindLeg.resetPose();
        this.rightHindLeg.resetPose();

        final float ageScale = 1.0F; // bespoke kitten mesh is already baby-sized
        boolean crouching = entity.isCrouching();
        boolean sprinting = entity.isSprinting();
        boolean sit = this.sitting;
        // baby scurry: 1.20.1 doesn't apply the isBaby()?3 walk-anim multiplier the entity uses in 26.x
        float pos = limbSwing * 3.0F;
        float speed = limbSwingAmount;

        if (crouching) {
            this.body.y += 1.0F * ageScale;
            this.head.y += 2.0F * ageScale;
            this.tail1.y += 1.0F * ageScale;
            this.tail2.y += -4.0F * ageScale;
            this.tail2.z += 2.0F * ageScale;
            this.tail1.xRot = ((float) Math.PI / 2F);
            this.tail2.xRot = ((float) Math.PI / 2F);
        } else if (sprinting) {
            this.tail2.y = this.tail1.y;
            this.tail2.z += 2.0F * ageScale;
            this.tail1.xRot = ((float) Math.PI / 2F);
            this.tail2.xRot = ((float) Math.PI / 2F);
        }

        this.head.xRot = headPitch * ((float) Math.PI / 180F);
        this.head.yRot = netHeadYaw * ((float) Math.PI / 180F);

        if (!sit) {
            if (sprinting) {
                this.leftHindLeg.xRot = Mth.cos(pos * 0.6662F) * speed;
                this.rightHindLeg.xRot = Mth.cos(pos * 0.6662F + 0.3F) * speed;
                this.leftFrontLeg.xRot = Mth.cos(pos * 0.6662F + (float) Math.PI + 0.3F) * speed;
                this.rightFrontLeg.xRot = Mth.cos(pos * 0.6662F + (float) Math.PI) * speed;
                this.tail2.xRot = 1.7278761F + ((float) Math.PI / 10F) * Mth.cos(pos) * speed;
            } else {
                this.leftHindLeg.xRot = Mth.cos(pos * 0.6662F) * speed;
                this.rightHindLeg.xRot = Mth.cos(pos * 0.6662F + (float) Math.PI) * speed;
                this.leftFrontLeg.xRot = Mth.cos(pos * 0.6662F + (float) Math.PI) * speed;
                this.rightFrontLeg.xRot = Mth.cos(pos * 0.6662F) * speed;
                if (!crouching) {
                    this.tail2.xRot = 1.7278761F + ((float) Math.PI / 4F) * Mth.cos(pos) * speed;
                } else {
                    this.tail2.xRot = 1.7278761F + 0.47123894F * Mth.cos(pos) * speed;
                }
            }
        } else {
            this.body.xRot += -0.43633232F;
            ++this.body.y;
            this.head.z += 0.75F;
            this.tail1.xRot += 0.5454154F;
            this.tail1.y += 4.0F;
            this.tail1.z -= 0.9F;
            this.leftHindLeg.z -= 0.9F;
            this.rightHindLeg.z -= 0.9F;
        }

        if (this.lieDownAmount > 0.0F) {
            ++this.body.x;
            this.head.xRot = Mth.rotLerp(this.lieDownAmount, this.head.xRot, 0.17453292F);
            this.head.zRot = Mth.rotLerp(this.lieDownAmount, this.head.zRot, -1.3089969F);
            ++this.head.x;
            this.head.y += 0.75F;
            this.head.z -= 0.5F;
            this.rightFrontLeg.xRot = (-(float) Math.PI / 4F);
            this.rightFrontLeg.x += 3.5F;
            this.rightFrontLeg.y -= 0.5F;
            this.leftFrontLeg.xRot = (-(float) Math.PI / 2F);
            ++this.leftFrontLeg.x;
            --this.leftFrontLeg.y;
            this.leftFrontLeg.z -= 2.0F;
            this.rightHindLeg.xRot = 0.6981317F;
            this.rightHindLeg.yRot = 0.34906584F;
            this.rightHindLeg.zRot = -0.34906584F;
            this.rightHindLeg.x += 2.5F;
            this.rightHindLeg.y -= 0.25F;
            this.rightHindLeg.z += 0.5F;
            ++this.leftHindLeg.x;
            --this.leftHindLeg.z;
            this.tail1.xRot += Mth.rotLerp(this.lieDownAmountTail, this.tail1.xRot, (-(float) Math.PI / 6F));
            this.tail1.zRot += Mth.rotLerp(this.lieDownAmountTail, this.tail1.zRot, -0.17453292F);
            ++this.tail1.x;
            this.tail1.y += 0.5F;
            this.tail1.z -= 0.25F;
        }

        if (this.relaxStateOneAmount > 0.0F) {
            this.head.xRot = Mth.rotLerp(this.relaxStateOneAmount, this.head.xRot, -0.58177644F);
        }
    }
}
