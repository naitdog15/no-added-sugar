package com.temog.notminelegacy.noaddedsugar.compat.quark;

import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraftforge.client.event.EntityRenderersEvent;

import org.violetmoon.quark.content.mobs.client.render.entity.FoxhoundRenderer;
import org.violetmoon.quark.content.mobs.module.FoxhoundModule;

/**
 * Quark Foxhound client compat: attaches the {@link FoxhoundArmorLayer} to the Foxhound renderer via the
 * Forge {@code AddLayers} event. Referenced only behind a {@code ModList.isLoaded("quark")} guard in
 * {@code NoAddedSugarClient}, so this Quark-typed class loads only when Quark is present.
 */
public final class QuarkFoxhoundCompat {

    private QuarkFoxhoundCompat() {
    }

    public static void addArmorLayer(EntityRenderersEvent.AddLayers event) {
        LivingEntityRenderer<?, ?> renderer = event.getRenderer(FoxhoundModule.foxhoundType);
        if (renderer instanceof FoxhoundRenderer foxhoundRenderer) {
            foxhoundRenderer.addLayer(new FoxhoundArmorLayer(foxhoundRenderer));
        }
    }
}
