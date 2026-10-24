package com.temog.notminelegacy.noaddedsugar.client;

import com.mojang.logging.LogUtils;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Cow;
import net.minecraftforge.fml.ModList;

import org.slf4j.Logger;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Cow counterpart of {@link PigVariantResolver}: resolves the baby cow texture from whichever
 * variant-providing mods are present (Building Bridges / Vanilla Backport / Quark), with the same
 * graceful degradation. All access is reflective so this module has no hard dependency on any of them.
 *
 * <p>Unlike the pig resolver there is no {@code resolveSoundVariant}: cows have no baby-specific
 * sounds in vanilla, and Building Bridges' {@code CowSoundMixin} already applies the warm/cold sound
 * filter to all cows (adults and babies alike), so the baby cow needs no sound handling here.
 */
public final class CowVariantResolver {

    private static final Logger LOGGER = LogUtils.getLogger();

    private static final ResourceLocation VANILLA_COW =
            new ResourceLocation("minecraft", "textures/entity/cow/cow.png");

    private static volatile boolean initialized;
    private static boolean buildingBridgesPresent;
    private static boolean vanillaBackportPresent;
    private static boolean quarkPresent;

    private static Method bbGetCombinedCowTexture;     // VariantCombinerHelper.getCombinedCowTexture(Cow)
    private static Method vbGetHolder;                 // VariantDataHolder.getHolder(Entity) -> Optional
    private static Method vbGetVariant;                // holder.getVariantData() -> Optional
    private static Method vbAsset;                     // ModelAndTexture.asset()
    private static Method vbPath;                      // ClientAsset.path()
    private static final Map<Class<?>, Method> VB_MODEL_AND_TEXTURE = new ConcurrentHashMap<>();
    private static Method quarkGetCowTexture;          // VariantAnimalTexturesModule$Client.getCowTexture(Cow)

    private CowVariantResolver() {}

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
                bbGetCombinedCowTexture = combiner.getMethod("getCombinedCowTexture", Cow.class);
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
                quarkGetCowTexture = quarkClient.getMethod("getCowTexture", Cow.class);
            } catch (Throwable t) {
                quarkPresent = false;
                LOGGER.debug("[NoAddedSugar] Quark variant textures unavailable", t);
            }
        }

        LOGGER.info("[NoAddedSugar] Cow variant sources — BuildingBridges:{}, VanillaBackport:{}, Quark:{}",
                buildingBridgesPresent, vanillaBackportPresent, quarkPresent);
    }

    /** Whether any variant source warranting a baby model/texture is present (VB or Quark). */
    public static boolean hasVariantSource() {
        init();
        return vanillaBackportPresent || quarkPresent;
    }

    /** Baby texture for this cow, or {@code null} when no variant source is present. */
    public static ResourceLocation resolveBabyTexture(Cow cow) {
        init();
        if (!(vanillaBackportPresent || quarkPresent)) {
            return null;
        }
        return CowBabyTextures.forAdult(resolveAdultTexture(cow));
    }

    private static ResourceLocation resolveAdultTexture(Cow cow) {
        if (buildingBridgesPresent) {
            ResourceLocation combined = invokeStatic(bbGetCombinedCowTexture, cow);
            if (combined != null) {
                return combined;
            }
        }
        ResourceLocation vbTexture = vanillaBackportPresent ? vanillaBackportTexture(cow) : null;
        if (vbTexture != null && !vbTexture.equals(VANILLA_COW)) {
            return vbTexture;
        }
        ResourceLocation quarkTexture = quarkPresent ? invokeStatic(quarkGetCowTexture, cow) : null;
        if (quarkTexture != null) {
            return quarkTexture;
        }
        return vbTexture;
    }

    private static ResourceLocation invokeStatic(Method method, Cow cow) {
        if (method == null) {
            return null;
        }
        try {
            return (ResourceLocation) method.invoke(null, cow);
        } catch (Throwable t) {
            return null;
        }
    }

    private static ResourceLocation vanillaBackportTexture(Cow cow) {
        try {
            Object holder = unwrapOptional(vbGetHolder.invoke(null, cow));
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
