package com.temog.notminelegacy.noaddedsugar.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.temog.notminelegacy.noaddedsugar.client.animation.RabbitAnimation;
import com.temog.notminelegacy.noaddedsugar.entity.IRabbitAnimations;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.world.entity.animal.Rabbit;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Adult rabbit model ported from the NeoForge 26.x AdultRabbitModel geometry.
 * Uses the modern hierarchical bone structure (body → head/ears/frontlegs, backlegs group)
 * with a 64×64 texture atlas. Animation drives the backlegs and frontlegs groups via
 * jump-completion, matching vanilla rabbit hop feel on the new skeleton.
 *
 * <p>Baby rabbits are handled by RabbitBabyModelMixin which swaps in {@link BabyRabbitModel}
 * (26.x chibi geometry, 32×32 atlas) before this renderer runs.
 */
@OnlyIn(Dist.CLIENT)
public class BetterRabbitModel<T extends Rabbit> extends HierarchicalModel<T> {

    private static final float DEG = (float) Math.PI / 180.0F;

    // index 0=very skinny, 1=lean, 2=average, 3=chubby (original), 4=very tubby
    private static final float[][] TORSO_SCALES = {
        {0.80F, 0.70F, 0.75F},
        {0.88F, 0.84F, 0.87F},
        {0.94F, 0.92F, 0.93F},
        {1.0F,  1.0F,  1.0F },
        {1.12F, 1.22F, 1.28F},
    };
    private static final float[] HOP_SPEEDS   = {1.55F, 1.38F, 1.29F, 1.2F, 0.82F};
    private static final float[] IDLE_SPEEDS  = {1.35F, 1.22F, 1.15F, 1.1F, 0.75F};
    private static final float[] CRAWL_SPEEDS = {1.4F,  1.2F,  1.0F,  0.9F, 0.7F };

    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart frontlegs;
    private final ModelPart backlegs;
    private final ModelPart torso;

