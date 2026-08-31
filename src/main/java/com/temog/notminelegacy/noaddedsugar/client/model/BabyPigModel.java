package com.temog.notminelegacy.noaddedsugar.client.model;

import net.minecraft.client.model.QuadrupedModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Backport of the new vanilla baby pig model — a bespoke, chibi-proportioned 32x32
 * mesh (oversized head, short stubby body, 2-tall legs), <em>not</em> the adult model
 * scaled down. Geometry is reproduced verbatim from the modern {@code BabyPigModel}
 * (decompiled cube list); see {@code reference/no_added_sugar_analysis/new_vanilla_pig.md}.
 *
 * <p>The part names match {@link QuadrupedModel}'s expected names so the inherited
 * walk/head animation in {@link QuadrupedModel#setupAnim} works unchanged.
 *
 * <p>Because the mesh is already baby-proportioned, the {@code AgeableListModel}
 * baby transform must <em>not</em> fire (it would double-shrink the model). The super
 * constructor is therefore given zero head/body offsets and a body scale of 1.0, which
 * makes the {@code young == true} render path a 1:1 no-op.
 */
@OnlyIn(Dist.CLIENT)
public class BabyPigModel<T extends Entity> extends QuadrupedModel<T> {

    public BabyPigModel(ModelPart root) {
        // scaleHead=false, babyYHeadOffset=0, babyZHeadOffset=0, babyHeadScale=1, babyBodyScale=1, bodyYOffset=0
        // -> the inherited "young" branch scales by 1.0 and translates by 0, i.e. renders at 1:1.
        super(root, false, 0.0F, 0.0F, 1.0F, 1.0F, 0);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-3.5F, -3.0F, -4.5F, 7.0F, 6.0F, 9.0F),
                PartPose.offset(0.0F, 19.0F, 0.5F));

        root.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(0, 15)
                        .addBox(-3.5F, -5.0F, -5.0F, 7.0F, 6.0F, 6.0F, new CubeDeformation(0.025F))
                        .texOffs(6, 27)
                        .addBox(-1.5F, -1.975F, -6.0F, 3.0F, 2.0F, 1.0F, new CubeDeformation(0.015F)),
                PartPose.offset(0.0F, 19.0F, -2.0F));

        root.addOrReplaceChild("left_front_leg",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.0F, 2.0F),
                PartPose.offset(2.5F, 22.0F, -3.0F));

        root.addOrReplaceChild("right_front_leg",
                CubeListBuilder.create()
                        .texOffs(23, 0)
                        .addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.0F, 2.0F),
                PartPose.offset(-2.5F, 22.0F, -3.0F));

        root.addOrReplaceChild("left_hind_leg",
                CubeListBuilder.create()
                        .texOffs(0, 4)
                        .addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.0F, 2.0F),
                PartPose.offset(2.5F, 22.0F, 4.0F));

        root.addOrReplaceChild("right_hind_leg",
                CubeListBuilder.create()
                        .texOffs(23, 4)
                        .addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.0F, 2.0F),
                PartPose.offset(-2.5F, 22.0F, 4.0F));

        return LayerDefinition.create(mesh, 32, 32);
    }

    /**
     * Baby pigs animate their legs ~3x faster than adults. The new vanilla version does this by
     * scaling the walk-animation position by 3 ({@code WalkAnimationState.update(pos, 0.4F, 3.0F)});
     * since this model is only ever used for baby pigs, tripling {@code limbSwing} here is the
     * equivalent — the quadruped leg swing is {@code cos(limbSwing * 0.6662)}, so a 3x limbSwing is a
     * 3x cadence. Head look (netHeadYaw/headPitch) and the swing amplitude (limbSwingAmount) are
     * untouched, matching vanilla.
     */
    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        super.setupAnim(entity, limbSwing * 3.0F, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
    }
}
