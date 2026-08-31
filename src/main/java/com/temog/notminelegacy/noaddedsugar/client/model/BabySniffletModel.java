package com.temog.notminelegacy.noaddedsugar.client.model;

import net.minecraft.client.animation.definitions.SnifferAnimation;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.world.entity.animal.sniffer.Sniffer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Backport of the new vanilla baby sniffer model — Mojang officially calls it the <b>Snifflet</b>
 * ({@code SniffletModel} / {@code snifflet.png} in 26.x). A bespoke 128x128 mesh sized as a baby
 * (the body sits at ground level, the boxes are small), <em>not</em> the 1.20.1 adult model
 * young-scaled. Geometry from the modern {@code SniffletModel}; see the analysis notes.
 *
 * <p>Extends {@link HierarchicalModel} directly. The sniffer is keyframe-animated, and since sniffer
 * is a 1.20.1 mob the entire {@code SnifferAnimation} set (walk / dig / sniff / stand-up / happy /
 * scent + the {@code BABY_TRANSFORM} static reshape) already exists and is byte-identical to 26.x —
 * so it is reused verbatim; no animation porting. The animations target parts by name, which the
 * snifflet mesh provides. {@code BABY_TRANSFORM} (head scale x1.2 + nudge) is applied statically since
 * this model is baby-only. The bespoke mesh is already baby-sized, so no young-scaling is applied
 * (the 26.x {@code SniffletModel} likewise isn't an {@code AgeableHierarchicalModel}).
 *
 * <p>Baby sniffers have no dedicated sounds; the "Snifflet" display name is added by
 * {@code SnifferSniffletNameMixin}.
 */
@OnlyIn(Dist.CLIENT)
public class BabySniffletModel<T extends Sniffer> extends HierarchicalModel<T> {

    private static final float DEG = (float) Math.PI / 180.0F;

    private final ModelPart root;
    private final ModelPart head;

    public BabySniffletModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("bone").getChild("body").getChild("head");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition bone = root.addOrReplaceChild("bone", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
        PartDefinition body = bone.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(0, 35).addBox(-13.0F, -14.0F, -0.5F, 14.0F, 14.0F, 20.0F, new CubeDeformation(0.25F))
                        .texOffs(0, 0).addBox(-13.0F, -14.0F, -0.5F, 14.0F, 15.0F, 20.0F)
                        .texOffs(68, 0).addBox(-13.0F, 0.0F, -0.5F, 14.0F, 0.0F, 20.0F),
                PartPose.offset(6.0F, -3.0F, -9.5F));
        PartDefinition head = body.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(68, 20).addBox(-5.0F, -4.25F, -7.5F, 10.0F, 9.0F, 9.0F)
                        .texOffs(88, 20).addBox(-5.0F, 3.75F, -7.5F, 10.0F, 0.0F, 9.0F),
                PartPose.offset(-6.0F, -4.75F, 0.0F));
        head.addOrReplaceChild("left_ear",
                CubeListBuilder.create().texOffs(104, 38).addBox(0.0F, 0.0F, -2.0F, 1.0F, 11.0F, 3.0F),
                PartPose.offset(5.0F, -4.25F, -1.5F));
        head.addOrReplaceChild("right_ear",
                CubeListBuilder.create().texOffs(96, 38).addBox(-1.0F, 0.0F, -2.0F, 1.0F, 11.0F, 3.0F),
                PartPose.offset(-5.0F, -4.25F, -1.5F));
        head.addOrReplaceChild("nose",
                CubeListBuilder.create().texOffs(68, 47).addBox(-5.0F, -3.0F, -2.0F, 10.0F, 3.0F, 4.0F),
                PartPose.offset(0.0F, -1.25F, -9.5F));
        head.addOrReplaceChild("lower_beak",
                CubeListBuilder.create().texOffs(68, 38).addBox(-5.0F, -2.5F, -2.0F, 10.0F, 5.0F, 4.0F),
                PartPose.offset(0.0F, 1.25F, -9.5F));

        bone.addOrReplaceChild("right_front_leg",
                CubeListBuilder.create().texOffs(0, 69).addBox(-2.0F, -1.0F, -2.0F, 4.0F, 5.0F, 4.0F),
                PartPose.offset(-4.0F, -4.0F, -7.0F));
        bone.addOrReplaceChild("right_mid_leg",
                CubeListBuilder.create().texOffs(0, 78).addBox(-2.0F, -1.0F, -2.0F, 4.0F, 5.0F, 4.0F),
                PartPose.offset(-4.0F, -4.0F, 0.0F));
        bone.addOrReplaceChild("right_hind_leg",
                CubeListBuilder.create().texOffs(0, 87).addBox(-2.0F, -1.0F, -2.0F, 4.0F, 5.0F, 4.0F),
                PartPose.offset(-4.0F, -4.0F, 7.0F));
        bone.addOrReplaceChild("left_front_leg",
                CubeListBuilder.create().texOffs(16, 69).addBox(-2.0F, -1.0F, -2.0F, 4.0F, 5.0F, 4.0F),
                PartPose.offset(4.0F, -4.0F, -7.0F));
        bone.addOrReplaceChild("left_mid_leg",
                CubeListBuilder.create().texOffs(16, 78).addBox(-2.0F, -1.0F, -2.0F, 4.0F, 5.0F, 4.0F),
                PartPose.offset(4.0F, -4.0F, 0.0F));
        bone.addOrReplaceChild("left_hind_leg",
                CubeListBuilder.create().texOffs(16, 87).addBox(-2.0F, -1.0F, -2.0F, 4.0F, 5.0F, 4.0F),
                PartPose.offset(4.0F, -4.0F, 7.0F));

        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    @Override
    public void setupAnim(T sniffer, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        this.root().getAllParts().forEach(ModelPart::resetPose);
        this.head.xRot = headPitch * DEG;
        this.head.yRot = netHeadYaw * DEG;

        float pos = limbSwing * 3.0F; // babies toddle 3x (not age-scaled by the 1.20.1 entity)
        if (sniffer.isSearching()) {
            this.animateWalk(SnifferAnimation.SNIFFER_SNIFF_SEARCH, pos, limbSwingAmount, 9.0F, 100.0F);
        } else {
            this.animateWalk(SnifferAnimation.SNIFFER_WALK, pos, limbSwingAmount, 9.0F, 100.0F);
        }
        this.animate(sniffer.diggingAnimationState, SnifferAnimation.SNIFFER_DIG, ageInTicks);
        this.animate(sniffer.sniffingAnimationState, SnifferAnimation.SNIFFER_LONGSNIFF, ageInTicks);
        this.animate(sniffer.risingAnimationState, SnifferAnimation.SNIFFER_STAND_UP, ageInTicks);
        this.animate(sniffer.feelingHappyAnimationState, SnifferAnimation.SNIFFER_HAPPY, ageInTicks);
        this.animate(sniffer.scentingAnimationState, SnifferAnimation.SNIFFER_SNIFFSNIFF, ageInTicks);

        // Static baby reshape (officially the "Snifflet" look) — this model is baby-only.
        this.applyStatic(SnifferAnimation.BABY_TRANSFORM);
    }
}
