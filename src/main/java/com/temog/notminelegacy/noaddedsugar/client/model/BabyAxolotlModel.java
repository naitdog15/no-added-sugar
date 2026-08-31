package com.temog.notminelegacy.noaddedsugar.client.model;

import com.temog.notminelegacy.noaddedsugar.client.animation.BabyAxolotlAnimation;

import net.minecraft.client.animation.KeyframeAnimations;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import org.joml.Vector3f;

/**
 * Backport of the new vanilla baby axolotl model — a bespoke 32x32 mesh. Unlike the other baby mobs,
 * 26.x <em>rewrote</em> the axolotl animation from the 1.20.1 {@code LerpingModel} manual-lerp system
 * to a keyframe set ({@link BabyAxolotlAnimation}, ported 1:1). 1.20.1's {@code Axolotl} has no
 * {@code AnimationState}s, so instead of porting the entity-side state machine we drive the keyframes
 * by condition, mirroring the 1.20.1 {@code AxolotlModel.setupAnim} state logic
 * (play-dead / in-water / on-ground × moving). Looping clips are driven by an {@code ageInTicks} clock
 * (so they animate continuously while their state holds); the floor walk uses {@code animateWalk}.
 *
 * <p>Extends {@link HierarchicalModel} directly (the renderer has no layers, so no cast issues), and
 * the bespoke mesh is already baby-sized — no young-scaling. Baby axolotls have no dedicated sounds.
 */
@OnlyIn(Dist.CLIENT)
public class BabyAxolotlModel<T extends Axolotl> extends HierarchicalModel<T> {

    /** Scratch vector for {@link KeyframeAnimations#animate}; render thread only. */
    private static final Vector3f ANIM_CACHE = new Vector3f();

    private final ModelPart root;

    public BabyAxolotlModel(ModelPart root) {
        this.root = root;
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition partRoot = mesh.getRoot();
        CubeDeformation none = new CubeDeformation(0.0F);

        PartDefinition root = partRoot.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-2.0F, -0.75F, -2.75F, 4.0F, 2.0F, 6.0F, none)
                        .texOffs(0, 12).addBox(0.0F, -1.75F, -2.75F, 0.0F, 3.0F, 5.0F, none),
                PartPose.offset(0.0F, -1.25F, 1.75F));

        body.addOrReplaceChild("right_front_leg",
                CubeListBuilder.create().texOffs(20, 16).addBox(-3.0F, 0.0F, -0.5F, 3.0F, 0.0F, 1.0F, none),
                PartPose.offset(-2.0F, 0.25F, -1.25F));
        PartDefinition rightHind = body.addOrReplaceChild("right_hind_leg", CubeListBuilder.create(),
                PartPose.offsetAndRotation(-2.0F, 0.25F, 1.75F, 0.0F, 1.5708F, 1.5708F));
        rightHind.addOrReplaceChild("right_leg_r1",
                CubeListBuilder.create().texOffs(20, 14).addBox(0.0F, 0.0F, -0.5F, 3.0F, 0.0F, 1.0F, none),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 1.5708F));
        body.addOrReplaceChild("left_front_leg",
                CubeListBuilder.create().texOffs(20, 13).addBox(0.0F, 0.0F, -0.5F, 3.0F, 0.0F, 1.0F, none),
                PartPose.offset(2.0F, 0.25F, -1.25F));
        body.addOrReplaceChild("left_hind_leg",
                CubeListBuilder.create().texOffs(20, 14).addBox(0.0F, 0.0F, -0.5F, 3.0F, 0.0F, 1.0F, none),
                PartPose.offset(2.0F, 0.25F, 1.75F));
        body.addOrReplaceChild("tail",
                CubeListBuilder.create().texOffs(10, 9).addBox(0.0F, -1.5F, -1.0F, 0.0F, 3.0F, 8.0F, none),
                PartPose.offset(0.0F, -0.25F, 3.25F));

        PartDefinition head = body.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(0, 8).addBox(-3.0F, -2.0F, -4.0F, 6.0F, 3.0F, 4.0F, none),
                PartPose.offset(0.0F, 0.25F, -2.75F));
        head.addOrReplaceChild("left_gills",
                CubeListBuilder.create().texOffs(20, 8).addBox(0.0F, -3.5F, 0.0F, 3.0F, 5.0F, 0.0F, none),
                PartPose.offset(3.0F, -0.5F, -2.0F));
        head.addOrReplaceChild("right_gills",
                CubeListBuilder.create().texOffs(20, 3).addBox(-3.0F, -3.5F, 0.0F, 3.0F, 5.0F, 0.0F, none),
                PartPose.offset(-3.0F, -0.5F, -2.0F));
        head.addOrReplaceChild("top_gills",
                CubeListBuilder.create().texOffs(20, 0).addBox(-3.0F, -3.0F, 0.0F, 6.0F, 3.0F, 0.0F, none),
                PartPose.offset(0.0F, -2.0F, -2.0F));

        return LayerDefinition.create(mesh, 32, 32);
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    @Override
    public void setupAnim(T axolotl, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        this.root().getAllParts().forEach(ModelPart::resetPose);

        long clock = (long) (ageInTicks * 50.0F); // ageInTicks -> ms, drives looping clips
        float walkPos = limbSwing * 3.0F;          // babies move 3x

        if (axolotl.isPlayingDead()) {
            // Static (non-looping) pose; a large clock clamps to the final dead frame.
            KeyframeAnimations.animate(this, BabyAxolotlAnimation.BABY_AXOLOTL_PLAY_DEAD, clock, 1.0F, ANIM_CACHE);
            return;
        }

        boolean moving = limbSwingAmount > 1.0E-5F;
        if (axolotl.isInWaterOrBubble()) {
            if (axolotl.onGround()) { // resting/walking on the floor, submerged
                if (moving) {
                    this.animateWalk(BabyAxolotlAnimation.WALK_FLOOR_UNDERWATER, walkPos, limbSwingAmount, 15.0F, 30.0F);
                } else {
                    KeyframeAnimations.animate(this, BabyAxolotlAnimation.IDLE_FLOOR_UNDERWATER, clock, 1.0F, ANIM_CACHE);
                }
            } else { // swimming / hovering in open water
                if (moving) {
                    KeyframeAnimations.animate(this, BabyAxolotlAnimation.BABY_AXOLOTL_SWIM, clock, 1.0F, ANIM_CACHE);
                } else {
                    KeyframeAnimations.animate(this, BabyAxolotlAnimation.IDLE_UNDERWATER, clock, 1.0F, ANIM_CACHE);
                }
            }
        } else if (axolotl.onGround()) { // flopping on dry land
            if (moving) {
                this.animateWalk(BabyAxolotlAnimation.AXOLOTL_WALK_FLOOR, walkPos, limbSwingAmount, 15.0F, 30.0F);
            } else {
                KeyframeAnimations.animate(this, BabyAxolotlAnimation.BABY_AXOLOTL_IDLE_FLOOR, clock, 1.0F, ANIM_CACHE);
            }
        }
    }
}
