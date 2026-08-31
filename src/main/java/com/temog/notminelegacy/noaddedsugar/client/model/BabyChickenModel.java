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
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Backport of the new vanilla baby chicken model — a bespoke, HEADLESS 16x16 chick: a fluffy 4x4x4
 * body with a tiny beak nub, two flat legs, and two flat wings. Geometry reproduced verbatim from the
 * modern {@code BabyChickenModel}; see {@code reference/no_added_sugar_analysis/new_vanilla_chicken.md}.
 * One shared baby model for all chicken variants (texture differs only).
 *
 * <p>Extends {@link AgeableListModel} directly (NOT 1.20.1 {@code ChickenModel}, whose constructor
 * grabs head/beak/red_thing parts the baby doesn't have). The super constructor gets zero offsets and
 * scale 1.0 so the {@code young} render path is a 1:1 no-op (the mesh is already chick-sized).
 *
 * <p>{@code setupAnim} mirrors 1.20.1 {@code ChickenModel}: legs swing off limbSwing, wings flap off
 * the {@code ageInTicks} slot (which {@code ChickenRenderer.getBob} fills with the flap amount). No
 * head animation (no head part). Limb swing is tripled — baby chicks scurry ~3x faster (matches 26.x).
 */
@OnlyIn(Dist.CLIENT)
public class BabyChickenModel<T extends Entity> extends AgeableListModel<T> {

    private final ModelPart body;
    private final ModelPart rightLeg;
    private final ModelPart leftLeg;
    private final ModelPart rightWing;
    private final ModelPart leftWing;

    public BabyChickenModel(ModelPart root) {
        super(false, 0.0F, 0.0F, 1.0F, 1.0F, 0.0F);
        this.body = root.getChild("body");
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");
        this.rightWing = root.getChild("right_wing");
        this.leftWing = root.getChild("left_wing");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-2.0F, -2.25F, -0.75F, 4.0F, 4.0F, 4.0F)   // fluff
                        .texOffs(10, 8).addBox(-1.0F, -0.25F, -1.75F, 2.0F, 1.0F, 1.0F), // beak nub
                PartPose.offset(0.0F, 20.25F, -1.25F));

        root.addOrReplaceChild("left_leg",
                CubeListBuilder.create()
                        .texOffs(2, 2).addBox(-0.5F, 0.0F, 0.0F, 1.0F, 2.0F, 0.0F)    // shank
                        .texOffs(0, 1).addBox(-0.5F, 2.0F, -1.0F, 1.0F, 0.0F, 1.0F),  // foot
                PartPose.offset(1.0F, 22.0F, 0.5F));
        root.addOrReplaceChild("right_leg",
                CubeListBuilder.create()
                        .texOffs(0, 2).addBox(-0.5F, 0.0F, 0.0F, 1.0F, 2.0F, 0.0F)
                        .texOffs(0, 0).addBox(-0.5F, 2.0F, -1.0F, 1.0F, 0.0F, 1.0F),
                PartPose.offset(-1.0F, 22.0F, 0.5F));

        root.addOrReplaceChild("right_wing",
                CubeListBuilder.create().texOffs(6, 8).addBox(0.0F, 0.0F, -1.0F, 1.0F, 0.0F, 2.0F),
                PartPose.offset(2.0F, 20.0F, 0.0F));
        root.addOrReplaceChild("left_wing",
                CubeListBuilder.create().texOffs(4, 8).addBox(-1.0F, 0.0F, -1.0F, 1.0F, 0.0F, 2.0F),
                PartPose.offset(-2.0F, 20.0F, 0.0F));

        return LayerDefinition.create(mesh, 16, 16);
    }

    @Override
    protected Iterable<ModelPart> headParts() {
        return ImmutableList.of();
    }

    @Override
    protected Iterable<ModelPart> bodyParts() {
        return ImmutableList.of(this.body, this.rightLeg, this.leftLeg, this.rightWing, this.leftWing);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        // Legs scurry 3x faster on babies (26.x scales walk-animation position by 3).
        float ls = limbSwing * 3.0F;
        this.rightLeg.xRot = Mth.cos(ls * 0.6662F) * 1.4F * limbSwingAmount;
        this.leftLeg.xRot = Mth.cos(ls * 0.6662F + (float) Math.PI) * 1.4F * limbSwingAmount;
        // ChickenRenderer.getBob() supplies the wing-flap amount via the ageInTicks slot.
        this.rightWing.zRot = ageInTicks;
        this.leftWing.zRot = -ageInTicks;
    }
}
