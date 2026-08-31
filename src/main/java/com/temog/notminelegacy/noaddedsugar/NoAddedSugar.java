package com.temog.notminelegacy.noaddedsugar;

import com.mojang.logging.LogUtils;
import com.temog.notminelegacy.noaddedsugar.config.NoAddedSugarConfig;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

import org.slf4j.Logger;

/**
 * No Added Sugar — an extension pack for Vanilla Backport that backports the
 * <em>new</em> baby-animal models and per-variant baby textures that the base
 * mod does not yet ship.
 *
 * <p>Vanilla Backport already paints biome-based temperature variants on adult
 * farm animals; Quark paints its own herd variants; Remnant Stars can ritual-force
 * a variant. None of them give baby animals a dedicated model — babies are just the
 * adult model scaled down wearing the adult texture. This module fills that gap,
 * starting with the pig: baby pigs get the bespoke chibi {@code BabyPigModel} and a
 * baby texture matching whichever variant the existing chain selects for them.
 *
 * <p>All rendering hooks are client-side mixins gated on at least one variant source
 * being present (Vanilla Backport or Quark; see {@code NoAddedSugarMixinPlugin}). The
 * baby texture is resolved by {@code PigVariantResolver} with graceful degradation:
 * Building Bridges' combiner when present, otherwise Vanilla Backport / Quark directly.
 * All three are independent optional dependencies.
 */
@Mod(NoAddedSugar.MODID)
public class NoAddedSugar {

    public static final String MODID = "noaddedsugar";
    private static final Logger LOGGER = LogUtils.getLogger();

    @SuppressWarnings("removal")
    public NoAddedSugar() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        NoAddedSugarSounds.register(modEventBus);
        modEventBus.addListener(this::onCommonSetup);
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON,
                NoAddedSugarConfig.SPEC, "noaddedsugar.toml");

        // Variant-source detection (Building Bridges / Vanilla Backport / Quark) is logged
        // lazily by PigVariantResolver on first use; all three are optional.
        LOGGER.info("[NoAddedSugar] Initialized — baby animal models and sounds active");
    }

    /**
     * Registers optional mod-compat event handlers on the Forge bus, guarded so their classes
     * (which reference mod types) only load when those mods are present.
     */
    private void onCommonSetup(net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent event) {
        if (net.minecraftforge.fml.ModList.get().isLoaded("twilightforest")) {
            net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(
                    com.temog.notminelegacy.noaddedsugar.compat.twilightforest.TwilightWolfEvents.class);
        }
        if (net.minecraftforge.fml.ModList.get().isLoaded("naturalist")) {
            net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(
                    com.temog.notminelegacy.noaddedsugar.compat.naturalist.NaturalistDuckBroodEvents.class);
        }
        if (com.temog.notminelegacy.noaddedsugar.compat.aether.AetherCompat.canUsePhygVariants()) {
            net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(
                    com.temog.notminelegacy.noaddedsugar.compat.aether.PhygVariantEvents.class);
            LOGGER.info("[NoAddedSugar] Phyg variants active — {}",
                    com.temog.notminelegacy.noaddedsugar.compat.aether.AetherCompat.describeLoadedAetherMods());
        }
        if (com.temog.notminelegacy.noaddedsugar.compat.aether.AetherCompat.canUseAerbunnyVariants()) {
            net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(
                    com.temog.notminelegacy.noaddedsugar.compat.aether.AerbunnyVariantEvents.class);
            LOGGER.info("[NoAddedSugar] Aerbunny variants active — {}",
                    com.temog.notminelegacy.noaddedsugar.compat.aether.AetherCompat.describeLoadedAetherMods());
        }
    }
}
