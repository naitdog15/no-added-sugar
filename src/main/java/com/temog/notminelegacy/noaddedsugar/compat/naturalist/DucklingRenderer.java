package com.temog.notminelegacy.noaddedsugar.compat.naturalist;

import com.mojang.blaze3d.vertex.PoseStack;
import com.starfish_studios.naturalist.common.entity.Duck;
import com.temog.notminelegacy.noaddedsugar.client.NoAddedSugarClient;
import com.temog.notminelegacy.noaddedsugar.client.model.BabyDuckModel;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

/**
 * A tiny vanilla-style {@link MobRenderer} for Naturalist's baby ducks. Naturalist's Duck is a GeckoLib
 * mob ({@code DuckRenderer extends GeoEntityRenderer}); to give ducklings the bespoke chick-like
 * {@link BabyDuckModel} instead of the scaled-down adult geo, the gated {@code DuckBabyRenderMixin}
 * delegates baby rendering here and cancels the GeckoLib path. Reusing a real {@code MobRenderer} means
 * the standard scaffolding (body rotation, baby {@code young} flag, nameplate, leash, lighting) all work
 * without re-implementing it.
 *
 * <p>This class references the Naturalist {@code Duck} type, so it is only ever loaded from the mixin —
 * which {@code NoAddedSugarMixinPlugin} applies only when {@code naturalist} is present. The instance is
 * built lazily from the live {@link Minecraft} context on first baby render (no Context is available at
 * registration time for an entity type we don't own).
 */
public class DucklingRenderer extends MobRenderer<Duck, BabyDuckModel<Duck>> {

    private static final ResourceLocation DUCKLING =
            new ResourceLocation("noaddedsugar", "textures/entity/duck/duckling.png");

    private static DucklingRenderer instance;

    public DucklingRenderer(EntityRendererProvider.Context context) {
        super(context, new BabyDuckModel<>(context.bakeLayer(NoAddedSugarClient.DUCK_BABY)), 0.25F);
    }

    @Override
    public ResourceLocation getTextureLocation(Duck duck) {
        return DUCKLING;
    }

    /** Clear the cached renderer so the next render re-bakes from the current EntityModelSet. */
    public static void invalidate() {
        instance = null;
    }

    /** Render a baby duck with the duckling model, lazily building (and caching) the helper renderer. */
    public static void renderBaby(Duck duck, float entityYaw, float partialTick,
                                  PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        DucklingRenderer renderer = instance;
        if (renderer == null) {
            Minecraft mc = Minecraft.getInstance();
            renderer = instance = new DucklingRenderer(new EntityRendererProvider.Context(
                    mc.getEntityRenderDispatcher(), mc.getItemRenderer(), mc.getBlockRenderer(),
                    mc.getEntityRenderDispatcher().getItemInHandRenderer(), mc.getResourceManager(),
                    mc.getEntityModels(), mc.font));
        }
        renderer.render(duck, entityYaw, partialTick, poseStack, buffer, packedLight);
    }
}
