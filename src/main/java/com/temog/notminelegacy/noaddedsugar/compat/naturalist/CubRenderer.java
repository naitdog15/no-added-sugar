package com.temog.notminelegacy.noaddedsugar.compat.naturalist;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.starfish_studios.naturalist.common.entity.Bear;
import com.temog.notminelegacy.buildingbridges.compat.naturalist.IBearTameCompanion;
import com.temog.notminelegacy.noaddedsugar.client.model.BabyBearModel;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.util.Mth;

import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

/**
 * GeckoLib renderer for Naturalist bear cubs.
 *
 * <p>The adult {@code BearRenderer} is a GeckoLib {@code GeoEntityRenderer} driven by the Bear
 * entity's own animation controllers. For baby bears, {@code BearBabyRenderMixin} cancels that
 * render and calls {@link #renderBaby} here instead. This renderer uses the same Bear entity's
 * GeckoLib animation state (eat/walk/sit/sniff/sleep controllers), but with {@link BabyBearModel}
 * pointing at the cub-proportioned geo and animation files — so every state the adult responds to
 * drives the matching cub animation automatically.
 *
 * <p>{@link #renderRecursively} intercepts the {@code rightItem} bone (defined in the geo near the
 * snout) to render the bear's held food item there while eating — matching the adult's behaviour.
 */
public class CubRenderer extends GeoEntityRenderer<Bear> {

    private static CubRenderer instance;

    public CubRenderer(EntityRendererProvider.Context context) {
        super(context, new BabyBearModel());
        this.shadowRadius = 0.4F;
        this.addRenderLayer(new CubHeldItemLayer(this));
        this.addRenderLayer(new CubHoneyOverlayLayer<>(this));
    }

    /** Clear the cached renderer so the next render re-bakes from current resources. */
    public static void invalidate() {
        instance = null;
    }

    /** Render a baby bear with the cub GeckoLib model, lazily building the renderer. */
    public static void renderBaby(Bear bear, float entityYaw, float partialTick,
                                   PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        CubRenderer renderer = instance;
        if (renderer == null) {
            Minecraft mc = Minecraft.getInstance();
            renderer = instance = new CubRenderer(new EntityRendererProvider.Context(
                    mc.getEntityRenderDispatcher(), mc.getItemRenderer(), mc.getBlockRenderer(),
                    mc.getEntityRenderDispatcher().getItemInHandRenderer(), mc.getResourceManager(),
                    mc.getEntityModels(), mc.font));
        }
        renderer.render(bear, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    /**
     * Drives limb rotations directly from {@code bear.walkAnimation} — the same
     * limbSwing/limbSwingAmount source that {@code BabyPolarBearModel.setupAnim} uses —
     * so legs only move when the cub is actually walking and stop the instant it does.
     * The 3× position multiplier gives the same short, quick baby-step cadence as the
     * NAS polar bear cub. Skipped for sit/sleep states so those JSON poses aren't disrupted,
     * and skipped on re-render passes (honey overlay layer) to avoid double-application.
     *
     * <p>The held food item is drawn by {@link CubHeldItemLayer} (a render layer), NOT inline
     * here — inline {@code renderStatic} left the model's vertex batch switched out mid-chew.
     */
    @Override
    public void renderRecursively(PoseStack poseStack, Bear bear, GeoBone bone,
                                   RenderType renderType, MultiBufferSource bufferSource,
                                   VertexConsumer buffer, boolean isReRender, float partialTick,
                                   int packedLight, int packedOverlay,
                                   float red, float green, float blue, float alpha) {
        // Skip the walk-swing while scavenging a hive: BabyBearModel.setCustomAnimations poses the
        // arms for the right-paw fetch, and this runs AFTER it — even a near-zero stationary swing
        // would overwrite right_arm back toward 0 and kill the scoop. (Eating is already covered by
        // the !isSitting guard since eating bears sit; raiding bears stand, so guard it explicitly.)
        boolean raiding = bear instanceof IBearTameCompanion t && t.buildingbridges$isRaiding();
        if (!isReRender && !bear.isSitting() && !bear.isSleeping() && !raiding) {
            String n = bone.getName();
            if ("right_arm".equals(n) || "left_arm".equals(n)
                    || "right_leg".equals(n) || "left_leg".equals(n)) {
                float phase     = bear.walkAnimation.position(partialTick) * 3.0F * 0.6662F;
                float amplitude = 1.4F * bear.walkAnimation.speed(partialTick);
                // Diagonal gait: right_arm/left_leg in phase, left_arm/right_leg offset by π
                boolean primary = "right_arm".equals(n) || "left_leg".equals(n);
                bone.setRotX(Mth.cos(primary ? phase : phase + Mth.PI) * amplitude);
            }
        }
        super.renderRecursively(poseStack, bear, bone, renderType, bufferSource,
                buffer, isReRender, partialTick, packedLight, packedOverlay,
                red, green, blue, alpha);
    }
}
