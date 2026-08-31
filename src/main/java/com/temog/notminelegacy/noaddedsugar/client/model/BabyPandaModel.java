package com.temog.notminelegacy.noaddedsugar.client.model;

import net.minecraft.client.model.ModelUtils;
import net.minecraft.client.model.QuadrupedModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.animal.Panda;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Backport of the new vanilla baby panda (cub) model — a bespoke, chibi-proportioned 64x64 mesh,
 * <em>not</em> the 1.20.1 adult model young-scaled. Geometry from the modern {@code BabyPandaModel};
 * see the analysis notes. One shared baby model for every gene variant (texture differs only).
 *
 * <p>Extends {@link QuadrupedModel} directly (the 1.20.1 {@code PandaModel} ctor bakes adult
 * young-scaling); the super constructor neutralizes young-scaling since the mesh is already cub-sized.
 *
 * <p>{@code setupAnim} reproduces the panda animation (unhappy head-shake, the iconic baby sneeze,
 * the sit pose with eating/scared variants, and lie-on-back), matching 26.x {@code PandaModel} but
 * with the baby-tuned {@code animateSitting} constants. The barrel-roll is driven by
 * {@code PandaRenderer.setupRotations} (already baby-aware) and is suppressed in the model for babies,
 * exactly like vanilla. Because the baby sit pose offsets parts by position (not just rotation), the
 * animated parts are reset to their baked pose each frame so the lerps stay stable. Babies scurry 3x.
 *
 * <p>Baby pandas have no dedicated sounds (panda sounds are gene-based, not age-based), so this is a
 * model + texture backport only.
 */
@OnlyIn(Dist.CLIENT)
public class BabyPandaModel<T extends Panda> extends QuadrupedModel<T> {

    private static final float PI = (float) Math.PI;

    private float sitAmount;
    private float lieOnBackAmount;

