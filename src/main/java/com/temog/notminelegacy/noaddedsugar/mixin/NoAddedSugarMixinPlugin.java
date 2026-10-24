package com.temog.notminelegacy.noaddedsugar.mixin;

import com.temog.notminelegacy.compat.EarlyModCheck;

import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Set;

/**
 * Gates the baby-pig render mixins so they only apply when at least one variant
 * source is present — Vanilla Backport (biome variants) or Quark (its own variants).
 * Building Bridges is the preferred resolver when present but provides no variants on
 * its own, so it does not enable the feature by itself. With neither VB nor Quark, the
 * mixins are skipped entirely and pigs render vanilla (no variant babies).
 *
 * <p>The model swap is self-restoring (see {@code PigBabyModelMixin}), so it is safe
 * even without Vanilla Backport re-assigning the renderer's model field.
 */
public class NoAddedSugarMixinPlugin implements IMixinConfigPlugin {

    private static final String VANILLABACKPORT_MODID = "vanillabackport";
    private static final String QUARK_MODID = "quark";
    private static final String BUZZIER_BEES_MODID = "buzzier_bees";
    private static final String NATURALIST_MODID = "naturalist";
    private static final String TWILIGHTFOREST_MODID = "twilightforest";
    private static final String AETHER_MODID         = "aether";
    private static final String AETHER_II_MODID       = "aether_ii";
    private static final String AETHER_II_ALT_MODID   = "aetherii";
    private static final String BUILDINGBRIDGES_MODID = "buildingbridges";

    private static final String PKG = "com.temog.notminelegacy.noaddedsugar.mixin.";
    private static final String ARMADILLO_RENDERER_RESOURCE = "com/blackgear/vanillabackport/client/level/renderer/entity/mob/ArmadilloRenderer.class";
    private static boolean armadilloSkipLogged = false;

    /**
     * Plain vanilla-feature backports — always applied. Includes the baby sounds, the vanilla baby
     * mooshroom, and the baby sheep/goat/llama (whose new models + textures are plain vanilla, not
     * tied to any variant mod, unlike the pig/cow/chicken variant babies).
     */
    private static final Set<String> ALWAYS_APPLY = Set.of(
            PKG + "common.PigBabySoundMixin",
            PKG + "common.PigBabyEatSoundMixin",
            PKG + "common.ChickenBabySoundMixin",
            PKG + "common.HorseBabySoundMixin",
            PKG + "common.SnifferSniffletNameMixin",
            PKG + "common.SquidAgeableMixin",
            PKG + "common.DolphinAgeableMixin",
            PKG + "common.BabyNameMixin",
            PKG + "common.WolfBabySoundMixin",
            PKG + "common.CatBabySoundMixin",
            PKG + "client.MushroomCowBabyModelMixin",
            PKG + "client.MushroomCowBabyTextureMixin",
            PKG + "client.SheepBabyModelMixin",
            PKG + "client.SheepBabyTextureMixin",
            PKG + "client.SheepBabyWoolMixin",
            PKG + "client.GoatBabyModelMixin",
            PKG + "client.GoatBabyTextureMixin",
            PKG + "client.LlamaBabyModelMixin",
            PKG + "client.LlamaBabyTextureMixin",
            PKG + "client.HorseBabyModelMixin",
            PKG + "client.HorseBabyTextureMixin",
            PKG + "client.HorseBabyMarkingMixin",
            PKG + "client.ChestedHorseBabyModelMixin",
            PKG + "client.ChestedHorseBabyTextureMixin",
            PKG + "client.CamelBabyModelMixin",
            PKG + "client.CamelBabyTextureMixin",
            PKG + "client.TurtleBabyModelMixin",
            PKG + "client.TurtleBabyTextureMixin",
            PKG + "client.PandaBabyModelMixin",
            PKG + "client.PandaBabyTextureMixin",
            PKG + "client.PolarBearBabyModelMixin",
            PKG + "client.PolarBearBabyTextureMixin",
            PKG + "client.FoxBabyModelMixin",
            PKG + "client.FoxBabyTextureMixin",
            PKG + "client.BeeBabyModelMixin",
            PKG + "client.BeeBabyTextureMixin",
            PKG + "client.SnifferBabyModelMixin",
            PKG + "client.SnifferBabyTextureMixin",
            PKG + "client.AxolotlBabyModelMixin",
            PKG + "client.AxolotlBabyTextureMixin",
            PKG + "client.StriderBabyModelMixin",
            PKG + "client.StriderBabyTextureMixin",
            PKG + "client.StriderBabyScaleMixin",
            PKG + "client.UndeadHorseBabyModelMixin",
            PKG + "client.UndeadHorseBabyTextureMixin",
            PKG + "client.HoglinBabyModelMixin",
            PKG + "client.HoglinBabyTextureMixin",
            PKG + "client.ZoglinBabyTextureMixin",
            PKG + "client.SquidBabyModelMixin",
            PKG + "client.SquidBabyTextureMixin",
            PKG + "client.GlowSquidBabyTextureMixin",
            PKG + "client.DolphinBabyModelMixin",
            PKG + "client.DolphinBabyTextureMixin",
            PKG + "client.DolphinBabyScaleMixin",
            PKG + "client.FelineBabyModelMixin",
            PKG + "client.CatBabyTextureMixin",
            PKG + "client.OcelotBabyTextureMixin",
            PKG + "client.CatCollarBabyMixin",
            PKG + "client.WolfBabyModelMixin",
            PKG + "client.WolfBabyTextureMixin",
            PKG + "client.WolfCollarBabyMixin");

