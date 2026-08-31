package com.temog.notminelegacy.noaddedsugar.client;

import com.temog.notminelegacy.noaddedsugar.NoAddedSugar;

import net.minecraft.resources.ResourceLocation;

import java.util.Map;

/**
 * Maps the <em>adult</em> cow texture chosen by the existing variant chain (Building Bridges'
 * {@code VariantCombinerHelper.getCombinedCowTexture}, which folds in Quark herd variants, Vanilla
 * Backport biome variants, and Remnant Stars ritual overrides) onto the matching <em>baby</em>
 * texture shipped by this module.
 *
 * <p>The three temperature babies (temperate/warm/cold) are the new-vanilla 64x64 baby textures;
 * the four Quark babies (brindled/piebald/umbra/holstein) are remapped from Quark's adult cow art
 * onto the new baby UV layout. All cow baby textures are 64x64 (unlike pig babies which are 32x32).
 */
public final class CowBabyTextures {

    private static ResourceLocation baby(String name) {
        return new ResourceLocation(NoAddedSugar.MODID, "textures/entity/cow/" + name + ".png");
    }

    /** Temperate / vanilla / Quark "classic" cow. Also the fallback for anything unrecognised. */
    public static final ResourceLocation TEMPERATE_BABY = baby("cow_temperate_baby");
    public static final ResourceLocation WARM_BABY      = baby("cow_warm_baby");
    public static final ResourceLocation COLD_BABY      = baby("cow_cold_baby");
    public static final ResourceLocation BRINDLED_BABY  = baby("cow_brindled_baby");
    public static final ResourceLocation PIEBALD_BABY   = baby("cow_piebald_baby");
    public static final ResourceLocation UMBRA_BABY     = baby("cow_umbra_baby");
    public static final ResourceLocation HOLSTEIN_BABY  = baby("cow_holstein_baby");

    /** Adult texture (as returned by the variant chain) -> baby texture. */
    private static final Map<ResourceLocation, ResourceLocation> ADULT_TO_BABY = Map.of(
            new ResourceLocation("minecraft", "textures/entity/cow/cow.png"),       TEMPERATE_BABY,
            new ResourceLocation("minecraft", "textures/entity/cow/warm_cow.png"),  WARM_BABY,
            new ResourceLocation("minecraft", "textures/entity/cow/cold_cow.png"),  COLD_BABY,
            new ResourceLocation("quark", "textures/model/entity/variants/cow1.png"), BRINDLED_BABY,
            new ResourceLocation("quark", "textures/model/entity/variants/cow2.png"), PIEBALD_BABY,
            new ResourceLocation("quark", "textures/model/entity/variants/cow3.png"), UMBRA_BABY,
            new ResourceLocation("quark", "textures/model/entity/variants/cow4.png"), HOLSTEIN_BABY
    );

    private CowBabyTextures() {}

    /**
     * Returns the baby texture matching the given adult texture, falling back to the temperate baby
     * for {@code null} or any unmapped value.
     */
    public static ResourceLocation forAdult(ResourceLocation adultTexture) {
        if (adultTexture == null) {
            return TEMPERATE_BABY;
        }
        return ADULT_TO_BABY.getOrDefault(adultTexture, TEMPERATE_BABY);
    }
}
