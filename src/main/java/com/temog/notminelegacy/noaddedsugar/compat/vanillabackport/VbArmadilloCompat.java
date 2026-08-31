package com.temog.notminelegacy.noaddedsugar.compat.vanillabackport;

import com.temog.notminelegacy.noaddedsugar.client.NoAddedSugarClient;

import net.minecraftforge.client.event.EntityRenderersEvent;

/**
 * Vanilla Backport armadillo client compat: registers + bakes the baby armadillo model layer. References
 * the VB-typed {@link BabyArmadilloModel}, so it is only touched from {@code NoAddedSugarClient} behind a
 * {@code ModList.isLoaded("vanillabackport")} guard — this class (and the VB types it pulls in) load only
 * when Vanilla Backport is present.
 */
public final class VbArmadilloCompat {

    private static BabyArmadilloModel babyModel;

    private VbArmadilloCompat() {
    }

    public static void registerLayer(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(NoAddedSugarClient.ARMADILLO_BABY, BabyArmadilloModel::createBodyLayer);
    }

    public static void bake(EntityRenderersEvent.AddLayers event) {
        babyModel = new BabyArmadilloModel(event.getEntityModels().bakeLayer(NoAddedSugarClient.ARMADILLO_BABY));
    }

    /** The baked baby armadillo model, or {@code null} if VB is absent / not baked yet. */
    public static BabyArmadilloModel model() {
        return babyModel;
    }
}
