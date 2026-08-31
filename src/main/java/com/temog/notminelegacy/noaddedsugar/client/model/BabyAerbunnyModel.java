package com.temog.notminelegacy.noaddedsugar.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.temog.notminelegacy.buildingbridges.compat.aether.AerbunnyAnimation;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Baby Aerbunny model — same part names as {@link
 * com.temog.notminelegacy.buildingbridges.compat.aether.BetterAerbunnyModel}
 * so {@link AerbunnyAnimation} keyframes drive both without changes.
 *
 * <p>Size target: similar visual scale to the NAS BabyRabbitModel (64×64 atlas).
 *
 * <p>Key differences from the adult:
 * <ul>
 *   <li>Torso 8×8×9 → 7×6×8 (~75–80 % of adult dimensions).</li>
 *   <li>Cloud 10×4×8 → 8×3×6 (noticeably smaller puff).</li>
 *   <li>Head stays 5×5×5 (identical to adult) — reads as chibi-large on the smaller body.</li>
 *   <li>Ears 2×5×1 unchanged — look big and floppy on the baby head.</li>
 *   <li>Front legs 2×4×2, haunches 2×1×5 (shorter).</li>
 * </ul>
 *
 * <p>UV atlas: own 64×64 layout (see Python generator
 * {@code tmp/aerbunny_baby_textures.py}).  UV regions do NOT overlap with the
 * adult atlas — the baby uses its own texture set under
 * {@code noaddedsugar:textures/entity/aerbunny/baby_*.png}.
 *
 * <p>UV layout summary:
 * <pre>
 *   torso      (7W,6H,8D) 30×14  texOffs(0,0)
 *   cloud      (8W,3H,6D) 28×9   texOffs(0,14)
 *   head       (5W,5H,5D) 20×10  texOffs(0,23)
 *   tail       (2W,2H,2D)  8×4   texOffs(0,33)
 *   right_ear  (2W,5H,1D)  6×6   texOffs(20,23)
 *   left_ear   (2W,5H,1D)  6×6   texOffs(28,23)
 *   r_front_leg(2W,4H,2D)  8×6   texOffs(20,29)
 *   l_front_leg(2W,4H,2D)  8×6   texOffs(28,29)
 *   r_haunch   (2W,1H,5D) 14×6   texOffs(0,37)
 *   l_haunch   (2W,1H,5D) 14×6   texOffs(15,37)
 * </pre>
 */
@OnlyIn(Dist.CLIENT)
public class BabyAerbunnyModel extends HierarchicalModel<LivingEntity> {

    private static final float DEG = Mth.PI / 180.0F;

    // Per-entity states: 0=hop, 1=idle, 2=air_puff — separate from adult model's map.
    private static final Map<Integer, AnimationState[]> ENTITY_STATES = new ConcurrentHashMap<>();

    private static volatile Method noaddedsugar$getPuffinessMethod;
    private static volatile Method noaddedsugar$getPuffSubtractMethod;

    private final ModelPart root;
    private final ModelPart head;

    private float puffiness;