    public BabyPandaModel(ModelPart root) {
        // scaleHead=false, babyYHeadOffset=0, babyZHeadOffset=0, babyHeadScale=1, babyBodyScale=1, bodyYOffset=0
        super(root, false, 0.0F, 0.0F, 1.0F, 1.0F, 0);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        root.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(0, 11).addBox(-4.5F, -3.5F, -5.5F, 9.0F, 7.0F, 11.0F),
                PartPose.offset(0.0F, 18.5F, 2.5F));
        root.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-3.5F, -3.0F, -5.0F, 7.0F, 6.0F, 5.0F)
                        .texOffs(24, 6).addBox(-2.0F, 1.0F, -6.0F, 4.0F, 2.0F, 1.0F)
                        .texOffs(24, 0).addBox(-4.5F, -4.0F, -3.5F, 3.0F, 3.0F, 1.0F)
                        .texOffs(33, 0).addBox(1.5F, -4.0F, -3.5F, 3.0F, 3.0F, 1.0F),
                PartPose.offset(0.0F, 19.0F, -3.0F));

        root.addOrReplaceChild("right_hind_leg",
                CubeListBuilder.create().texOffs(0, 34).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 2.0F, 3.0F),
                PartPose.offset(-3.0F, 22.0F, 6.5F));
        root.addOrReplaceChild("left_hind_leg",
                CubeListBuilder.create().texOffs(12, 34).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 2.0F, 3.0F),
                PartPose.offset(3.0F, 22.0F, 6.5F));
        root.addOrReplaceChild("right_front_leg",
                CubeListBuilder.create().texOffs(0, 29).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 2.0F, 3.0F),
                PartPose.offset(-3.0F, 22.0F, -1.5F));
        root.addOrReplaceChild("left_front_leg",
                CubeListBuilder.create().texOffs(12, 29).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 2.0F, 3.0F),
                PartPose.offset(3.0F, 22.0F, -1.5F));

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void prepareMobModel(T panda, float limbSwing, float limbSwingAmount, float partialTick) {
        super.prepareMobModel(panda, limbSwing, limbSwingAmount, partialTick);
        this.sitAmount = panda.getSitAmount(partialTick);
        this.lieOnBackAmount = panda.getLieOnBackAmount(partialTick);
        // Roll is driven by PandaRenderer.setupRotations for babies (rollAmount forced 0 in the model).
    }

    @Override
    public void setupAnim(T panda, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        // The baby sit pose offsets parts by position, so reset to the baked pose before re-deriving.
        this.head.resetPose();
        this.body.resetPose();
        this.rightFrontLeg.resetPose();
        this.leftFrontLeg.resetPose();
        this.rightHindLeg.resetPose();
        this.leftHindLeg.resetPose();

        super.setupAnim(panda, limbSwing * 3.0F, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);

        boolean unhappy = panda.getUnhappyCounter() > 0;
        boolean sneezing = panda.isSneezing();
        int sneeze = panda.getSneezeCounter();
        boolean eating = panda.isEating();
        boolean scared = panda.isScared();

        if (unhappy) {
            this.head.yRot = 0.35F * Mth.sin(0.6F * ageInTicks);
            this.head.zRot = 0.35F * Mth.sin(0.6F * ageInTicks);
            this.rightFrontLeg.xRot = -0.75F * Mth.sin(0.3F * ageInTicks);
            this.leftFrontLeg.xRot = 0.75F * Mth.sin(0.3F * ageInTicks);
        } else {
            this.head.zRot = 0.0F;
        }

        if (sneezing) {
            if (sneeze < 15) {
                this.head.xRot = (-PI / 4.0F) * (float) sneeze / 14.0F;
            } else if (sneeze < 20) {
                float f = (float) ((sneeze - 15) / 5);
                this.head.xRot = (-PI / 4.0F) + (PI / 4.0F) * f;
            }
        }

        if (this.sitAmount > 0.0F) {
            // Baby sit pose (26.x BabyPandaModel.animateSitting): gentler tilt + position offsets.
            this.body.xRot = ModelUtils.rotlerpRad(this.body.xRot, 0.17453292F, this.sitAmount);
            this.body.z = Mth.lerp(this.sitAmount, this.body.z, -1.5F);
            this.head.z = Mth.lerp(this.sitAmount, this.head.z, -11.5F);
            this.head.y = Mth.lerp(this.sitAmount, this.head.y, 17.5F);
            this.rightFrontLeg.z = Mth.lerp(this.sitAmount, this.rightFrontLeg.z, -5.0F);
            this.leftFrontLeg.z = Mth.lerp(this.sitAmount, this.leftFrontLeg.z, -5.0F);
            this.rightHindLeg.z = Mth.lerp(this.sitAmount, this.rightHindLeg.z, 3.0F);
            this.leftHindLeg.z = Mth.lerp(this.sitAmount, this.leftHindLeg.z, 3.0F);
            this.rightFrontLeg.zRot = -0.27079642F;
            this.leftFrontLeg.zRot = 0.27079642F;
            this.rightHindLeg.zRot = 0.5707964F;
            this.leftHindLeg.zRot = -0.5707964F;
            if (eating) {
                this.head.xRot = (PI / 2.0F) + 0.2F * Mth.sin(ageInTicks * 0.6F);
                this.rightFrontLeg.xRot = -0.4F - 0.2F * Mth.sin(ageInTicks * 0.6F);
                this.leftFrontLeg.xRot = -0.4F - 0.2F * Mth.sin(ageInTicks * 0.6F);
            }
            if (scared) {
                this.head.xRot = 2.1707964F;
                this.rightFrontLeg.xRot = -0.9F;
                this.leftFrontLeg.xRot = -0.9F;
            }
        } else {
            this.rightHindLeg.zRot = 0.0F;
            this.leftHindLeg.zRot = 0.0F;
            this.rightFrontLeg.zRot = 0.0F;
            this.leftFrontLeg.zRot = 0.0F;
        }

        if (this.lieOnBackAmount > 0.0F) {
            this.rightHindLeg.xRot = -0.6F * Mth.sin(ageInTicks * 0.15F);
            this.leftHindLeg.xRot = 0.6F * Mth.sin(ageInTicks * 0.15F);
            this.rightFrontLeg.xRot = 0.3F * Mth.sin(ageInTicks * 0.25F);
            this.leftFrontLeg.xRot = -0.3F * Mth.sin(ageInTicks * 0.25F);
            this.head.xRot = ModelUtils.rotlerpRad(this.head.xRot, PI / 2.0F, this.lieOnBackAmount);
        }
    }
}