    public BetterRabbitModel(ModelPart root) {
        this.root = root;
        ModelPart body = root.getChild("body");
        this.torso = body.getChild("torso");
        this.head = body.getChild("head");
        this.frontlegs = body.getChild("frontlegs");
        this.backlegs = root.getChild("backlegs");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, 23.0F, 4.0F, -0.3927F, 0.0F, 0.0F));

        body.addOrReplaceChild("torso",
                CubeListBuilder.create().texOffs(0, 0)
                        .addBox(-4.0F, -6.0F, -9.0F, 8.0F, 6.0F, 10.0F),
                PartPose.ZERO);

        body.addOrReplaceChild("tail",
                CubeListBuilder.create().texOffs(20, 16)
                        .addBox(-2.0F, -3.0084F, -1.0125F, 4.0F, 4.0F, 4.0F),
                PartPose.offset(0.0F, -4.9916F, 0.0125F));

        PartDefinition head = body.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(0, 16)
                        .addBox(-2.5F, -3.0F, -4.0F, 5.0F, 5.0F, 5.0F),
                PartPose.offsetAndRotation(0.0F, -5.2929F, -8.1213F, 0.3927F, 0.0F, 0.0F));

        head.addOrReplaceChild("left_ear",
                CubeListBuilder.create().texOffs(32, 0)
                        .addBox(-1.0F, -4.2929F, -0.1213F, 2.0F, 5.0F, 1.0F),
                PartPose.offset(1.5F, -3.7071F, -0.8787F));

        head.addOrReplaceChild("right_ear",
                CubeListBuilder.create().texOffs(26, 0)
                        .addBox(-1.0F, -4.2929F, -0.1213F, 2.0F, 5.0F, 1.0F),
                PartPose.offset(-1.5F, -3.7071F, -0.8787F));

        PartDefinition frontlegs = body.addOrReplaceChild("frontlegs",
                CubeListBuilder.create(),
                PartPose.offset(0.0F, -1.5349F, -6.3108F));

        frontlegs.addOrReplaceChild("right_front_leg",
                CubeListBuilder.create().texOffs(36, 18)
                        .addBox(-0.9F, -1.0F, -0.9F, 2.0F, 4.0F, 2.0F),
                PartPose.offsetAndRotation(-2.0F, 1.9239F, 0.3827F, 0.3927F, 0.0F, 0.0F));

        frontlegs.addOrReplaceChild("left_front_leg",
                CubeListBuilder.create().texOffs(44, 18)
                        .addBox(-1.0F, -1.0F, -1.0F, 2.0F, 4.0F, 2.0F),
                PartPose.offsetAndRotation(2.0F, 1.9239F, 0.4827F, 0.3927F, 0.0F, 0.0F));

        PartDefinition backlegs = root.addOrReplaceChild("backlegs",
                CubeListBuilder.create(),
                PartPose.offset(0.0F, 23.0F, 4.0F));

        PartDefinition rightHindLeg = backlegs.addOrReplaceChild("right_hind_leg",
                CubeListBuilder.create(),
                PartPose.offset(-3.0F, 0.5F, 0.0F));

        rightHindLeg.addOrReplaceChild("right_haunch",
                CubeListBuilder.create().texOffs(20, 24)
                        .addBox(-1.0F, 0.0F, -5.0F, 2.0F, 1.0F, 6.0F),
                PartPose.offsetAndRotation(0.0F, -0.5F, 0.0F, 0.0F, 0.3927F, 0.0F));

        PartDefinition leftHindLeg = backlegs.addOrReplaceChild("left_hind_leg",
                CubeListBuilder.create(),
                PartPose.offset(3.0F, 0.5F, 0.0F));

        leftHindLeg.addOrReplaceChild("left_haunch",
                CubeListBuilder.create().texOffs(36, 24)
                        .addBox(-1.0F, 0.0F, -5.0F, 2.0F, 1.0F, 6.0F),
                PartPose.offsetAndRotation(0.0F, -0.5F, 0.0F, 0.0F, -0.3927F, 0.0F));

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer consumer, int packedLight, int packedOverlay,
                               float r, float g, float b, float a) {
        // Baby rabbits are handled by RabbitBabyModelMixin — this model is adults only.
        this.root().render(poseStack, consumer, packedLight, packedOverlay, r, g, b, a);
    }

    @Override
    public void setupAnim(T rabbit, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        this.root().getAllParts().forEach(ModelPart::resetPose);
        int weight = ((rabbit.getUUID().hashCode() & 0x7FFFFFFF) % 5) + 1;
        float[] ts = TORSO_SCALES[weight - 1];
        this.torso.xScale = ts[0];
        this.torso.yScale = ts[1];
        this.torso.zScale = ts[2];
        // Weight 1 (skinniest): torso shrinks, head floats — pull head down/back to close gap.
        // Weight 5 (tubbiest): torso grows up and forward into head — push head away to stay flush.
        if (weight == 1 || weight == 5) {
            this.head.y += (1.0F - ts[1]) * 6.0F;
            this.head.z += (1.0F - ts[2]) * 9.0F;
        }
        IRabbitAnimations anim = (IRabbitAnimations) rabbit;
        this.animate(anim.noAddedSugar$getCrawlAnimationState(), RabbitAnimation.CRAWL, ageInTicks, CRAWL_SPEEDS[weight - 1]);
        this.animate(anim.noAddedSugar$getHopAnimationState(), RabbitAnimation.HOP, ageInTicks, HOP_SPEEDS[weight - 1]);
        this.animate(anim.noAddedSugar$getIdleHeadTiltAnimationState(), RabbitAnimation.IDLE_HEAD_TILT, ageInTicks, IDLE_SPEEDS[weight - 1]);
        this.head.xRot += headPitch * DEG;
        this.head.yRot += netHeadYaw * DEG;
    }

    @Override
    public void prepareMobModel(T rabbit, float limbSwing, float limbSwingAmount, float partialTick) {
        super.prepareMobModel(rabbit, limbSwing, limbSwingAmount, partialTick);
    }

    @Override
    public ModelPart root() {
        return this.root;
    }
}