    public BabyAerbunnyModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("body").getChild("head");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // Body pivot Y=23.5 (0.5 below adult's 23) to seat the shorter torso near ground.
        // Same -22.5° (−0.3927 rad) horizontal tilt as the adult.
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, 23.5F, 3.0F, -0.3927F, 0.0F, 0.0F));

        // Torso: 7×6×8 → texOffs(0,0) → 30×14 UV region
        body.addOrReplaceChild("torso",
                CubeListBuilder.create().texOffs(0, 0)
                        .addBox(-3.5F, -6.0F, -8.0F, 7.0F, 6.0F, 8.0F),
                PartPose.ZERO);

        // Cloud: 8×3×6 → texOffs(0,14) → 28×9 UV region
        // Offset Y=-7 puts cloud bottom 1 px into torso top (Y=23.5−6=17.5; cloud base at 16.5).
        body.addOrReplaceChild("cloud",
                CubeListBuilder.create().texOffs(0, 14)
                        .addBox(-4.0F, -1.5F, -3.0F, 8.0F, 3.0F, 6.0F),
                PartPose.offset(0.0F, -7.0F, -2.0F));

        // Tail: 2×2×2 → texOffs(0,33) → 8×4 UV region
        body.addOrReplaceChild("tail",
                CubeListBuilder.create().texOffs(0, 33)
                        .addBox(-1.0F, -1.0F, -1.0F, 2.0F, 2.0F, 2.0F),
                PartPose.offset(0.0F, -3.5F, 0.5F));

        // Head: 5×5×5 → texOffs(0,23) → 20×10 UV region
        // Same size as adult — intentionally large relative to the smaller torso (chibi).
        // Y=-5.5: torso top is 6 units up from pivot (23.5−6=17.5); head centre at 23.5−5.5=18.
        // Z=-7.0: torso front face is 8 units back from pivot; head sits just inside at −7.
        // Counter-rotation +22.5° (+0.3927 rad) cancels the body tilt so head faces forward.
        PartDefinition head = body.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(0, 23)
                        .addBox(-2.5F, -3.0F, -4.0F, 5.0F, 5.0F, 5.0F),
                PartPose.offsetAndRotation(0.0F, -5.5F, -7.0F, 0.3927F, 0.0F, 0.0F));

        // Ears: 2×5×1 → texOffs(20,23) / texOffs(28,23) → 6×6 each
        // Same geometry as adult, same rest-pose drooping (+30° forward).  They appear large
        // on the chibi head — this is intentional (floppy baby ears).
        head.addOrReplaceChild("right_ear",
                CubeListBuilder.create().texOffs(20, 23)
                        .addBox(-1.0F, -4.2929F, -0.1213F, 2.0F, 5.0F, 1.0F),
                PartPose.offsetAndRotation(-1.5F, -3.7071F, -0.8787F, 0.5236F, 0.0F, -0.1047F));

        head.addOrReplaceChild("left_ear",
                CubeListBuilder.create().texOffs(28, 23)
                        .addBox(-1.0F, -4.2929F, -0.1213F, 2.0F, 5.0F, 1.0F),
                PartPose.offsetAndRotation(1.5F, -3.7071F, -0.8787F, 0.5236F, 0.0F, 0.1047F));

        // Front legs: 2×4×2 → texOffs(20,29) / texOffs(28,29) → 8×6 each
        // Z offset scaled with shorter torso (−8 instead of adult's −9).
        PartDefinition frontlegs = body.addOrReplaceChild("frontlegs",
                CubeListBuilder.create(),
                PartPose.offset(0.0F, -1.2F, -5.6F));

        frontlegs.addOrReplaceChild("right_front_leg",
                CubeListBuilder.create().texOffs(20, 29)
                        .addBox(-1.0F, -1.0F, -1.0F, 2.0F, 4.0F, 2.0F),
                PartPose.offsetAndRotation(-2.0F, 1.9239F, 0.3827F, 0.3927F, 0.0F, 0.0F));

        frontlegs.addOrReplaceChild("left_front_leg",
                CubeListBuilder.create().texOffs(28, 29)
                        .addBox(-1.0F, -1.0F, -1.0F, 2.0F, 4.0F, 2.0F),
                PartPose.offsetAndRotation(2.0F, 1.9239F, 0.4827F, 0.3927F, 0.0F, 0.0F));

        // Backlegs: same root XZ as body, no rotation (world-space haunches).
        PartDefinition backlegs = root.addOrReplaceChild("backlegs",
                CubeListBuilder.create(),
                PartPose.offset(0.0F, 23.5F, 3.0F));

        PartDefinition rightHindLeg = backlegs.addOrReplaceChild("right_hind_leg",
                CubeListBuilder.create(),
                PartPose.offset(-2.5F, 0.5F, 0.0F));

        // Haunch: 2×1×5 → texOffs(0,37) → 14×6 UV region
        rightHindLeg.addOrReplaceChild("right_haunch",
                CubeListBuilder.create().texOffs(0, 37)
                        .addBox(-1.0F, 0.0F, -5.0F, 2.0F, 1.0F, 5.0F),
                PartPose.offsetAndRotation(0.0F, -0.5F, 0.0F, 0.0F, 0.3927F, 0.0F));

        PartDefinition leftHindLeg = backlegs.addOrReplaceChild("left_hind_leg",
                CubeListBuilder.create(),
                PartPose.offset(2.5F, 0.5F, 0.0F));

        // Haunch: 2×1×5 → texOffs(15,37) → 14×6 UV region
        leftHindLeg.addOrReplaceChild("left_haunch",
                CubeListBuilder.create().texOffs(15, 37)
                        .addBox(-1.0F, 0.0F, -5.0F, 2.0F, 1.0F, 5.0F),
                PartPose.offsetAndRotation(0.0F, -0.5F, 0.0F, 0.0F, -0.3927F, 0.0F));

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void prepareMobModel(LivingEntity entity, float limbSwing, float limbSwingAmount, float partialTick) {
        super.prepareMobModel(entity, limbSwing, limbSwingAmount, partialTick);
        this.puffiness = noaddedsugar$readPuffiness(entity, partialTick);
        AnimationState[] s = entityStates(entity);
        s[0].animateWhen(limbSwingAmount > 0.01F, entity.tickCount);
        s[1].animateWhen(limbSwingAmount <= 0.01F, entity.tickCount);
        s[2].animateWhen(this.puffiness > 0.1F, entity.tickCount);
    }

    @Override
    public void setupAnim(LivingEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        this.root().getAllParts().forEach(ModelPart::resetPose);
        AnimationState[] s = entityStates(entity);
        // 1.2× speed multiplier gives babies a slightly snappier hop cadence.
        this.animate(s[0], AerbunnyAnimation.HOP,            ageInTicks, 1.2F);
        this.animate(s[1], AerbunnyAnimation.IDLE_HEAD_TILT, ageInTicks, 1.0F);
        this.animate(s[2], AerbunnyAnimation.AIR_PUFF,       ageInTicks, 1.0F);
        this.head.xRot += headPitch  * DEG;
        this.head.yRot += netHeadYaw * DEG;
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer consumer,
                               int packedLight, int packedOverlay,
                               float r, float g, float b, float a) {
        poseStack.pushPose();
        // Correction formula: T = G - S × Y_feet, where G ≈ 1.336 (calibrated from the
        // working S=1.2, T=-0.5 pair) and Y_feet ≈ 1.53 blocks (haunch bottom depth).
        // For S=1.35: T = 1.336 - 1.35×1.53 ≈ -0.73.
        poseStack.translate(0.0D, -0.73D, 0.0D);
        poseStack.scale(1.35F, 1.35F, 1.35F);
        this.root().render(poseStack, consumer, packedLight, packedOverlay, r, g, b, a);
        poseStack.popPose();
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    // -------------------------------------------------------------------------

    private static AnimationState[] entityStates(LivingEntity entity) {
        return ENTITY_STATES.computeIfAbsent(entity.getId(), id ->
                new AnimationState[]{new AnimationState(), new AnimationState(), new AnimationState()});
    }

    private static float noaddedsugar$readPuffiness(LivingEntity entity, float partialTick) {
        try {
            if (noaddedsugar$getPuffinessMethod == null) {
                Method m = entity.getClass().getMethod("getPuffiness");
                m.setAccessible(true);
                noaddedsugar$getPuffinessMethod = m;
            }
            if (noaddedsugar$getPuffSubtractMethod == null) {
                Method m = entity.getClass().getMethod("getPuffSubtract");
                m.setAccessible(true);
                noaddedsugar$getPuffSubtractMethod = m;
            }
            int rawPuff     = ((Number) noaddedsugar$getPuffinessMethod.invoke(entity)).intValue();
            int rawSubtract = ((Number) noaddedsugar$getPuffSubtractMethod.invoke(entity)).intValue();
            return Mth.lerp(partialTick, rawPuff, rawPuff - rawSubtract) / 20.0F;
        } catch (Exception e) {
            return 0.0F;
        }
    }
}
