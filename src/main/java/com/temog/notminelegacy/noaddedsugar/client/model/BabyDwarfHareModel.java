package com.temog.notminelegacy.noaddedsugar.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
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
 * Leveret model — Twilight Forest DwarfRabbit kit.
 *
 * Flat crouching posture (body xRot=0), ears upright and stubby (2×5×2, baked xRot=0).
 * Rendered at 0.5× scale; Y-translate +1.5 (scaled space) keeps ground at world Y=0.
 *
 * UV atlas: 64×32
 *   torso           5×4×6   texOffs(0,0)
 *   tail            2×2×1   texOffs(22,0)
 *   right_ear       2×5×2   texOffs(28,0)
 *   left_ear        2×5×2   texOffs(36,0)
 *   head            4×3×4   texOffs(0,12)
 *   snout           3×2×2   texOffs(16,12)
 *   right_front_leg 1×2×1   texOffs(26,12)  → (26,12)-(30,15)
 *   left_front_leg  1×2×1   texOffs(30,12)  → (30,12)-(34,15)
 *   right_hind_leg  1×2×1   texOffs(34,12)  → (34,12)-(38,15)  same profile as front
 *   left_hind_leg   1×2×1   texOffs(38,12)  → (38,12)-(42,15)
 *
 * Hind leg UV updated: was 2×2×2 at (34,12)/(42,12) — now 1×2×1 at (34,12)/(38,12).
 * The baby hind legs match the front leg proportions; distinction comes from position
 * (rear of body, behind tail) rather than size.
 */
@OnlyIn(Dist.CLIENT)
public class BabyDwarfHareModel extends EntityModel<LivingEntity> {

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

    public BabyDwarfHareModel(ModelPart root) {
        this.body          = root.getChild("body");
        this.tail          = this.body.getChild("tail");
        this.head          = this.body.getChild("head");
        this.snout         = this.head.getChild("snout");
        this.rightEar      = this.head.getChild("right_ear");
        this.leftEar       = this.head.getChild("left_ear");
        ModelPart fl       = this.body.getChild("frontlegs");
        this.rightFrontLeg = fl.getChild("right_front_leg");
        this.leftFrontLeg  = fl.getChild("left_front_leg");
        this.rightHindLeg  = this.body.getChild("right_hind_leg");
        this.leftHindLeg   = this.body.getChild("left_hind_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create(),
                PartPose.offset(0.0F, 22.0F, 0.0F));

        body.addOrReplaceChild("torso",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-2.5F, -4.0F, -6.0F, 5.0F, 4.0F, 6.0F),
                PartPose.ZERO);

        // Pivot at body-local (0,-2,0) = upper-mid of torso rear face.
        // Box from pivot-local Y=-2 to 0 so the bottom corner stays pinned at Z=0
        // (rear face) regardless of xRot — gap always rotates inside the torso.
        body.addOrReplaceChild("tail",
                CubeListBuilder.create()
                        .texOffs(22, 0).addBox(-1.0F, -2.0F, 0.0F, 2.0F, 2.0F, 1.0F),
                PartPose.offset(0.0F, -2.0F, 0.0F));

