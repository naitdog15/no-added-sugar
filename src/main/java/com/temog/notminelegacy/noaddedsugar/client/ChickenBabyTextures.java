package com.temog.notminelegacy.noaddedsugar.client;

import com.temog.notminelegacy.noaddedsugar.NoAddedSugar;

import net.minecraft.resources.ResourceLocation;

import java.util.Map;

/**
 * Maps the <em>adult</em> chicken texture chosen by the existing variant chain (Building Bridges'
 * {@code VariantCombinerHelper.getCombinedChickenTexture}) onto the matching <em>baby</em> texture.
 *
 * <p>Three temperature babies (temperate/warm/cold) are the new-vanilla 16x16 baby textures; the six
 * Quark babies (amber/bronzed/midnight/bantam/speckled/russet) are recoloured from Quark's adult
 * chicken art. All baby chicken textures are 16x16 (the chicken baby sheet is the smallest).
 */
public final class ChickenBabyTextures {

    private static ResourceLocation baby(String name) {
        return new ResourceLocation(NoAddedSugar.MODID, "textures/entity/chicken/" + name + ".png");
    }

    /** Temperate / vanilla / Quark "classic" chicken. Also the fallback. */
    public static final ResourceLocation TEMPERATE_BABY = baby("chicken_temperate_baby");
    public static final ResourceLocation WARM_BABY      = baby("chicken_warm_baby");
    public static final ResourceLocation COLD_BABY      = baby("chicken_cold_baby");
    public static final ResourceLocation AMBER_BABY     = baby("chicken_amber_baby");
    public static final ResourceLocation BRONZED_BABY   = baby("chicken_bronzed_baby");
    public static final ResourceLocation MIDNIGHT_BABY  = baby("chicken_midnight_baby");
    public static final ResourceLocation BANTAM_BABY    = baby("chicken_bantam_baby");
    public static final ResourceLocation SPECKLED_BABY  = baby("chicken_speckled_baby");
    public static final ResourceLocation RUSSET_BABY    = baby("chicken_russet_baby");

    /** Adult texture (as returned by the variant chain) -> baby texture. */
    private static final Map<ResourceLocation, ResourceLocation> ADULT_TO_BABY = Map.ofEntries(
            Map.entry(new ResourceLocation("minecraft", "textures/entity/chicken.png"), TEMPERATE_BABY),
            Map.entry(new ResourceLocation("minecraft", "textures/entity/chicken/warm_chicken.png"), WARM_BABY),
            Map.entry(new ResourceLocation("minecraft", "textures/entity/chicken/cold_chicken.png"), COLD_BABY),
            Map.entry(new ResourceLocation("quark", "textures/model/entity/variants/chicken1.png"), AMBER_BABY),
            Map.entry(new ResourceLocation("quark", "textures/model/entity/variants/chicken2.png"), BRONZED_BABY),
            Map.entry(new ResourceLocation("quark", "textures/model/entity/variants/chicken3.png"), MIDNIGHT_BABY),
            Map.entry(new ResourceLocation("quark", "textures/model/entity/variants/chicken4.png"), BANTAM_BABY),
            Map.entry(new ResourceLocation("quark", "textures/model/entity/variants/chicken5.png"), SPECKLED_BABY),
            Map.entry(new ResourceLocation("quark", "textures/model/entity/variants/chicken6.png"), RUSSET_BABY)
    );

    private ChickenBabyTextures() {}

    /** Baby texture for the given adult texture; temperate fallback for null/unmapped. */
    public static ResourceLocation forAdult(ResourceLocation adultTexture) {
        if (adultTexture == null) {
            return TEMPERATE_BABY;
        }
        return ADULT_TO_BABY.getOrDefault(adultTexture, TEMPERATE_BABY);
    }
}
