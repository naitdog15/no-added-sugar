package com.temog.notminelegacy.noaddedsugar.client.model;

import net.minecraft.client.model.QuadrupedModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Backport of the new vanilla baby cow model — a bespoke, chibi-proportioned 64x64 mesh (oversized
 * head, tiny horns, no udder, short legs), <em>not</em> the adult model scaled down. Geometry is
 * reproduced verbatim from the modern {@code BabyCowModel} (decompiled cube list); see
 * {@code reference/no_added_sugar_analysis/new_vanilla_cow.md}.
 *
 * <p>One shared baby model is used for every cow variant (temperate/warm/cold) — they differ by
 * texture only — so this single model covers all of them.
 *
 * <p>Like {@code BabyPigModel}: the mesh is already baby-proportioned, so the {@code AgeableListModel}
 * young transform must not fire (it would double-shrink). The super constructor gets zero head/body
 * offsets and a body scale of 1.0, making the {@code young == true} render path a 1:1 no-op. Part names
 * match {@link QuadrupedModel} so the inherited walk/head animation works unchanged.
 */
@OnlyIn(Dist.CLIENT)
public class BabyCowModel<T extends Entity> extends QuadrupedModel<T> {

    public BabyCowModel(ModelPart root) {
        // scaleHead=false, babyYHeadOffset=0, babyZHeadOffset=0, babyHeadScale=1, babyBodyScale=1, bodyYOffset=0
        super(root, false, 0.0F, 0.0F, 1.0F, 1.0F, 0);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        root.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(0, 18).addBox(-3.0F, -4.569F, -4.8333F, 6.0F, 6.0F, 5.0F)   // skull
                        .texOffs(8, 29).addBox(3.0F, -5.569F, -3.8333F, 1.0F, 2.0F, 1.0F)     // left horn
                        .mirror()
                        .texOffs(4, 29).addBox(-4.0F, -5.569F, -3.8333F, 1.0F, 2.0F, 1.0F)    // right horn (mirrored)
                        .mirror(false)
                        .texOffs(12, 29).addBox(-2.0F, -1.569F, -5.8333F, 4.0F, 3.0F, 1.0F),  // snout
                PartPose.offset(0.0F, 13.569F, -5.1667F));

        root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-7.0F, -7.0F, -1.0F, 8.0F, 6.0F, 12.0F),
                PartPose.offset(3.0F, 19.0F, -5.0F));

        root.addOrReplaceChild("right_front_leg",
                CubeListBuilder.create().texOffs(22, 18).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 6.0F, 3.0F),
                PartPose.offset(-2.5F, 18.0F, -3.5F));
        root.addOrReplaceChild("left_front_leg",
                CubeListBuilder.create().texOffs(34, 18).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 6.0F, 3.0F),
                PartPose.offset(2.5F, 18.0F, -3.5F));
        root.addOrReplaceChild("right_hind_leg",
                CubeListBuilder.create().texOffs(22, 27).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 6.0F, 3.0F),
                PartPose.offset(-2.5F, 18.0F, 3.5F));
        root.addOrReplaceChild("left_hind_leg",
                CubeListBuilder.create().texOffs(34, 27).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 6.0F, 3.0F),
                PartPose.offset(2.5F, 18.0F, 3.5F));

        return LayerDefinition.create(mesh, 64, 64);
    }

    /**
     * Baby cows scurry their legs ~3x faster than adults (new vanilla scales the walk-animation
     * position by 3 for babies). Identical to {@code BabyPigModel}; this model is baby-only, so we
     * always triple {@code limbSwing}. See that class for the full rationale.
     */
    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        super.setupAnim(entity, limbSwing * 3.0F, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
    }
}
