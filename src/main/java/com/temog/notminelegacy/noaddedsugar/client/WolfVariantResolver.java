package com.temog.notminelegacy.noaddedsugar.client;

import com.mojang.logging.LogUtils;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraftforge.fml.ModList;

import org.slf4j.Logger;

import java.lang.reflect.Method;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Resolves the baby wolf (puppy) texture, composing with Vanilla Backport's wolf-variant system.
 *
 * <p>1.20.1 has a single wolf skin; Vanilla Backport backports the 8 coat variants (ashen, black,
 * chestnut, rusty, snowy, spotted, striped, woods) plus the default (pale), each in wild/angry/tame
 * states. 26.x ships baby textures for all 27 combinations (named {@code wolf_<variant>_<state>_baby}).
 * We read VB's chosen variant reflectively (so there is no hard VB dependency — wolves still get the
 * default {@code wolf_baby} when VB is absent) and map the adult texture path to its {@code _baby}
 * sibling under our namespace.
 *
 * <p>The adult path VB produces ({@code minecraft:textures/entity/wolf/wolf_ashen_tame.png}, etc.)
 * maps 1:1 to {@code noaddedsugar:textures/entity/wolf/wolf_ashen_tame_baby.png}.
 */
public final class WolfVariantResolver {

    private static final Logger LOGGER = LogUtils.getLogger();

    private static final String WOLF_TEX_PREFIX = "textures/entity/wolf/";

    private static volatile boolean initialized;
    private static boolean vanillaBackportPresent;

    // Vanilla Backport: VariantDataHolder.getHolder(Entity) -> Optional -> vb$getVariant() (a WolfVariant)
    private static Method vbGetHolder;
    private static Method vbGetVariant;
    private static Method clientAssetPath;
    // Resolved lazily from the runtime WolfVariant / AssetInfo classes.
    private static final java.util.Map<Class<?>, Method> ASSET_INFO = new ConcurrentHashMap<>();
    private static final java.util.Map<Class<?>, Method[]> ASSET_STATES = new ConcurrentHashMap<>();

    /** The 27 baby stems we ship (9 coats × wild/angry/tame). */
    private static final Set<String> KNOWN_STEMS = buildStems();

    private WolfVariantResolver() {
    }

    private static Set<String> buildStems() {
        Set<String> stems = new HashSet<>();
        String[] coats = {"", "_ashen", "_black", "_chestnut", "_rusty", "_snowy", "_spotted", "_striped", "_woods"};
        String[] states = {"", "_angry", "_tame"};
        for (String coat : coats) {
            for (String state : states) {
                stems.add("wolf" + coat + state);
            }
        }
        return stems;
    }

    private static synchronized void init() {
        if (initialized) {
            return;
        }
        initialized = true;
        ModList modList = ModList.get();
        vanillaBackportPresent = modList != null && modList.isLoaded("vanillabackport");
        if (vanillaBackportPresent) {
            try {
                Class<?> variantHolder = Class.forName(
                        "com.blackgear.vanillabackport.common.api.modules.mob_variant.VariantDataHolder");
                vbGetHolder = variantHolder.getMethod("getHolder", net.minecraft.world.entity.Entity.class);
                vbGetVariant = variantHolder.getMethod("getVariantData");
                Class<?> clientAsset = Class.forName(
                        "com.blackgear.vanillabackport.common.api.modules.mob_variant.ClientAsset");
                clientAssetPath = clientAsset.getMethod("path");
            } catch (Throwable t) {
                vanillaBackportPresent = false;
                LOGGER.debug("[NoAddedSugar] Vanilla Backport wolf-variant API unavailable", t);
            }
        }
        LOGGER.info("[NoAddedSugar] Wolf variant source — VanillaBackport:{}", vanillaBackportPresent);
    }

    /** The baby texture for this wolf — always non-null (default {@code wolf_baby} at minimum). */
    public static ResourceLocation resolveBabyTexture(Wolf wolf) {
        init();
        ResourceLocation adult = vanillaBackportPresent ? vanillaBackportTexture(wolf) : null;
        if (adult == null) {
            adult = vanillaAdult(wolf);
        }
        ResourceLocation baby = mapToBaby(adult);
        return baby != null ? baby : mapToBaby(vanillaAdult(wolf));
    }

    private static ResourceLocation vanillaAdult(Wolf wolf) {
        String stem = wolf.isTame() ? "wolf_tame" : (wolf.isAngry() ? "wolf_angry" : "wolf");
        return new ResourceLocation("minecraft", WOLF_TEX_PREFIX + stem + ".png");
    }

    private static ResourceLocation mapToBaby(ResourceLocation adult) {
        if (adult == null) {
            return null;
        }
        String path = adult.getPath();
        if (!path.startsWith(WOLF_TEX_PREFIX) || !path.endsWith(".png")) {
            return null;
        }
        String stem = path.substring(WOLF_TEX_PREFIX.length(), path.length() - ".png".length());
        if (!KNOWN_STEMS.contains(stem)) {
            return null;
        }
        return new ResourceLocation("noaddedsugar", WOLF_TEX_PREFIX + stem + "_baby.png");
    }

    private static ResourceLocation vanillaBackportTexture(Wolf wolf) {
        try {
            Object holder = unwrapOptional(vbGetHolder.invoke(null, wolf));
            if (holder == null) {
                return null;
            }
            Object variant = unwrapOptional(vbGetVariant.invoke(holder));
            if (variant == null) {
                return null;
            }
            Method assetInfoMethod = ASSET_INFO.computeIfAbsent(variant.getClass(), cls -> {
                try {
                    return cls.getMethod("assetInfo");
                } catch (Throwable t) {
                    return null;
                }
            });
            if (assetInfoMethod == null) {
                return null;
            }
            Object assetInfo = assetInfoMethod.invoke(variant);
            if (assetInfo == null) {
                return null;
            }
            Method[] states = ASSET_STATES.computeIfAbsent(assetInfo.getClass(), cls -> {
                try {
                    return new Method[]{cls.getMethod("wild"), cls.getMethod("angry"), cls.getMethod("tame")};
                } catch (Throwable t) {
                    return null;
                }
            });
            if (states == null) {
                return null;
            }
            Object asset = wolf.isTame() ? states[2].invoke(assetInfo)
                    : (wolf.isAngry() ? states[1].invoke(assetInfo) : states[0].invoke(assetInfo));
            if (asset == null) {
                return null;
            }
            return (ResourceLocation) clientAssetPath.invoke(asset);
        } catch (Throwable t) {
            return null;
        }
    }

    /** VB 1.2.x variant accessors return Optional; unwrap reflectively (null when empty). */
    private static Object unwrapOptional(Object value) {
        return value instanceof java.util.Optional<?> opt ? opt.orElse(null) : value;
    }
}
