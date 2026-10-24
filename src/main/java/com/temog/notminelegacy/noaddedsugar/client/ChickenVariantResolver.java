package com.temog.notminelegacy.noaddedsugar.client;

import com.mojang.logging.LogUtils;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraftforge.fml.ModList;

import org.slf4j.Logger;

import java.lang.reflect.Method;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Chicken counterpart of {@link PigVariantResolver}: resolves the baby chicken texture and (for warm/
 * cold Vanilla Backport variants) the sound variant, from whichever of Building Bridges / Vanilla
 * Backport / Quark are present. All access is reflective (no hard dependency on any of them).
 */
public final class ChickenVariantResolver {

    private static final Logger LOGGER = LogUtils.getLogger();

    private static final ResourceLocation VANILLA_CHICKEN =
            new ResourceLocation("minecraft", "textures/entity/chicken.png");

    private static volatile boolean initialized;
    private static boolean buildingBridgesPresent;
    private static boolean vanillaBackportPresent;
    private static boolean quarkPresent;

    private static Method bbGetCombinedChickenTexture;  // VariantCombinerHelper.getCombinedChickenTexture(Chicken)
    private static Method vbGetHolder;
    private static Method vbGetVariant;
    private static Method vbAsset;
    private static Method vbPath;
    private static final Map<Class<?>, Method> VB_MODEL_AND_TEXTURE = new ConcurrentHashMap<>();
    private static Method quarkGetChickenTexture;        // VariantAnimalTexturesModule$Client.getChickenTexture(Chicken)

    private ChickenVariantResolver() {}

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
                bbGetCombinedChickenTexture = combiner.getMethod("getCombinedChickenTexture", Chicken.class);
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
                quarkGetChickenTexture = quarkClient.getMethod("getChickenTexture", Chicken.class);
            } catch (Throwable t) {
                quarkPresent = false;
                LOGGER.debug("[NoAddedSugar] Quark variant textures unavailable", t);
            }
        }

        LOGGER.info("[NoAddedSugar] Chicken variant sources — BuildingBridges:{}, VanillaBackport:{}, Quark:{}",
                buildingBridgesPresent, vanillaBackportPresent, quarkPresent);
    }

    /** Whether any variant source warranting a baby model/texture is present (VB or Quark). */
    public static boolean hasVariantSource() {
        init();
        return vanillaBackportPresent || quarkPresent;
    }

    /** Baby texture for this chicken, or {@code null} when no variant source is present. */
    public static ResourceLocation resolveBabyTexture(Chicken chicken) {
        init();
        if (!(vanillaBackportPresent || quarkPresent)) {
            return null;
        }
        return ChickenBabyTextures.forAdult(resolveAdultTexture(chicken));
    }

    /** Vanilla Backport biome sound-variant (warm/cold get Building Bridges' pitch/volume treatment). */
    public enum SoundVariant { TEMPERATE, WARM, COLD }

    public static SoundVariant resolveSoundVariant(Chicken chicken) {
        init();
        if (!vanillaBackportPresent) {
            return SoundVariant.TEMPERATE;
        }
        ResourceLocation vbTexture = vanillaBackportTexture(chicken);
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

    private static ResourceLocation resolveAdultTexture(Chicken chicken) {
        if (buildingBridgesPresent) {
            ResourceLocation combined = invokeStatic(bbGetCombinedChickenTexture, chicken);
            if (combined != null) {
                return combined;
            }
        }
        ResourceLocation vbTexture = vanillaBackportPresent ? vanillaBackportTexture(chicken) : null;
        if (vbTexture != null && !vbTexture.equals(VANILLA_CHICKEN)) {
            return vbTexture;
        }
        ResourceLocation quarkTexture = quarkPresent ? invokeStatic(quarkGetChickenTexture, chicken) : null;
        if (quarkTexture != null) {
            return quarkTexture;
        }
        return vbTexture;
    }

    private static ResourceLocation invokeStatic(Method method, Chicken chicken) {
        if (method == null) {
            return null;
        }
        try {
            return (ResourceLocation) method.invoke(null, chicken);
        } catch (Throwable t) {
            return null;
        }
    }

    private static ResourceLocation vanillaBackportTexture(Chicken chicken) {
        try {
            Object holder = unwrapOptional(vbGetHolder.invoke(null, chicken));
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
