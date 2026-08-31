package com.temog.notminelegacy.noaddedsugar.client;

import com.temog.notminelegacy.noaddedsugar.NoAddedSugar;

import net.minecraft.resources.ResourceLocation;

import java.util.Map;

/**
 * Maps the <em>adult</em> pig texture chosen by the existing variant chain
 * (Building Bridges' {@code VariantCombinerHelper}, which already folds in Quark
 * herd variants, Vanilla Backport biome variants, and Remnant Stars ritual
 * overrides) onto the matching <em>baby</em> texture shipped by this module.
 *
 * <p>The three temperature babies (temperate/warm/cold) are the exact new-vanilla
 * 32x32 baby textures; the three Quark babies (sooty/patchy/cream) are remapped from
 * Quark's adult variant art onto the new baby UV layout.
 */
public final class PigBabyTextures {

    private static ResourceLocation baby(String name) {
        return new ResourceLocation(NoAddedSugar.MODID, "textures/entity/pig/" + name + ".png");
    }

    /** Temperate / vanilla / Quark "classic" pig. Also the fallback for anything unrecognised. */
    public static final ResourceLocation TEMPERATE_BABY = baby("pig_temperate_baby");
    public static final ResourceLocation WARM_BABY      = baby("pig_warm_baby");
    public static final ResourceLocation COLD_BABY      = baby("pig_cold_baby");
    public static final ResourceLocation SOOTY_BABY     = baby("pig_sooty_baby");
    public static final ResourceLocation PATCHY_BABY     = baby("pig_patchy_baby");
    public static final ResourceLocation CREAM_BABY     = baby("pig_cream_baby");

    /** Adult texture (as returned by the variant chain) -> baby texture. */
    private static final Map<ResourceLocation, ResourceLocation> ADULT_TO_BABY = Map.of(
            new ResourceLocation("minecraft", "textures/entity/pig/pig.png"),       TEMPERATE_BABY,
            new ResourceLocation("minecraft", "textures/entity/pig/warm_pig.png"),  WARM_BABY,
            new ResourceLocation("minecraft", "textures/entity/pig/cold_pig.png"),  COLD_BABY,
            new ResourceLocation("quark", "textures/model/entity/variants/pig1.png"), SOOTY_BABY,
            new ResourceLocation("quark", "textures/model/entity/variants/pig2.png"), PATCHY_BABY,
            new ResourceLocation("quark", "textures/model/entity/variants/pig3.png"), CREAM_BABY
    );

    private PigBabyTextures() {}

    /**
     * Returns the baby texture matching the given adult texture, falling back to the
     * temperate baby for {@code null} or any unmapped value.
     */
    public static ResourceLocation forAdult(ResourceLocation adultTexture) {
        if (adultTexture == null) {
            return TEMPERATE_BABY;
        }
        return ADULT_TO_BABY.getOrDefault(adultTexture, TEMPERATE_BABY);
    }
}
