package com.temog.notminelegacy.noaddedsugar.client;

import com.mojang.logging.LogUtils;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Pig;
import net.minecraftforge.fml.ModList;

import org.slf4j.Logger;

import java.lang.reflect.Method;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Resolves the baby pig texture from whichever variant-providing mods are present.
 *
 * <p>The three providers are independent optional dependencies; this resolves them with
 * graceful degradation:
 * <ul>
 *   <li><b>Building Bridges</b> present → use its {@code VariantCombinerHelper}, which already
 *       folds in Vanilla Backport biome variants, Quark herd variants, and Remnant Stars ritual
 *       overrides (and locks textures per entity).</li>
 *   <li>Building Bridges absent → fall back to <b>Vanilla Backport</b>'s biome variant (warm/cold)
 *       when it is non-temperate, otherwise <b>Quark</b>'s variant; otherwise temperate.</li>
 *   <li>Neither Vanilla Backport nor Quark present → no variant source, so no baby model/texture
 *       is applied (the pig renders vanilla). Building Bridges alone provides no variants.</li>
 * </ul>
 *
 * <p>All access is reflective so this module has no hard dependency on any of the three —
 * mirroring how {@code VariantCombinerHelper} itself talks to VB/Quark.
 */
public final class PigVariantResolver {

    private static final Logger LOGGER = LogUtils.getLogger();

    private static final ResourceLocation VANILLA_PIG =
            new ResourceLocation("minecraft", "textures/entity/pig/pig.png");

    private static volatile boolean initialized;
    private static boolean buildingBridgesPresent;
    private static boolean vanillaBackportPresent;
    private static boolean quarkPresent;

    // Building Bridges: VariantCombinerHelper.getCombinedPigTexture(Pig)
    private static Method bbGetCombinedPigTexture;
    // Vanilla Backport: VariantDataHolder.getHolder(Entity) -> Optional -> vb$getVariant() -> modelAndTexture().asset().path()
    private static Method vbGetHolder;
    private static Method vbGetVariant;
    private static Method vbAsset;
    private static Method vbPath;
    private static final Map<Class<?>, Method> VB_MODEL_AND_TEXTURE = new ConcurrentHashMap<>();
    // Quark: VariantAnimalTexturesModule$Client.getPigTexture(Pig)
    private static Method quarkGetPigTexture;

    private PigVariantResolver() {}

    private static synchronized void init() {
        if (initialized) {
            return;
        }
        initialized = true;
        ModList modList = ModList.get();
        buildingBridgesPresent = modList != null && modList.isLoaded("buildingbridges");
        vanillaBackportPresent = modList != null && modList.isLoaded("vanillabackport");
        quarkPresent = modList != null && modList.isLoaded("quark");

        if (buildingBridgesPresent) {
            try {
                Class<?> combiner = Class.forName(
                        "com.temog.notminelegacy.buildingbridges.client.VariantCombinerHelper");
                bbGetCombinedPigTexture = combiner.getMethod("getCombinedPigTexture", Pig.class);
            } catch (Throwable t) {
                buildingBridgesPresent = false;
                LOGGER.debug("[NoAddedSugar] Building Bridges combiner unavailable", t);
            }
        }
        if (vanillaBackportPresent) {
            try {
                Class<?> variantHolder = Class.forName(
                        "com.blackgear.vanillabackport.common.api.modules.mob_variant.VariantDataHolder");
                vbGetHolder = variantHolder.getMethod("getHolder", net.minecraft.world.entity.Entity.class);
                vbGetVariant = variantHolder.getMethod("getVariantData");
                Class<?> modelAndTexture = Class.forName(
                        "com.blackgear.vanillabackport.common.api.modules.mob_variant.ModelAndTexture");
                Class<?> clientAsset = Class.forName(
                        "com.blackgear.vanillabackport.common.api.modules.mob_variant.ClientAsset");
                vbAsset = modelAndTexture.getMethod("asset");
                vbPath = clientAsset.getMethod("path");
            } catch (Throwable t) {
                vanillaBackportPresent = false;
                LOGGER.debug("[NoAddedSugar] Vanilla Backport variant API unavailable", t);
            }
        }
        if (quarkPresent) {
            try {
                Class<?> quarkClient = Class.forName(
                        "org.violetmoon.quark.content.client.module.VariantAnimalTexturesModule$Client");
                quarkGetPigTexture = quarkClient.getMethod("getPigTexture", Pig.class);
            } catch (Throwable t) {
                quarkPresent = false;
                LOGGER.debug("[NoAddedSugar] Quark variant textures unavailable", t);
            }
        }

        LOGGER.info("[NoAddedSugar] Pig variant sources — BuildingBridges:{}, VanillaBackport:{}, Quark:{}",
                buildingBridgesPresent, vanillaBackportPresent, quarkPresent);
    }