    /** Baby Moobloom mixins require Buzzier Bees (the entity it targets). */
    private static final Set<String> MOOBLOOM_MIXINS = Set.of(
            PKG + "client.MoobloomBabyModelMixin",
            PKG + "client.MoobloomBabyTextureMixin");

    /** Baby duck (duckling) render + sound + AI mixins require Naturalist only. */
    private static final Set<String> DUCK_MIXINS = Set.of(
            PKG + "client.DuckBabyRenderMixin",
            PKG + "common.DuckBabySoundMixin",
            PKG + "common.DuckBabyHurtDeathSoundMixin",
            PKG + "common.DuckBabyStepSoundMixin",
            PKG + "common.DuckBabyAIMixin");

    /**
     * Baby bear (cub) render + sound mixins require Naturalist AND BuildingBridges: the cub
     * render pipeline (CubRenderer/BabyBearModel/CubHoneyOverlayLayer) hard-imports
     * buildingbridges.compat.naturalist.IBearTameCompanion / NaturalistBearDevourHoneyGoal, so
     * those classes must never load without BuildingBridges present.
     */
    private static final Set<String> BEAR_CUB_MIXINS = Set.of(
            PKG + "client.BearBabyRenderMixin",
            PKG + "common.BearBabySoundMixin",
            PKG + "common.BearBabyHurtDeathSoundMixin");

    /** Baby foxhound + shiba mixins require Quark (the entity/renderer/collar layers they target). */
    private static final Set<String> QUARK_MIXINS = Set.of(
            PKG + "common.FoxhoundBabySoundMixin",
            PKG + "common.FoxhoundBabyHurtDeathSoundMixin",
            PKG + "common.ShibaBabySoundMixin",
            PKG + "common.ShibaBabyHurtDeathSoundMixin",
            PKG + "common.ShibaBabyStepSoundMixin",
            PKG + "client.FoxhoundBabyModelMixin",
            PKG + "client.FoxhoundBabyTextureMixin",
            PKG + "client.FoxhoundCollarBabyMixin",
            PKG + "client.ShibaBabyModelMixin",
            PKG + "client.ShibaBabyTextureMixin",
            PKG + "client.ShibaCollarBabyMixin",
            PKG + "client.ShibaMouthItemBabyMixin");

    /** Baby Aether FlyingCow + Phyg + Aerbunny data/growth mixins require The Aether (or Aether II) only. */
    private static final Set<String> AETHER_MIXINS = Set.of(
            PKG + "common.PhygVariantDataMixin",
            PKG + "common.AerbunnyVariantDataMixin",
            PKG + "common.AerbunnyBabyMixin",
            PKG + "client.FlyingCowBabyModelMixin",
            PKG + "client.FlyingCowBabyTextureMixin",
            PKG + "client.PhygBabyModelMixin",
            PKG + "client.PhygBabyTextureMixin",
            PKG + "client.AetherWingsGrowMixin");

    /**
     * Baby Aerbunny model swap requires The Aether (or Aether II) AND BuildingBridges: it
     * constructs BabyAerbunnyModel, which hard-imports
     * buildingbridges.compat.aether.AerbunnyAnimation for its animation keyframes, so that class
     * must never load without BuildingBridges present.
     */
    private static final Set<String> AERBUNNY_MODEL_SWAP_MIXINS = Set.of(
            PKG + "client.AerbunnyBabyModelSwapMixin");