        PartDefinition head = body.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(0, 12).addBox(-2.0F, -3.0F, -4.0F, 4.0F, 3.0F, 4.0F,
                                new CubeDeformation(0.1F)),
                PartPose.offset(0.0F, -2.5F, -6.0F));

        head.addOrReplaceChild("snout",
                CubeListBuilder.create()
                        .texOffs(16, 12).addBox(-1.5F, -1.0F, -0.5F, 3.0F, 2.0F, 2.0F),
                PartPose.offset(0.0F, -0.5F, -4.0F));

        // Ears: 2×5×2 upright nubs (baked xRot=0). Lean back gently during each hop.
        head.addOrReplaceChild("right_ear",
                CubeListBuilder.create()
                        .texOffs(28, 0).addBox(0.0F, -5.0F, 0.0F, 2.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(-2.0F, -3.0F, -0.5F, 0.0F, -0.10F, 0.0F));
        head.addOrReplaceChild("left_ear",
                CubeListBuilder.create()
                        .texOffs(36, 0).addBox(0.0F, -5.0F, 0.0F, 2.0F, 5.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, -3.0F, -0.5F, 0.0F, 0.10F, 0.0F));

        // Front legs: 1×2×1, tucked forward under belly (baked xRot=0.7 ≈ 40°).
        PartDefinition frontlegs = body.addOrReplaceChild("frontlegs",
                CubeListBuilder.create(),
                PartPose.offset(0.0F, -0.5F, -5.0F));
        frontlegs.addOrReplaceChild("right_front_leg",
                CubeListBuilder.create()
                        .texOffs(26, 12).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(-2.0F, 0.5F, 0.0F, 0.7F, 0.0F, 0.0F));
        frontlegs.addOrReplaceChild("left_front_leg",
                CubeListBuilder.create()
                        .texOffs(30, 12).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(2.0F, 0.5F, 0.0F, 0.7F, 0.0F, 0.0F));

        // Hind legs: body children at the rear-bottom corners (body-local Y=0 = torso
        // underside, Z=0 = torso rear face).  Being children of body means they lift
        // with the body during the hop bounce — no separate Y sync needed in setupAnim.
        // X=±2.0 places them at the torso's outer sides so they visually grow from the
        // body corners. Baked xRot=0.15F gives a gentle backward lean at rest.
        body.addOrReplaceChild("right_hind_leg",
                CubeListBuilder.create()
                        .texOffs(34, 12).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(-2.0F, 0.0F, 0.0F, 0.15F, 0.0F, 0.0F));
        body.addOrReplaceChild("left_hind_leg",
                CubeListBuilder.create()
                        .texOffs(38, 12).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F),
                PartPose.offsetAndRotation(2.0F, 0.0F, 0.0F, 0.15F, 0.0F, 0.0F));

        return LayerDefinition.create(mesh, 64, 32);
    }

    @Override
    public void setupAnim(LivingEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        this.head.xRot = headPitch * Mth.DEG_TO_RAD;
        this.head.yRot = netHeadYaw * Mth.DEG_TO_RAD;

        float spd = limbSwingAmount;
        // Normalize to a 0-1 movement factor so animation amplitude is decoupled from
        // the baby's halved movement speed. Without this, spd≈0.15 × 0.5-scale makes
        // every limb movement sub-pixel and invisible.
        float moving = Mth.clamp(spd * 5.0F, 0.0F, 1.0F);

        float sinP = Mth.sin(limbSwing * 1.8F);
        float hop  = Math.max(0.0F, sinP);
        float arc  = hop * hop;

        // Body bounce — hind legs ride with it automatically (they are body children).
        this.body.y = 22.0F - moving * 4.0F * arc;

        // Front legs: reach forward at hop peak.  Amplitude 1.2F gives ~1px visible tip
        // swing at 0.5× scale, which reads clearly as movement.
        float frontDrive = hop > 0 ? hop : Math.max(-0.3F, sinP);
        this.rightFrontLeg.xRot = 0.5F - moving * 1.2F * frontDrive;
        this.leftFrontLeg.xRot  = 0.5F - moving * 1.2F * frontDrive;

        // Hind legs: kick backward (positive xRot in flat-body space = tip toward +Z = rear).
        // Starts from baked 0.15F; 1.2F amplitude makes the kick clearly visible.
        this.rightHindLeg.xRot = 0.15F + moving * 1.2F * hop;
        this.leftHindLeg.xRot  = 0.15F + moving * 1.2F * hop;

        // Ears lean back at hop peak; idle flick fades out when moving.
        float earBack   = arc * moving * 0.4F;
        float idleFlick = (1.0F - moving) * Mth.sin(ageInTicks * 0.07F) * 0.12F;
        this.rightEar.xRot = earBack - idleFlick;
        this.leftEar.xRot  = earBack + idleFlick * 0.6F;
        this.rightEar.yRot = this.head.yRot - 0.10F;
        this.leftEar.yRot  = this.head.yRot + 0.10F;

        // Tail: positive xRot tilts the cottontail upward (gap rotates INSIDE the body,
        // invisible). The adult uses negative xRot compensated by body lean; the baby's
        // flat body requires positive xRot to lift the tail in the same world direction.
        float tailHopPop  = arc * moving * 0.4F;
        float tailWagGate = Math.max(0.0F,
                Mth.sin(ageInTicks * 0.21F) * Mth.cos(ageInTicks * 0.07F));
        this.tail.xRot = 0.3F + tailHopPop;
        this.tail.yRot = tailWagGate * Mth.sin(ageInTicks * 0.39F) * 0.25F;

        float snoutGate = Math.max(0.0F,
                Mth.sin(ageInTicks * 0.19F)
                * Mth.cos(ageInTicks * 0.13F)
                * Mth.sin(ageInTicks * 0.05F));
        float snoutTwitch = Mth.sin(ageInTicks * 0.49F) * Mth.cos(ageInTicks * 1.17F);
        this.snout.xRot = 0.07F * snoutGate * snoutTwitch;
        this.snout.yRot = 0.04F * snoutGate * Mth.sin(ageInTicks * 0.79F);
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer consumer,
                               int packedLight, int packedOverlay,
                               float r, float g, float b, float a) {
        poseStack.pushPose();
        poseStack.scale(0.5F, 0.5F, 0.5F);
        poseStack.translate(0.0F, 1.5F, 0.0F);
        // Hind legs are body children — rendering body renders the full hierarchy.
        this.body.render(poseStack, consumer, packedLight, packedOverlay, r, g, b, a);
        poseStack.popPose();
    }
}
