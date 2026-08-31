package com.temog.notminelegacy.noaddedsugar.client.model;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.monster.Strider;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Backport of the new vanilla baby strider model — a bespoke, chibi 32x32 mesh (small body, two
 * stubby legs, only three bristles vs the adult's six), <em>not</em> the 1.20.1 adult model scaled.
 * Geometry + animation from the modern {@code BabyStriderModel} / {@code StriderModel} base; see notes.
 *
 * <p>Extends {@link HierarchicalModel} directly (the 1.20.1 {@code StriderModel} grabs six named
 * bristles the baby doesn't have). The bespoke mesh is already baby-sized, so the renderer's
 * baby 0.5x model scale must be suppressed (see {@code StriderBabyScaleMixin}); without that it would
 * render quarter-size.
 *
 * <p>{@code setupAnim} reproduces the 26.x strider animation (body look/lean, leg walk swing, the
 * bristle flap) with the baby's {@code customAnimations} constants (body Y, three bristles flapped by
 * xRot). The bristle rotations are additive, so parts are reset to base each frame. Babies move 3x.
 * No baby-specific sounds.
 */
@OnlyIn(Dist.CLIENT)
public class BabyStriderModel<T extends Strider> extends HierarchicalModel<T> {

    private static final float PI = (float) Math.PI;
    private static final float DEG = (float) Math.PI / 180.0F;
    private static final float SPEED = 1.5F;

    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart rightLeg;
    private final ModelPart leftLeg;
    private final ModelPart frontBristle;  // bristle2
    private final ModelPart middleBristle; // bristle1
    private final ModelPart bottomBristle; // bristle0

    public BabyStriderModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");
        this.bottomBristle = this.body.getChild("bristle0");
        this.middleBristle = this.body.getChild("bristle1");
        this.frontBristle = this.body.getChild("bristle2");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(0, 0).addBox(-3.5F, -3.75F, -4.0F, 7.0F, 7.0F, 8.0F),
                PartPose.offset(0.0F, 16.75F, 0.0F));
        root.addOrReplaceChild("right_leg",
                CubeListBuilder.create().texOffs(0, 24).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F),
                PartPose.offset(-1.5F, 20.0F, 0.0F));
        root.addOrReplaceChild("left_leg",
                CubeListBuilder.create().texOffs(8, 24).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F),
                PartPose.offset(1.5F, 20.0F, 0.0F));

        body.addOrReplaceChild("bristle0",
                CubeListBuilder.create().texOffs(0, 21).addBox(-3.5F, -2.5F, 0.0F, 7.0F, 3.0F, 0.0F),
                PartPose.offset(0.0F, -4.25F, 2.0F));
        body.addOrReplaceChild("bristle1",
                CubeListBuilder.create().texOffs(0, 18).addBox(-3.5F, -2.5F, 0.0F, 7.0F, 3.0F, 0.0F),
                PartPose.offset(0.0F, -4.25F, 0.0F));
        body.addOrReplaceChild("bristle2",
                CubeListBuilder.create().texOffs(0, 15).addBox(-3.5F, -2.5F, 0.0F, 7.0F, 3.0F, 0.0F),
                PartPose.offset(0.0F, -4.25F, -2.0F));

        return LayerDefinition.create(mesh, 32, 32);
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    @Override
    public void setupAnim(T strider, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        // Bristle rotations are additive, so reset to the baked pose each frame.
        this.root().getAllParts().forEach(ModelPart::resetPose);

        float pos = limbSwing * 3.0F; // babies move 3x
        float speed = Math.min(limbSwingAmount, 0.25F);

        if (!strider.isVehicle()) {
            this.body.xRot = headPitch * DEG;
            this.body.yRot = netHeadYaw * DEG;
        } else {
            this.body.xRot = 0.0F;
            this.body.yRot = 0.0F;
        }

        this.body.zRot = 0.1F * Mth.sin(pos * SPEED) * 4.0F * speed;
        this.leftLeg.xRot = Mth.sin(pos * SPEED * 0.5F) * 2.0F * speed;
        this.rightLeg.xRot = Mth.sin(pos * SPEED * 0.5F + PI) * 2.0F * speed;
        this.leftLeg.zRot = 0.17453292F * Mth.cos(pos * SPEED * 0.5F) * speed;
        this.rightLeg.zRot = 0.17453292F * Mth.cos(pos * SPEED * 0.5F + PI) * speed;

        // customAnimations (baby): body bob + leg lift + bristle flap
        this.body.y = 17.25F;
        this.body.y -= 1.0F * Mth.cos(pos * SPEED) * 2.0F * speed;
        this.leftLeg.y = 20.0F + 2.0F * Mth.sin(pos * SPEED * 0.5F + PI) * 2.0F * speed;
        this.rightLeg.y = 20.0F + 2.0F * Mth.sin(pos * SPEED * 0.5F) * 2.0F * speed;

        float flow = Mth.cos(pos * SPEED + PI) * speed;
        // animateBristle (additive xRot), front=bristle2, middle=bristle1, bottom=bristle0
        this.frontBristle.xRot += flow * 0.6F + 0.1F * Mth.sin(ageInTicks * 0.4F);
        this.middleBristle.xRot += flow * 1.2F + 0.1F * Mth.sin(ageInTicks * 0.2F);
        this.bottomBristle.xRot += flow * 1.3F + 0.05F * Mth.sin(ageInTicks * -0.4F);
    }
}
