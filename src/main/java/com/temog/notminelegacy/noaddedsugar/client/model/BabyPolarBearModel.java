package com.temog.notminelegacy.noaddedsugar.client.model;

import net.minecraft.client.model.QuadrupedModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.world.entity.animal.PolarBear;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Backport of the new vanilla baby polar bear (cub) model — a bespoke, chibi-proportioned 64x64
 * mesh (round body, big head with stubby ears, short legs), <em>not</em> the 1.20.1 adult model
 * young-scaled. Geometry from the modern {@code BabyPolarBearModel}; see the analysis notes.
 *
 * <p>Extends {@link QuadrupedModel} directly (the 1.20.1 {@code PolarBearModel} ctor bakes adult
 * young-scaling and a rear-up "standing" animation). The cub never rears up (standing is an adult
 * combat behaviour, scale 0 for cubs), so only the standard quadruped walk + head tracking are
 * needed; the super constructor neutralizes young-scaling since the mesh is already cub-sized.
 *
 * <p>Baby polar bear SOUNDS are already vanilla in 1.20.1 ({@code PolarBear.getAmbientSound} returns
 * {@code POLAR_BEAR_AMBIENT_BABY}), so this is a model + texture backport only.
 */
@OnlyIn(Dist.CLIENT)
public class BabyPolarBearModel<T extends PolarBear> extends QuadrupedModel<T> {

    public BabyPolarBearModel(ModelPart root) {
        // scaleHead=false, babyYHeadOffset=0, babyZHeadOffset=0, babyHeadScale=1, babyBodyScale=1, bodyYOffset=0
        super(root, false, 0.0F, 0.0F, 1.0F, 1.0F, 0);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        root.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(0, 9).addBox(-4.0F, -3.5F, -6.0F, 8.0F, 7.0F, 12.0F),
                PartPose.offset(0.0F, 17.5F, 0.0F));
        root.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-3.0F, -2.625F, -4.25F, 6.0F, 5.0F, 4.0F)
                        .texOffs(20, 3).addBox(-2.0F, 0.375F, -6.25F, 4.0F, 2.0F, 2.0F)
                        .texOffs(20, 0).addBox(-4.0F, -3.625F, -2.75F, 2.0F, 2.0F, 1.0F)
                        .texOffs(26, 0).addBox(2.0F, -3.625F, -2.75F, 2.0F, 2.0F, 1.0F),
                PartPose.offset(0.0F, 18.625F, -5.75F));

        root.addOrReplaceChild("right_hind_leg",
                CubeListBuilder.create().texOffs(0, 34).addBox(-1.5F, -0.5F, -1.5F, 3.0F, 3.0F, 3.0F),
                PartPose.offset(-2.5F, 21.5F, 4.5F));
        root.addOrReplaceChild("left_hind_leg",
                CubeListBuilder.create().texOffs(12, 34).addBox(-1.5F, -0.5F, -1.5F, 3.0F, 3.0F, 3.0F),
                PartPose.offset(2.5F, 21.5F, 4.5F));
        root.addOrReplaceChild("right_front_leg",
                CubeListBuilder.create().texOffs(0, 28).addBox(-1.5F, -0.5F, -1.5F, 3.0F, 3.0F, 3.0F),
                PartPose.offset(-2.5F, 21.5F, -4.5F));
        root.addOrReplaceChild("left_front_leg",
                CubeListBuilder.create().texOffs(12, 28).addBox(-1.5F, -0.5F, -1.5F, 3.0F, 3.0F, 3.0F),
                PartPose.offset(2.5F, 21.5F, -4.5F));

        return LayerDefinition.create(mesh, 64, 64);
    }

    /** Standard quadruped walk + head, with the new-vanilla 3x baby leg-swing (see {@code BabyPigModel}). */
    @Override
    public void setupAnim(T cub, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        super.setupAnim(cub, limbSwing * 3.0F, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
    }
}