    /** Baby armadillo mixins require Vanilla Backport (the Armadillo it backports + its renderer). */
    private static final Set<String> VANILLABACKPORT_MIXINS = Set.of(
            PKG + "client.ArmadilloBabyModelMixin",
            PKG + "client.ArmadilloBabyTextureMixin");

    /** Baby Twilight Forest wolf + DwarfRabbit mixins require Twilight Forest. */
    private static final Set<String> TWILIGHTFOREST_MIXINS = Set.of(
            PKG + "common.TwilightHostileWolfAgeableMixin",
            PKG + "common.DwarfRabbitBreedingMixin",
            PKG + "common.DwarfRabbitBreedOffspringMixin",
            PKG + "common.DwarfRabbitBabySpeedMixin",
            PKG + "client.TfWolfBabyModelMixin",
            PKG + "client.HostileWolfBabyTextureMixin",
            PKG + "client.MistWolfBabyTextureMixin",
            PKG + "client.WinterWolfBabyTextureMixin",
            PKG + "client.MistWinterWolfBabyScaleMixin",
            PKG + "client.DwarfRabbitModelSwapMixin");

    @Override
    public void onLoad(String mixinPackage) {
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if (ALWAYS_APPLY.contains(mixinClassName)) {
            return true;
        }
        if (MOOBLOOM_MIXINS.contains(mixinClassName)) {
            return EarlyModCheck.isModLoadedEarlySafe(BUZZIER_BEES_MODID);
        }
        if (DUCK_MIXINS.contains(mixinClassName)) {
            return EarlyModCheck.isModLoadedEarlySafe(NATURALIST_MODID);
        }
        if (BEAR_CUB_MIXINS.contains(mixinClassName)) {
            return EarlyModCheck.isModLoadedEarlySafe(NATURALIST_MODID)
                && EarlyModCheck.isModLoadedEarlySafe(BUILDINGBRIDGES_MODID);
        }
        if (QUARK_MIXINS.contains(mixinClassName)) {
            return EarlyModCheck.isModLoadedEarlySafe(QUARK_MODID);
        }
        if (TWILIGHTFOREST_MIXINS.contains(mixinClassName)) {
            return EarlyModCheck.isModLoadedEarlySafe(TWILIGHTFOREST_MODID);
        }
        if (VANILLABACKPORT_MIXINS.contains(mixinClassName)) {
            if (!EarlyModCheck.isModLoadedEarlySafe(VANILLABACKPORT_MODID)) {
                return false;
            }
            if (!armadilloRendererPresent()) {
                if (!armadilloSkipLogged) {
                    armadilloSkipLogged = true;
                    org.apache.logging.log4j.LogManager.getLogger("NoAddedSugar").info("Skipping Armadillo baby mixins: ArmadilloRenderer class not found in installed Vanilla Backport");
                }
                return false;
            }
            return true;
        }
        if (AETHER_MIXINS.contains(mixinClassName)) {
            return EarlyModCheck.isModLoadedEarlySafe(AETHER_MODID)
                || EarlyModCheck.isModLoadedEarlySafe(AETHER_II_MODID)
                || EarlyModCheck.isModLoadedEarlySafe(AETHER_II_ALT_MODID);
        }
        if (AERBUNNY_MODEL_SWAP_MIXINS.contains(mixinClassName)) {
            return (EarlyModCheck.isModLoadedEarlySafe(AETHER_MODID)
                    || EarlyModCheck.isModLoadedEarlySafe(AETHER_II_MODID)
                    || EarlyModCheck.isModLoadedEarlySafe(AETHER_II_ALT_MODID))
                && EarlyModCheck.isModLoadedEarlySafe(BUILDINGBRIDGES_MODID);
        }
        // Pig/cow model + texture babies require a variant source (Vanilla Backport or Quark).
        return EarlyModCheck.isModLoadedEarlySafe(VANILLABACKPORT_MODID)
                || EarlyModCheck.isModLoadedEarlySafe(QUARK_MODID);
    }

    private static boolean armadilloRendererPresent() {
        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        if (cl != null && cl.getResource(ARMADILLO_RENDERER_RESOURCE) != null) {
            return true;
        }
        ClassLoader own = NoAddedSugarMixinPlugin.class.getClassLoader();
        return own != null && own.getResource(ARMADILLO_RENDERER_RESOURCE) != null;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }
}
