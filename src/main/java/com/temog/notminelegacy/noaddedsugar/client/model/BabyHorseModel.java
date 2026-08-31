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
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Backport of the new vanilla baby horse model — a bespoke, chibi-proportioned 64x64 mesh (big head,
 * short body, stubby single leg-set, no mane/upper-mouth), <em>not</em> the 1.20.1 adult model
 * young-scaled. Geometry + animation transcribed from the modern {@code BabyHorseModel} /
 * {@code AbstractEquineModel}; see {@code reference/no_added_sugar_analysis/new_vanilla_horse_donkey.md}.
 *
 * <p>Extends {@link AgeableListModel} directly (not 1.20.1 {@code HorseModel}, whose constructor bakes
 * adult young-scaling and a dual adult/baby leg set) and neutralizes the young transform via the
 * zero-offset / unit-scale super constructor — the mesh is already baby-proportioned.
 *
 * <p>The animation mirrors {@code AbstractEquineModel.setupAnim} (head tracking, rear-up/stand, eat,
 * mouth chew, tail flick, gallop leg-swing). It is done in {@link #prepareMobModel} (which has the
 * partial tick the eat/stand/mouth getters need), exactly like 1.20.1 {@code HorseModel}. Because the
 * 26.x logic offsets relative to the base pose, every animated part is reset to its baked pose first.
 * Babies scurry 3x (the entity's walk-anim is not age-scaled in 1.20.1), so {@code limbSwing} is
 * tripled into the swing terms.
 */
@OnlyIn(Dist.CLIENT)
public class BabyHorseModel<T extends AbstractHorse> extends AgeableListModel<T> {

    private static final float DEG = (float) Math.PI / 180.0F;
    private static final float PI = (float) Math.PI;

    private final ModelPart body;
    private final ModelPart headParts;
    private final ModelPart tail;
    private final ModelPart leftFrontLeg;
    private final ModelPart rightFrontLeg;
    private final ModelPart leftHindLeg;
    private final ModelPart rightHindLeg;

    public BabyHorseModel(ModelPart root) {
        super(false, 0.0F, 0.0F, 1.0F, 1.0F, 0.0F);
        this.body = root.getChild("body");
        this.headParts = root.getChild("head_parts");
        this.tail = this.body.getChild("tail");
        this.leftFrontLeg = root.getChild("left_front_leg");
        this.rightFrontLeg = root.getChild("right_front_leg");
        this.leftHindLeg = root.getChild("left_hind_leg");
        this.rightHindLeg = root.getChild("right_hind_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        CubeDeformation d = CubeDeformation.NONE;

        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(0, 13).addBox(-4.0F, -3.5F, -7.0F, 8.0F, 7.0F, 14.0F, d),
                PartPose.offset(0.0F, 12.5F, 0.0F));
        body.addOrReplaceChild("tail",
                CubeListBuilder.create().texOffs(24, 34).addBox(-1.5F, -1.5F, -1.0F, 3.0F, 3.0F, 8.0F, d),
                PartPose.offsetAndRotation(0.0F, -1.0F, 7.0F, -0.7418F, 0.0F, 0.0F));

        root.addOrReplaceChild("left_hind_leg",
                CubeListBuilder.create().texOffs(12, 46).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 9.0F, 3.0F, d),
                PartPose.offset(2.4F, 16.0F, 5.4F));
        root.addOrReplaceChild("right_hind_leg",
                CubeListBuilder.create().texOffs(0, 46).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 9.0F, 3.0F, d),
                PartPose.offset(-2.4F, 16.0F, 5.4F));
        root.addOrReplaceChild("left_front_leg",
                CubeListBuilder.create().texOffs(12, 34).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 9.0F, 3.0F, d),
                PartPose.offset(2.4F, 16.0F, -5.4F));
        root.addOrReplaceChild("right_front_leg",
                CubeListBuilder.create().texOffs(0, 34).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 9.0F, 3.0F, d),
                PartPose.offset(-2.4F, 16.0F, -5.4F));

        PartDefinition headParts = root.addOrReplaceChild("head_parts",
                CubeListBuilder.create().texOffs(30, 0).addBox(-2.0F, -6.0F, -2.0F, 4.0F, 8.0F, 4.0F, d),
                PartPose.offsetAndRotation(0.0F, 10.0F, -6.0F, 0.6109F, 0.0F, 0.0F));
        PartDefinition head = headParts.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(0, 0).addBox(-3.0F, -3.9484F, -6.705F, 6.0F, 4.0F, 9.0F, d),
                PartPose.offset(0.0F, -6.0516F, -0.2951F));
        head.addOrReplaceChild("left_ear",
                CubeListBuilder.create().texOffs(0, 4).addBox(-1.0F, -2.5F, -0.8F, 2.0F, 3.0F, 1.0F, d),
                PartPose.offsetAndRotation(2.0F, -4.2484F, 1.9451F, 0.0F, 0.0F, 0.2618F));
        head.addOrReplaceChild("right_ear",
                CubeListBuilder.create().texOffs(0, 0).addBox(-1.0F, -2.5F, -0.5F, 2.0F, 3.0F, 1.0F, d),
                PartPose.offsetAndRotation(-2.0F, -4.2484F, 1.645F, 0.0F, 0.0F, -0.2618F));

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    protected Iterable<ModelPart> headParts() {
        return ImmutableList.of(this.headParts);
    }

    @Override
    protected Iterable<ModelPart> bodyParts() {
        return ImmutableList.of(this.body, this.leftFrontLeg, this.rightFrontLeg,
                this.leftHindLeg, this.rightHindLeg);
    }

    @Override
    public void prepareMobModel(T horse, float limbSwing, float limbSwingAmount, float partialTick) {
        super.prepareMobModel(horse, limbSwing, limbSwingAmount, partialTick);
        // 26.x equine setupAnim offsets relative to the base pose, so reset the animated parts.
        this.body.resetPose();
        this.headParts.resetPose();
        this.tail.resetPose();
        this.leftFrontLeg.resetPose();
        this.rightFrontLeg.resetPose();
        this.leftHindLeg.resetPose();
        this.rightHindLeg.resetPose();

        float pos = limbSwing * 3.0F; // babies scurry 3x (not age-scaled by the 1.20.1 entity)
        float speed = limbSwingAmount;

        float bodyRot = Mth.rotLerp(partialTick, horse.yBodyRotO, horse.yBodyRot);
        float headRot = Mth.rotLerp(partialTick, horse.yHeadRotO, horse.yHeadRot);
        float pitchDeg = Mth.lerp(partialTick, horse.xRotO, horse.getXRot());
        float headYaw = Mth.clamp(headRot - bodyRot, -20.0F, 20.0F);
        float headPitch = pitchDeg * DEG;
        if (speed > 0.2F) {
            headPitch += Mth.cos(pos * 0.8F) * 0.15F * speed;
        }

        float eat = horse.getEatAnim(partialTick);
        float stand = horse.getStandAnim(partialTick);
        float notStand = 1.0F - stand;
        float feed = horse.getMouthAnim(partialTick);
        boolean animTail = horse.tailCounter != 0;
        float age = (float) horse.tickCount + partialTick;

        float yawRad = headYaw * DEG;
        float waterSpeed = horse.isInWater() ? 0.2F : 1.0F;
        float cosA = Mth.cos(waterSpeed * pos * 0.6662F + PI);
        float legSwing = cosA * 0.8F * speed;

        float f14 = (1.0F - Math.max(stand, eat))
                * (0.5235988F + headPitch + feed * (Mth.sin(age) * 0.05F));
        this.headParts.xRot = stand * (0.2617994F + headPitch)
                + eat * (2.1816616F + Mth.sin(age) * 0.05F) + f14;
        this.headParts.yRot = stand * yawRad + (1.0F - Math.max(stand, eat)) * yawRad;

        // animateHeadPartsPlacement (baby horse hook)
        this.headParts.y += Mth.lerp(eat, Mth.lerp(stand, 0.0F, -2.0F), 2.0F);
        this.headParts.z = Mth.lerp(eat, this.headParts.z, -4.0F);

        this.body.xRot = stand * (-PI / 4.0F) + notStand * this.body.xRot;

        // front legs lift while rearing (baby horse: yOffset 4, zOffset 0)
        this.leftFrontLeg.y -= 4.0F * stand;
        this.leftFrontLeg.z += 0.0F * stand;
        this.rightFrontLeg.y = this.leftFrontLeg.y;
        this.rightFrontLeg.z = this.leftFrontLeg.z;

        float standAngle = 0.2617994F * stand;
        float frontStandCos = Mth.cos(age * 0.6F + PI);
        float xRotOff = -1.0471976F;
        this.leftHindLeg.xRot = standAngle - cosA * 0.5F * speed * notStand;
        this.rightHindLeg.xRot = standAngle + cosA * 0.5F * speed * notStand;
        this.leftFrontLeg.xRot = (xRotOff + frontStandCos) * stand + legSwing * notStand;
        this.rightFrontLeg.xRot = (xRotOff - frontStandCos) * stand - legSwing * notStand;

        // tail (baby horse: tailXRotOffset -90deg); ageScale neutralized to 1.0
        this.tail.xRot = -1.5707964F + 0.5235988F + speed * 0.75F;
        this.tail.y += speed;
        this.tail.z += speed * 2.0F;
        this.tail.yRot = animTail ? Mth.cos(age * 0.7F) : 0.0F;
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        // All animation is done in prepareMobModel (it has the partial tick the getters need).
    }
}