    /**
     * Whether any variant source that warrants baby models/textures is present. Building Bridges
     * alone does not count — it only resolves variants supplied by Vanilla Backport or Quark.
     */
    public static boolean hasVariantSource() {
        init();
        return vanillaBackportPresent || quarkPresent;
    }

    /** Vanilla Backport biome sound-variant for a pig. Mirrors Building Bridges' {@code VariantSoundHelper}. */
    public enum SoundVariant { TEMPERATE, WARM, COLD }

    /**
     * The Vanilla Backport biome variant used for sound selection (warm/cold get Building Bridges'
     * pitch/volume treatment; everything else is temperate). Reads only the VB variant — Quark herd
     * textures and ritual overrides do not carry warm/cold sounds, matching the adult sound mixin.
     * Returns {@code TEMPERATE} when VB is absent.
     */
    public static SoundVariant resolveSoundVariant(Pig pig) {
        init();
        if (!vanillaBackportPresent) {
            return SoundVariant.TEMPERATE;
        }
        ResourceLocation vbTexture = vanillaBackportTexture(pig);
        if (vbTexture == null) {
            return SoundVariant.TEMPERATE;
        }
        String path = vbTexture.getPath().toLowerCase(Locale.ROOT);
        if (path.contains("warm")) {
            return SoundVariant.WARM;
        }
        if (path.contains("cold")) {
            return SoundVariant.COLD;
        }
        return SoundVariant.TEMPERATE;
    }

    /**
     * The baby texture for this pig, or {@code null} when no variant source is present (in which
     * case the baby should render as vanilla — no model/texture swap).
     */
    public static ResourceLocation resolveBabyTexture(Pig pig) {
        init();
        if (!(vanillaBackportPresent || quarkPresent)) {
            return null;
        }
        return PigBabyTextures.forAdult(resolveAdultTexture(pig));
    }

    private static ResourceLocation resolveAdultTexture(Pig pig) {
        // Preferred resolver: Building Bridges combines VB + Quark herd + ritual overrides.
        if (buildingBridgesPresent) {
            ResourceLocation combined = invokeStatic(bbGetCombinedPigTexture, pig);
            if (combined != null) {
                return combined;
            }
        }
        // Fallback (no Building Bridges): Vanilla Backport biome variant wins when non-temperate.
        ResourceLocation vbTexture = vanillaBackportPresent ? vanillaBackportTexture(pig) : null;
        if (vbTexture != null && !vbTexture.equals(VANILLA_PIG)) {
            return vbTexture;
        }
        // Then Quark's variant texture.
        ResourceLocation quarkTexture = quarkPresent ? invokeStatic(quarkGetPigTexture, pig) : null;
        if (quarkTexture != null) {
            return quarkTexture;
        }
        // Else temperate (VB's vanilla texture, or null which PigBabyTextures maps to temperate).
        return vbTexture;
    }

    private static ResourceLocation invokeStatic(Method method, Pig pig) {
        if (method == null) {
            return null;
        }
        try {
            return (ResourceLocation) method.invoke(null, pig);
        } catch (Throwable t) {
            return null;
        }
    }

    private static ResourceLocation vanillaBackportTexture(Pig pig) {
        try {
            Object holder = unwrapOptional(vbGetHolder.invoke(null, pig));
            if (holder == null) {
                return null;
            }
            Object variant = unwrapOptional(vbGetVariant.invoke(holder));
            if (variant == null) {
                return null;
            }
            Method modelAndTexture = VB_MODEL_AND_TEXTURE.computeIfAbsent(variant.getClass(), cls -> {
                try {
                    return cls.getMethod("modelAndTexture");
                } catch (Throwable t) {
                    return null;
                }
            });
            if (modelAndTexture == null) {
                return null;
            }
            Object mat = modelAndTexture.invoke(variant);
            Object asset = vbAsset.invoke(mat);
            return (ResourceLocation) vbPath.invoke(asset);
        } catch (Throwable t) {
            return null;
        }
    }

    /** VB 1.2.x variant accessors return Optional; unwrap reflectively (null when empty). */
    private static Object unwrapOptional(Object value) {
        return value instanceof java.util.Optional<?> opt ? opt.orElse(null) : value;
    }
}
