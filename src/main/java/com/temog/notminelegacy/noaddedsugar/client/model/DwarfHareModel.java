package com.temog.notminelegacy.noaddedsugar.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.google.common.collect.ImmutableList;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Hare-styled model for Twilight Forest Dwarf Rabbit.
 *
 * Horizontal quadruped posture (-22.5° body lean). Atlas: 64×32.
 *
 *   torso           5×4×7   texOffs(0,0)    → (0,0)-(24,11)
 *   tail            2×2×2   texOffs(24,0)   → (24,0)-(32,4)
 *   right_ear       2×8×2   texOffs(32,0)   → (32,0)-(40,10)
 *   left_ear        2×8×2   texOffs(40,0)   → (40,0)-(48,10)
 *   head            4×4×4   texOffs(0,12)   → (0,12)-(16,20)
 *   snout           2×2×2   texOffs(16,12)  → (16,12)-(24,16)  pivot at snout-base
 *   right_front_leg 1×3×1   texOffs(24,12)  → (24,12)-(28,16)  thin pin (front)
 *   left_front_leg  1×3×1   texOffs(28,12)  → (28,12)-(32,16)
 *   right_hind_leg  2×4×2   texOffs(32,12)  → (32,12)-(40,18)  square haunch (back)
 *   left_hind_leg   2×4×2   texOffs(40,12)  → (40,12)-(48,18)
 *
 * Hind legs need texture repaint: they changed from 1×4×1 (old 4×5 UV region) to 2×4×2
 * (new 8×6 UV region) at the same texOffs anchors.
 */
@OnlyIn(Dist.CLIENT)
public class DwarfHareModel extends EntityModel<LivingEntity> {

    private final ModelPart body;
    private final ModelPart tail;
    private final ModelPart head;
    private final ModelPart snout;
    private final ModelPart rightEar;
    private final ModelPart leftEar;
    private final ModelPart rightFrontLeg;
    private final ModelPart leftFrontLeg;
    private final ModelPart rightHindLeg;
    private final ModelPart leftHindLeg;

    public DwarfHareModel(ModelPart root) {
        this.body = root.getChild("body");
        this.tail = this.body.getChild("tail");
        this.head = this.body.getChild("head");
        this.snout = this.head.getChild("snout");
        this.rightEar = this.head.getChild("right_ear");
        this.leftEar  = this.head.getChild("left_ear");
        ModelPart fl = this.body.getChild("frontlegs");
        this.rightFrontLeg = fl.getChild("right_front_leg");
        this.leftFrontLeg  = fl.getChild("left_front_leg");
        this.rightHindLeg = root.getChild("right_hind_leg");
        this.leftHindLeg  = root.getChild("left_hind_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, 23.0F, 3.0F, -0.3927F, 0.0F, 0.0F));

        body.addOrReplaceChild("torso",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-2.5F, -4.0F, -6.0F, 5.0F, 4.0F, 7.0F),
                PartPose.ZERO);

        // Pivot at body-local (0,-2,1): Z=1 is the adult torso's rear face (torso runs Z -6
        // to +1). Box from pivot-local Y=-2 to 0 keeps the bottom corner pinned to Z=1
        // regardless of xRot, so the gap always rotates inside the torso, not outward.
        body.addOrReplaceChild("tail",
                CubeListBuilder.create()
                        .texOffs(24, 0).addBox(-1.0F, -2.0F, 0.0F, 2.0F, 2.0F, 2.0F),
                PartPose.offset(0.0F, -2.0F, 1.0F));

        PartDefinition head = body.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(0, 12).addBox(-2.0F, -3.0F, -4.0F, 4.0F, 4.0F, 4.0F,
                                new CubeDeformation(0.1F)),
                PartPose.offsetAndRotation(0.0F, -3.5F, -6.0F, 0.3927F, 0.0F, 0.0F));

