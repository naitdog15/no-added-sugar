package com.temog.notminelegacy.noaddedsugar.client.model;

import net.minecraft.client.model.QuadrupedModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.world.entity.animal.goat.Goat;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Backport of the new vanilla baby goat model — a bespoke, chibi-proportioned 64x64 mesh (small
 * 4x4x6 head with a second {@code HeadMain} block, stubby 1x2x1 horns, 2x1x1 ears, a two-box body,
 * and short 2x5x2 legs), <em>not</em> the adult model scaled down. Geometry reproduced verbatim
 * from the modern {@code BabyGoatModel} (decompiled cube list); see
 * {@code reference/no_added_sugar_analysis/new_vanilla_sheep_llama_goat.md}.
 *
 * <p>The mesh is already baby-proportioned, so the {@code AgeableListModel} young transform must not
 * fire (it would double-shrink). The super constructor gets zero head/body offsets and a body scale
 * of 1.0, making the {@code young == true} render path a 1:1 no-op. Part names match
 * {@link QuadrupedModel} so the inherited walk/head animation works; {@code left_horn}/{@code right_horn}
 * are children of {@code head} (like the adult {@code GoatModel}) so single-horn goats render one horn.
 */
@OnlyIn(Dist.CLIENT)
public class BabyGoatModel<T extends Goat> extends QuadrupedModel<T> {

    /** Resting head pitch the baby holds when not ramming (~22.5 deg down), matching new vanilla. */
    private static final float BABY_RESTING_HEAD_X_ROT = 0.3926991F;

    public BabyGoatModel(ModelPart root) {
        // scaleHead=false, babyYHeadOffset=0, babyZHeadOffset=0, babyHeadScale=1, babyBodyScale=1, bodyYOffset=0
        super(root, false, 0.0F, 0.0F, 1.0F, 1.0F, 0);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        root.addOrReplaceChild("left_hind_leg",
                CubeListBuilder.create().texOffs(29, 12).addBox(-1.0F, -0.5F, -1.0F, 2.0F, 5.0F, 2.0F),
                PartPose.offset(1.5F, 19.5F, 3.0F));
        root.addOrReplaceChild("right_hind_leg",
                CubeListBuilder.create().texOffs(21, 12).addBox(-1.0F, -0.5F, -1.0F, 2.0F, 5.0F, 2.0F),
                PartPose.offset(-1.5F, 19.5F, 3.0F));
        root.addOrReplaceChild("right_front_leg",
                CubeListBuilder.create().texOffs(21, 5).addBox(-1.0F, -0.5F, -1.0F, 2.0F, 5.0F, 2.0F),
                PartPose.offset(-1.5F, 19.5F, -2.0F));
        root.addOrReplaceChild("left_front_leg",
                CubeListBuilder.create().texOffs(29, 5).addBox(-1.0F, -0.5F, -1.0F, 2.0F, 5.0F, 2.0F),
                PartPose.offset(1.5F, 19.5F, -2.0F));

        root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(0, 10).addBox(-3.0F, -2.3F, -4.5F, 6.0F, 5.0F, 9.0F)
                        .texOffs(0, 24).addBox(-2.5F, -2.2F, -4.0F, 5.0F, 4.0F, 8.0F),
                PartPose.offset(0.0F, 17.8F, 0.0F));

        PartDefinition head = root.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(0, 0).addBox(-2.0F, -3.8126F, -5.1548F, 4.0F, 4.0F, 6.0F),
                PartPose.offsetAndRotation(0.0F, 15.5F, -3.0F, 0.4363F, 0.0F, 0.0F));

        head.addOrReplaceChild("right_horn",
                CubeListBuilder.create().texOffs(24, 0).mirror().addBox(0.0F, -4.5F, 0.0F, 1.0F, 2.0F, 1.0F).mirror(false),
                PartPose.offsetAndRotation(-1.5F, -1.5F, -1.0F, -0.3926991F, 0.0F, 0.0F));
        head.addOrReplaceChild("left_horn",
                CubeListBuilder.create().texOffs(24, 0).mirror().addBox(2.0F, -4.5F, 0.0F, 1.0F, 2.0F, 1.0F).mirror(false),
                PartPose.offsetAndRotation(-1.5F, -1.5F, -1.0F, -0.3926991F, 0.0F, 0.0F));
        head.addOrReplaceChild("right_ear",
                CubeListBuilder.create().texOffs(0, 12).mirror().addBox(-2.0F, -0.5F, -0.5F, 2.0F, 1.0F, 1.0F).mirror(false),
                PartPose.offsetAndRotation(-1.7F, -2.3126F, 0.1452F, 0.0F, -0.5236F, 0.0F));
        head.addOrReplaceChild("left_ear",
                CubeListBuilder.create().texOffs(0, 12).addBox(0.0F, -0.5F, -0.5F, 2.0F, 1.0F, 1.0F),
                PartPose.offsetAndRotation(1.7F, -2.3126F, 0.1452F, 0.0F, 0.5236F, 0.0F));
        head.addOrReplaceChild("HeadMain",
                CubeListBuilder.create().texOffs(0, 0).addBox(-2.0F, -2.5F, -4.0F, 4.0F, 4.0F, 6.0F),
                PartPose.offset(0.0F, -1.3126F, -1.1548F));

        return LayerDefinition.create(mesh, 64, 64);
    }

    /**
     * Mirrors {@code GoatModel.setupAnim} (horn visibility + ram head pitch) and adds the baby's
     * resting head tilt and the 3x leg-swing all new-vanilla babies use (the entity scales its
     * walk-animation position by 3 when {@code isBaby}; see {@code BabyPigModel}).
     */
    @Override
    public void setupAnim(T goat, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        this.head.getChild("left_horn").visible = goat.hasLeftHorn();
        this.head.getChild("right_horn").visible = goat.hasRightHorn();
        super.setupAnim(goat, limbSwing * 3.0F, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        float ram = goat.getRammingXHeadRot();
        this.head.xRot = ram != 0.0F ? ram : BABY_RESTING_HEAD_X_ROT;
    }
}
