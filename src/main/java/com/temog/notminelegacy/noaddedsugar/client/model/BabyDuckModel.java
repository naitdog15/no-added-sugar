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
import net.minecraft.world.entity.LivingEntity;

/**
 * Bespoke duckling model for Naturalist's baby Duck — a chick-style headless fluff ball (like our
 * backported baby chick, {@code BabyChickenModel}) crossed with the adult Naturalist Duck: a compact
 * 5×4×5 down body with a wide flat duck bill, a little upturned tail, small tucked wings, and short
 * orange <em>webbed</em> feet. It stands ~7px tall — roughly half the 16px adult — so it clearly reads
 * as a baby (the earlier version was a near-adult-sized 6×5×7). Naturalist's Duck is a GeckoLib mob
 * whose baby was just the adult geo scaled down; this gives ducklings their own cute silhouette
 * instead. Rendered via a helper {@code MobRenderer} (see the naturalist compat package) so it gets the
 * standard entity scaffolding.
 *
 * <p>The box layout (texOffs + dims + part poses) and the 32×32 {@code duckling.png} are both emitted by
 * {@code reference/no_added_sugar_analysis/gen_naturalist_duckling.py} — the SINGLE SOURCE OF TRUTH;
 * keep the two in sync via that script. Everything is flush (no modelling gaps): the body bottom meets
 * the legs at y21, the bill/tail abut the body faces, and the wings sit on the body sides. Right wing
 * and right leg reuse the left UV via {@code .mirror()} (as the adult duck geo does).
 *
 * <p>Extends {@link AgeableListModel} directly with {@code super(false,…,1,1,0)} so the {@code young}
 * path is a 1:1 no-op (the mesh is already duckling-sized).
 */
public class BabyDuckModel<T extends Entity> extends AgeableListModel<T> {

    private final ModelPart body;
    private final ModelPart leftWing;
    private final ModelPart rightWing;
    private final ModelPart leftLeg;
    private final ModelPart rightLeg;

    public BabyDuckModel(ModelPart root) {
        super(false, 0.0F, 0.0F, 1.0F, 1.0F, 0.0F);
        this.body = root.getChild("body");
        this.leftWing = root.getChild("left_wing");
        this.rightWing = root.getChild("right_wing");
        this.leftLeg = root.getChild("left_leg");
        this.rightLeg = root.getChild("right_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-2.5F, 0.0F, -3.0F, 5.0F, 4.0F, 5.0F)    // fluff body (y17..21, z-3..2)
                        .texOffs(0, 11).addBox(-1.5F, 1.0F, -5.0F, 3.0F, 1.0F, 2.0F)   // flat duck bill (y18..19), 3-wide to match adult proportions
                        .texOffs(13, 11).addBox(-2.0F, 0.5F, 2.0F, 4.0F, 2.0F, 1.0F),  // little upturned tail (z2..3)
                PartPose.offset(0.0F, 17.0F, 0.0F));
        root.addOrReplaceChild("left_wing",
                CubeListBuilder.create().texOffs(0, 15).addBox(0.0F, 1.0F, -2.0F, 1.0F, 3.0F, 4.0F),
                PartPose.offset(2.5F, 17.0F, 0.0F));
        root.addOrReplaceChild("right_wing",
                CubeListBuilder.create().texOffs(0, 15).mirror().addBox(-1.0F, 1.0F, -2.0F, 1.0F, 3.0F, 4.0F),
                PartPose.offset(-2.5F, 17.0F, 0.0F));
        root.addOrReplaceChild("left_leg",
                CubeListBuilder.create()
                        .texOffs(11, 15).addBox(-0.5F, 0.0F, 0.0F, 1.0F, 3.0F, 0.0F)   // flat shank plane (zero depth) — same technique as BabyChickenModel (1×2×0); 3px tall to reach ground
                        .texOffs(11, 20).addBox(-1.0F, 2.9F, -2.0F, 2.0F, 0.1F, 2.0F), // webbed foot — sole locked at y24 (shadow masks dark face), 0.1px gap so sandwich invisible
                PartPose.offset(1.0F, 21.0F, 0.5F));
        root.addOrReplaceChild("right_leg",
                CubeListBuilder.create()
                        .texOffs(11, 15).mirror().addBox(-0.5F, 0.0F, 0.0F, 1.0F, 3.0F, 0.0F)
                        .texOffs(11, 20).mirror().addBox(-1.0F, 2.9F, -2.0F, 2.0F, 0.1F, 2.0F),
                PartPose.offset(-1.0F, 21.0F, 0.5F));
        return LayerDefinition.create(mesh, 32, 32);
    }

    @Override
    protected Iterable<ModelPart> headParts() {
        return ImmutableList.of();
    }

    @Override
    protected Iterable<ModelPart> bodyParts() {
        return ImmutableList.of(this.body, this.leftWing, this.rightWing, this.leftLeg, this.rightLeg);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        float ls = limbSwing * 3.0F;
        // Fold legs back flat when in water — same as Naturalist adult duck swim animation (xRot = -90°).
        if (entity instanceof LivingEntity le && le.isInWater()) {
            this.leftLeg.xRot = -Mth.HALF_PI;
            this.rightLeg.xRot = -Mth.HALF_PI;
        } else {
            // Ducklings scurry ~3× faster (baby walk-anim multiplier, as for the chick).
            this.rightLeg.xRot = Mth.cos(ls * 0.6662F) * 1.4F * limbSwingAmount;
            this.leftLeg.xRot = Mth.cos(ls * 0.6662F + (float) Math.PI) * 1.4F * limbSwingAmount;
        }
        // Gentle side-to-side waddle while walking.
        this.body.zRot = Mth.cos(ls * 0.3331F) * 0.12F * limbSwingAmount;
        // Subtle idle wing flutter, wings held slightly out (sturdy, not flappy).
        float flap = 0.08F + Mth.cos(ageInTicks * 0.3F) * 0.06F;
        this.rightWing.zRot = -flap;
        this.leftWing.zRot = flap;
    }
}
