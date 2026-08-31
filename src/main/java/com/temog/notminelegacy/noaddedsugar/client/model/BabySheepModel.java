package com.temog.notminelegacy.noaddedsugar.client.model;

import net.minecraft.client.model.QuadrupedModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Backport of the new vanilla baby sheep model — a bespoke, chibi-proportioned 64x32 mesh (cube
 * head, short rounded body, stubby legs), <em>not</em> the adult model scaled down. Geometry is
 * reproduced verbatim from the modern {@code BabySheepModel} (decompiled cube list); see
 * {@code reference/no_added_sugar_analysis/new_vanilla_sheep_llama_goat.md}.
 *
 * <p>This single model serves both the bare body (texture {@code sheep_baby.png}) and the wool
 * overlay: in new vanilla the baby wool layer reuses the same plain baby body mesh (it is <em>not</em>
 * an inflated fur mesh) drawn with {@code sheep_wool_baby.png}, so {@code SheepBabyWoolMixin} bakes a
 * second instance of this model for the wool. Babies render no wool undercoat (that 26.x feature is
 * adult-only).
 *
 * <p>The mesh is already baby-proportioned, so the {@code AgeableListModel} young transform must not
 * fire; the super constructor's zero offsets / unit scales make the {@code young} path a 1:1 no-op.
 */
@OnlyIn(Dist.CLIENT)
public class BabySheepModel<T extends Sheep> extends QuadrupedModel<T> {

    /** Baby head resting Y (the {@code head} part's pose offset), the base for the graze head-drop. */
    private static final float HEAD_BASE_Y = 15.5F;

    private float headXRot;

    public BabySheepModel(ModelPart root) {
        // scaleHead=false, babyYHeadOffset=0, babyZHeadOffset=0, babyHeadScale=1, babyBodyScale=1, bodyYOffset=0
        super(root, false, 0.0F, 0.0F, 1.0F, 1.0F, 0);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        root.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(0, 10).addBox(-3.0F, -2.0F, -4.5F, 6.0F, 4.0F, 9.0F),
                PartPose.offset(0.0F, 17.0F, 0.5F));
        root.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(0, 0).addBox(-2.5F, -4.5F, -3.5F, 5.0F, 5.0F, 5.0F),
                PartPose.offset(0.0F, HEAD_BASE_Y, -2.5F));

        root.addOrReplaceChild("right_hind_leg",
                CubeListBuilder.create().texOffs(0, 23).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 5.0F, 2.0F),
                PartPose.offset(-2.0F, 19.0F, 3.0F));
        root.addOrReplaceChild("left_hind_leg",
                CubeListBuilder.create().texOffs(24, 12).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 5.0F, 2.0F),
                PartPose.offset(2.0F, 19.0F, 3.0F));
        root.addOrReplaceChild("right_front_leg",
                CubeListBuilder.create().texOffs(8, 23).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 5.0F, 2.0F),
                PartPose.offset(-2.0F, 19.0F, -2.0F));
        root.addOrReplaceChild("left_front_leg",
                CubeListBuilder.create().texOffs(24, 5).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 5.0F, 2.0F),
                PartPose.offset(2.0F, 19.0F, -2.0F));

        return LayerDefinition.create(mesh, 64, 32);
    }

    /**
     * Grazing head-lower, mirroring {@code SheepModel.prepareMobModel} but against the baby head's
     * base Y. The drop is halved (the baby is roughly half-scale) so the lowered head reaches the
     * grass without sinking through the body. {@code headXRot} is the graze pitch (which already
     * tracks the entity's look pitch when not eating, exactly like the adult sheep).
     */
    @Override
    public void prepareMobModel(T sheep, float limbSwing, float limbSwingAmount, float partialTick) {
        super.prepareMobModel(sheep, limbSwing, limbSwingAmount, partialTick);
        this.head.y = HEAD_BASE_Y + sheep.getHeadEatPositionScale(partialTick) * 9.0F * 0.5F;
        this.headXRot = sheep.getHeadEatAngleScale(partialTick);
    }

    /**
     * Standard quadruped/sheep animation with the new-vanilla 3x baby leg-swing (see
     * {@code BabyPigModel}). The graze pitch is applied to the head after the base setup, like
     * {@code SheepModel.setupAnim}.
     */
    @Override
    public void setupAnim(T sheep, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        super.setupAnim(sheep, limbSwing * 3.0F, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        this.head.xRot = this.headXRot;
    }
}