        // Snout pivot at (0,-0.5,-4) — snout-base centre — so twitch rotates the nose
        // tip around the face surface rather than the head origin. Box dims 2×2×2
        // unchanged; UV region (16,12)-(24,16) identical to before.
        head.addOrReplaceChild("snout",
                CubeListBuilder.create()
                        .texOffs(16, 12).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 2.0F, 2.0F),
                PartPose.offset(0.0F, -0.5F, -4.0F));

        head.addOrReplaceChild("right_ear",
                CubeListBuilder.create()
                        .texOffs(32, 0).addBox(0.0F, -8.0F, 0.0F, 2.0F, 8.0F, 2.0F),
                PartPose.offsetAndRotation(-2.0F, -3.0F, -0.5F, 0.0F, -0.20F, 0.0F));
        head.addOrReplaceChild("left_ear",
                CubeListBuilder.create()
                        .texOffs(40, 0).addBox(0.0F, -8.0F, 0.0F, 2.0F, 8.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -3.0F, -0.5F, 0.0F, 0.20F, 0.0F));

        // Front legs: thin 1×3×1 pin shape. Group Y=-1.5 seats pivots flush with belly.
        PartDefinition frontlegs = body.addOrReplaceChild("frontlegs",
                CubeListBuilder.create(),
                PartPose.offset(0.0F, -1.5F, -5.0F));
        frontlegs.addOrReplaceChild("right_front_leg",
                CubeListBuilder.create()
                        .texOffs(24, 12).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(-2.0F, 1.5F, 0.0F, 0.3927F, 0.0F, 0.0F));
        frontlegs.addOrReplaceChild("left_front_leg",
                CubeListBuilder.create()
                        .texOffs(28, 12).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F),
                PartPose.offsetAndRotation(2.0F, 1.5F, 0.0F, 0.3927F, 0.0F, 0.0F));

        // Hind legs: square 2×4×2 haunches — clearly distinct from the 1×3×1 front pins.
        // Pivot moved to ±2.0 (from ±2.5) and Z=4.0 (from 4.5): body rear reaches world
        // Z≈3.9, so the leg front face sits just inside the body rear, integrating visually.
        // Baked xRot=0.10 (nearly vertical) vs front legs' 0.39 — different posture angle.
        // UV: 2×4×2 occupies (32,12)-(40,18) and (40,12)-(48,18) — textures need repaint.
        root.addOrReplaceChild("right_hind_leg",
                CubeListBuilder.create()
                        .texOffs(32, 12).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F),
                PartPose.offsetAndRotation(-2.0F, 20.0F, 4.0F, 0.10F, 0.0F, 0.0F));
        root.addOrReplaceChild("left_hind_leg",
                CubeListBuilder.create()
                        .texOffs(40, 12).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F),
                PartPose.offsetAndRotation(2.0F, 20.0F, 4.0F, 0.10F, 0.0F, 0.0F));

        return LayerDefinition.create(mesh, 64, 32);
    }

    @Override
    public void setupAnim(LivingEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        this.head.xRot = 0.3927F + headPitch * Mth.DEG_TO_RAD;
        this.head.yRot = netHeadYaw * Mth.DEG_TO_RAD;

        float spd = limbSwingAmount;

        // ── Speed blend: walk ↔ hop ──────────────────────────────────────────
        float hopFactor  = Mth.clamp((spd - 0.05F) / 0.04F, 0.0F, 1.0F);
        float walkFactor = 1.0F - hopFactor;

        float walkSwing = Mth.sin(limbSwing * 0.9F) * spd * 2.0F;
        float rfWalk = 0.3927F - walkSwing;
        float lfWalk = 0.3927F + walkSwing;
        float rhWalk = 0.10F   + walkSwing;
        float lhWalk = 0.10F   - walkSwing;

        float sinP = Mth.sin(limbSwing * 1.4F);
        float hop  = Math.max(0.0F, sinP);
        float arc  = hop * hop;
        float frontDrive = hop > 0 ? hop : Math.max(-0.35F, sinP);
        float rfHop = 0.3927F - spd * 0.960F * frontDrive;
        float rhHop = 0.10F   + spd * 1.396F * hop;

        this.rightFrontLeg.xRot = walkFactor * rfWalk + hopFactor * rfHop;
        this.leftFrontLeg.xRot  = walkFactor * lfWalk + hopFactor * rfHop;
        this.rightHindLeg.xRot  = walkFactor * rhWalk + hopFactor * rhHop;
        this.leftHindLeg.xRot   = walkFactor * lhWalk + hopFactor * rhHop;

        float lift = hopFactor * spd * 3.0F * arc;
        this.body.y         = 23.0F - lift;
        this.rightHindLeg.y = 20.0F - lift;
        this.leftHindLeg.y  = 20.0F - lift;

        float earBack = hopFactor * spd * 0.45F * arc;
        this.rightEar.xRot = earBack;
        this.leftEar.xRot  = earBack;
        this.rightEar.yRot = this.head.yRot - 0.20F;
        this.leftEar.yRot  = this.head.yRot + 0.20F;

        // ── Tail ─────────────────────────────────────────────────────────────
        // Hop pop: cottontail flips sharply upward at the peak of each bound.
        // Idle wag: sporadic side-sway in random-length bursts via double-product gate.
        // Periods ~33t and ~70t → bursts occur when both are simultaneously positive.
        float tailHopPop = arc * spd * 1.0F;
        float tailWagGate = Math.max(0.0F,
                Mth.sin(ageInTicks * 0.19F) * Mth.cos(ageInTicks * 0.09F));
        // Positive xRot: points behind the pivot (+Z) rotate toward -Y (upward in model
        // space). At rest the cottontail tilts up; tailHopPop adds extra pop on each bound.
        // Negative xRot was wrong for both models — the gap opens outward, not inward.
        this.tail.xRot = 0.3F + tailHopPop;
        this.tail.yRot = tailWagGate * Mth.sin(ageInTicks * 0.43F) * 0.25F;

        // ── Snout ────────────────────────────────────────────────────────────
        // Gate: triple-product of incommensurable sines (periods ~27t, ~57t, ~90t).
        // Positive only when all three overlap — creates bursts of varying length
        // (float duration) with silent gaps between. Different periods from tail gate
        // so snout and tail don't activate simultaneously.
        float snoutGate = Math.max(0.0F,
                Mth.sin(ageInTicks * 0.23F)
                * Mth.cos(ageInTicks * 0.11F)
                * Mth.sin(ageInTicks * 0.07F));
        float snoutTwitch = Mth.sin(ageInTicks * 0.51F) * Mth.cos(ageInTicks * 1.23F);
        this.snout.xRot = 0.06F * snoutGate * snoutTwitch;
        this.snout.yRot = 0.04F * snoutGate * Mth.sin(ageInTicks * 0.83F);
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer consumer,
                               int packedLight, int packedOverlay,
                               float r, float g, float b, float a) {
        ImmutableList.of(this.body, this.rightHindLeg, this.leftHindLeg)
                .forEach(p -> p.render(poseStack, consumer, packedLight, packedOverlay, r, g, b, a));
    }
}
