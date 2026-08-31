package com.temog.notminelegacy.noaddedsugar.client;

import com.temog.notminelegacy.noaddedsugar.NoAddedSugar;
import com.temog.notminelegacy.noaddedsugar.client.model.BabyCamelModel;
import com.temog.notminelegacy.noaddedsugar.client.model.BabyAxolotlModel;
import com.temog.notminelegacy.noaddedsugar.client.model.BabyBeeModel;
import com.temog.notminelegacy.noaddedsugar.client.model.BabyChickenModel;
import com.temog.notminelegacy.noaddedsugar.client.model.BabyCowModel;
import com.temog.notminelegacy.noaddedsugar.client.model.BabyDolphinModel;
import com.temog.notminelegacy.noaddedsugar.client.model.BabyDuckModel;
import com.temog.notminelegacy.noaddedsugar.client.model.BabyFelineModel;
import com.temog.notminelegacy.noaddedsugar.client.model.BabyFoxhoundModel;
import com.temog.notminelegacy.noaddedsugar.client.model.BabyHostileWolfModel;
import com.temog.notminelegacy.noaddedsugar.client.model.BabyShibaModel;
import com.temog.notminelegacy.noaddedsugar.client.model.BabySquidModel;
import com.temog.notminelegacy.noaddedsugar.client.model.BabyDonkeyModel;
import com.temog.notminelegacy.noaddedsugar.client.model.BabyFoxModel;
import com.temog.notminelegacy.noaddedsugar.client.model.BabyGoatModel;
import com.temog.notminelegacy.noaddedsugar.client.model.BabyHoglinModel;
import com.temog.notminelegacy.noaddedsugar.client.model.BabyHorseModel;
import com.temog.notminelegacy.noaddedsugar.client.model.BabyLlamaModel;
import com.temog.notminelegacy.noaddedsugar.client.model.BabyPandaModel;
import com.temog.notminelegacy.noaddedsugar.client.model.BabyPigModel;
import com.temog.notminelegacy.noaddedsugar.client.model.BabyPolarBearModel;
import com.temog.notminelegacy.noaddedsugar.client.model.BabySheepModel;
import com.temog.notminelegacy.noaddedsugar.client.model.BabySniffletModel;
import com.temog.notminelegacy.noaddedsugar.client.model.BabyStriderModel;
import com.temog.notminelegacy.noaddedsugar.client.model.BabyAerbunnyModel;
import com.temog.notminelegacy.noaddedsugar.client.model.BabyTurtleModel;
import com.temog.notminelegacy.noaddedsugar.client.model.BabyRabbitModel;
import com.temog.notminelegacy.noaddedsugar.client.model.BabyWolfModel;
import com.temog.notminelegacy.noaddedsugar.client.model.BetterRabbitModel;
import com.temog.notminelegacy.noaddedsugar.client.model.BabyDwarfHareModel;
import com.temog.notminelegacy.noaddedsugar.client.model.DwarfHareModel;
import com.temog.notminelegacy.noaddedsugar.client.render.BetterRabbitRenderer;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.animal.Dolphin;
import net.minecraft.world.entity.animal.Fox;
import net.minecraft.world.entity.animal.Panda;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.animal.PolarBear;
import net.minecraft.world.entity.animal.Rabbit;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.animal.Squid;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.animal.Turtle;
import net.minecraft.world.entity.animal.camel.Camel;
import net.minecraft.world.entity.animal.goat.Goat;
import net.minecraft.world.entity.animal.horse.AbstractChestedHorse;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.animal.sniffer.Sniffer;
import net.minecraft.world.entity.animal.horse.Horse;
import net.minecraft.world.entity.animal.horse.Llama;
import net.minecraft.world.entity.monster.Strider;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Client bootstrap for No Added Sugar: registers baby model layers and bakes the
 * model instances the render mixins read.
 *
 * <p>Runs on the mod event bus, client side only. Each baked baby model is exposed via a
 * getter for its render mixin.
 */
@Mod.EventBusSubscriber(modid = NoAddedSugar.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class NoAddedSugarClient {

    /** Layer for the bespoke baby pig mesh (shared by every pig variant — only the texture differs). */
    public static final ModelLayerLocation PIG_BABY =
            new ModelLayerLocation(new ResourceLocation(NoAddedSugar.MODID, "pig_baby"), "main");
    /** Layer for the bespoke baby cow mesh (shared by every cow variant — only the texture differs). */
    public static final ModelLayerLocation COW_BABY =
            new ModelLayerLocation(new ResourceLocation(NoAddedSugar.MODID, "cow_baby"), "main");
    /** Layer for the bespoke baby chicken mesh (shared by every chicken variant — texture differs only). */
    public static final ModelLayerLocation CHICKEN_BABY =
            new ModelLayerLocation(new ResourceLocation(NoAddedSugar.MODID, "chicken_baby"), "main");
    /** Layer for the bespoke baby sheep mesh (also the baby wool overlay — both bake from this layer). */
    public static final ModelLayerLocation SHEEP_BABY =
            new ModelLayerLocation(new ResourceLocation(NoAddedSugar.MODID, "sheep_baby"), "main");
    /** Layer for the bespoke baby goat mesh. */
    public static final ModelLayerLocation GOAT_BABY =
            new ModelLayerLocation(new ResourceLocation(NoAddedSugar.MODID, "goat_baby"), "main");
    /** Layer for the bespoke baby llama mesh (shared by every coat variant — only the texture differs). */
    public static final ModelLayerLocation LLAMA_BABY =
            new ModelLayerLocation(new ResourceLocation(NoAddedSugar.MODID, "llama_baby"), "main");
    /** Layer for the bespoke baby horse mesh (shared by every coat/markings variant — texture differs only). */
    public static final ModelLayerLocation HORSE_BABY =
            new ModelLayerLocation(new ResourceLocation(NoAddedSugar.MODID, "horse_baby"), "main");
    /** Layer for the bespoke baby donkey mesh (shared by baby donkeys and mules — texture differs only). */
    public static final ModelLayerLocation DONKEY_BABY =
            new ModelLayerLocation(new ResourceLocation(NoAddedSugar.MODID, "donkey_baby"), "main");
    /** Layer for the bespoke baby camel mesh (no hump; keyframe-animated like the adult). */
    public static final ModelLayerLocation CAMEL_BABY =
            new ModelLayerLocation(new ResourceLocation(NoAddedSugar.MODID, "camel_baby"), "main");
    /** Layer for the bespoke baby turtle (hatchling) mesh. */
    public static final ModelLayerLocation TURTLE_BABY =
            new ModelLayerLocation(new ResourceLocation(NoAddedSugar.MODID, "turtle_baby"), "main");
    /** Layer for the bespoke baby panda (cub) mesh (shared by every gene — only the texture differs). */
    public static final ModelLayerLocation PANDA_BABY =
            new ModelLayerLocation(new ResourceLocation(NoAddedSugar.MODID, "panda_baby"), "main");
    /** Layer for the bespoke baby polar bear (cub) mesh. */
    public static final ModelLayerLocation POLAR_BEAR_BABY =
            new ModelLayerLocation(new ResourceLocation(NoAddedSugar.MODID, "polar_bear_baby"), "main");
    /** Layer for the bespoke baby fox (kit) mesh (shared by red/snow — only the texture differs). */
    public static final ModelLayerLocation FOX_BABY =
            new ModelLayerLocation(new ResourceLocation(NoAddedSugar.MODID, "fox_baby"), "main");
    /** Layer for the bespoke baby bee mesh (shared by all states — only the texture differs). */
    public static final ModelLayerLocation BEE_BABY =
            new ModelLayerLocation(new ResourceLocation(NoAddedSugar.MODID, "bee_baby"), "main");
    /** Layer for the bespoke baby axolotl mesh (shared by all variants — only the texture differs). */
    public static final ModelLayerLocation AXOLOTL_BABY =
            new ModelLayerLocation(new ResourceLocation(NoAddedSugar.MODID, "axolotl_baby"), "main");
    /** Layer for the bespoke baby strider mesh (shared warm/cold — only the texture differs). */
    public static final ModelLayerLocation STRIDER_BABY =
            new ModelLayerLocation(new ResourceLocation(NoAddedSugar.MODID, "strider_baby"), "main");
    /** Layer for the bespoke baby hoglin mesh (shared by baby hoglins and zoglins — texture differs). */
    public static final ModelLayerLocation HOGLIN_BABY =
            new ModelLayerLocation(new ResourceLocation(NoAddedSugar.MODID, "hoglin_baby"), "main");
    /** Layer for the bespoke baby sniffer (Snifflet) mesh. */
    public static final ModelLayerLocation SNIFFLET =
            new ModelLayerLocation(new ResourceLocation(NoAddedSugar.MODID, "snifflet"), "main");
    /** Layer for the native Better Rabbits mesh used by every vanilla rabbit. */
    public static final ModelLayerLocation BETTER_RABBIT =
            new ModelLayerLocation(new ResourceLocation(NoAddedSugar.MODID, "better_rabbit"), "main");
    /** Layer for the bespoke 26.x-geometry baby rabbit (kit) mesh (32×32 atlas). */
    public static final ModelLayerLocation RABBIT_BABY =
            new ModelLayerLocation(new ResourceLocation(NoAddedSugar.MODID, "rabbit_baby"), "main");
    /** Layer for the bespoke baby squid mesh (shared by baby squids and glow squids — texture differs). */
    public static final ModelLayerLocation SQUID_BABY =
            new ModelLayerLocation(new ResourceLocation(NoAddedSugar.MODID, "squid_baby"), "main");
    /** Layer for the bespoke baby dolphin mesh (rendered at 0.65× like 26.x). */
    public static final ModelLayerLocation DOLPHIN_BABY =
            new ModelLayerLocation(new ResourceLocation(NoAddedSugar.MODID, "dolphin_baby"), "main");
    /** Layer for the bespoke baby feline (kitten) mesh — shared by baby cats and baby ocelots. */
    public static final ModelLayerLocation FELINE_BABY =
            new ModelLayerLocation(new ResourceLocation(NoAddedSugar.MODID, "feline_baby"), "main");
    /** Layer for the bespoke duckling mesh (Naturalist baby duck — chick-style but bigger/sturdier). */
    public static final ModelLayerLocation DUCK_BABY =
            new ModelLayerLocation(new ResourceLocation(NoAddedSugar.MODID, "duck_baby"), "main");
    /** Layer for the bespoke baby wolf (puppy) mesh — shared by every wolf variant, texture only differs. */
    public static final ModelLayerLocation WOLF_BABY =
            new ModelLayerLocation(new ResourceLocation(NoAddedSugar.MODID, "wolf_baby"), "main");
    /** Layer for the baby Quark Foxhound (wolf pup body + fox tail; vanilla geometry, always registered). */
    public static final ModelLayerLocation FOXHOUND_BABY =
            new ModelLayerLocation(new ResourceLocation(NoAddedSugar.MODID, "foxhound_baby"), "main");
    /** Layer for the bespoke chibi baby Quark Shiba (vanilla geometry, always registered). */
    public static final ModelLayerLocation SHIBA_BABY =
            new ModelLayerLocation(new ResourceLocation(NoAddedSugar.MODID, "shiba_baby"), "main");
    /** Layer for the bespoke baby armadillo mesh (Vanilla Backport mob; VB-free geometry). */
    public static final ModelLayerLocation ARMADILLO_BABY =
            new ModelLayerLocation(new ResourceLocation(NoAddedSugar.MODID, "armadillo_baby"), "main");
    /** Layer for the bespoke Twilight Forest dwarf rabbit/hare mesh. */
    public static final ModelLayerLocation DWARF_HARE =
            new ModelLayerLocation(new ResourceLocation(NoAddedSugar.MODID, "dwarf_hare"), "main");
    /** Layer for the baby (kit) dwarf hare mesh — chibi proportions, walk-only animation. */
    public static final ModelLayerLocation BABY_DWARF_HARE =
            new ModelLayerLocation(new ResourceLocation(NoAddedSugar.MODID, "baby_dwarf_hare"), "main");
    /** Layer for the baby Aerbunny mesh — smaller cloud puff, chibi proportions. */
    public static final ModelLayerLocation BABY_AERBUNNY =
            new ModelLayerLocation(new ResourceLocation(NoAddedSugar.MODID, "baby_aerbunny"), "main");

    private static BabyPigModel<Pig> pigBabyModel;
    private static BabyCowModel<Cow> cowBabyModel;
    private static BabyChickenModel<Chicken> chickenBabyModel;
    private static BabySheepModel<Sheep> sheepBabyModel;
    private static BabySheepModel<Sheep> sheepBabyWoolModel;
    private static BabyGoatModel<Goat> goatBabyModel;
    private static BabyLlamaModel<Llama> llamaBabyModel;
    private static BabyHorseModel<Horse> horseBabyModel;
    /** Second baby-horse instance for skeleton/zombie horses (AbstractHorse-typed to avoid a Horse cast). */
    private static BabyHorseModel<AbstractHorse> undeadHorseBabyModel;
    private static BabyDonkeyModel<AbstractChestedHorse> donkeyBabyModel;
    private static BabyCamelModel<Camel> camelBabyModel;
    private static BabyTurtleModel<Turtle> turtleBabyModel;
    private static BabyPandaModel<Panda> pandaBabyModel;
    private static BabyPolarBearModel<PolarBear> polarBearBabyModel;
    private static BabyFoxModel<Fox> foxBabyModel;
    private static BabyBeeModel<Bee> beeBabyModel;
    private static BabyAxolotlModel<Axolotl> axolotlBabyModel;
    private static BabyStriderModel<Strider> striderBabyModel;
    private static BabyHoglinModel hoglinBabyModel;
    private static BabySniffletModel<Sniffer> sniffletModel;
    private static BetterRabbitModel<Rabbit> betterRabbitModel;
    private static BabyRabbitModel<Rabbit> rabbitBabyModel;
    /** Shared by baby squids and glow squids (GlowSquid is a Squid; only the texture differs). */
    private static BabySquidModel<Squid> squidBabyModel;
    private static BabyDolphinModel<Dolphin> dolphinBabyModel;
    /** Shared by baby cats and baby ocelots (typed to the common LivingEntity supertype). */
    private static BabyFelineModel<LivingEntity> felineBabyModel;
    private static BabyWolfModel<Wolf> wolfBabyModel;
    /** Baby Quark Foxhound (wolf pup + fox tail). Typed to Wolf (Foxhound extends Wolf) — no Quark ref. */
    private static BabyFoxhoundModel<Wolf> foxhoundBabyModel;
    /** Baby Quark Shiba (chibi shiba). Typed to Entity — no Quark ref. */
    private static BabyShibaModel<net.minecraft.world.entity.Entity> shibaBabyModel;
    /** Baby for TF Hostile/Mist/Winter wolves — wolf-pup mesh, Entity-typed (TF wolves aren't Wolf). */
    private static BabyHostileWolfModel<net.minecraft.world.entity.Entity> hostileWolfBabyModel;

    private NoAddedSugarClient() {}

    @SubscribeEvent
    public static void onRegisterLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(PIG_BABY, BabyPigModel::createBodyLayer);
        event.registerLayerDefinition(COW_BABY, BabyCowModel::createBodyLayer);
        event.registerLayerDefinition(CHICKEN_BABY, BabyChickenModel::createBodyLayer);
        event.registerLayerDefinition(SHEEP_BABY, BabySheepModel::createBodyLayer);
        event.registerLayerDefinition(GOAT_BABY, BabyGoatModel::createBodyLayer);
        event.registerLayerDefinition(LLAMA_BABY, BabyLlamaModel::createBodyLayer);
        event.registerLayerDefinition(HORSE_BABY, BabyHorseModel::createBodyLayer);
        event.registerLayerDefinition(DONKEY_BABY, BabyDonkeyModel::createBodyLayer);
        event.registerLayerDefinition(CAMEL_BABY, BabyCamelModel::createBodyLayer);
        event.registerLayerDefinition(TURTLE_BABY, BabyTurtleModel::createBodyLayer);
        event.registerLayerDefinition(PANDA_BABY, BabyPandaModel::createBodyLayer);
        event.registerLayerDefinition(POLAR_BEAR_BABY, BabyPolarBearModel::createBodyLayer);
        event.registerLayerDefinition(FOX_BABY, BabyFoxModel::createBodyLayer);
        event.registerLayerDefinition(BEE_BABY, BabyBeeModel::createBodyLayer);
        event.registerLayerDefinition(AXOLOTL_BABY, BabyAxolotlModel::createBodyLayer);
        event.registerLayerDefinition(STRIDER_BABY, BabyStriderModel::createBodyLayer);
        event.registerLayerDefinition(HOGLIN_BABY, BabyHoglinModel::createBodyLayer);
        event.registerLayerDefinition(SNIFFLET, BabySniffletModel::createBodyLayer);
        event.registerLayerDefinition(BETTER_RABBIT, BetterRabbitModel::createBodyLayer);
        event.registerLayerDefinition(RABBIT_BABY, BabyRabbitModel::createBodyLayer);
        event.registerLayerDefinition(SQUID_BABY, BabySquidModel::createBodyLayer);
        event.registerLayerDefinition(DOLPHIN_BABY, BabyDolphinModel::createBodyLayer);
        event.registerLayerDefinition(FELINE_BABY, BabyFelineModel::createBodyLayer);
        // Duckling layer is plain vanilla geometry (no Naturalist refs), so it is always registered;
        // it is only baked when the naturalist-gated DucklingRenderer is built.
        event.registerLayerDefinition(DUCK_BABY, BabyDuckModel::createBodyLayer);
        event.registerLayerDefinition(WOLF_BABY, BabyWolfModel::createBodyLayer);
        // Vanilla geometry (no Quark refs) → always registered; baked unconditionally, swap is quark-gated.
        event.registerLayerDefinition(FOXHOUND_BABY, BabyFoxhoundModel::createBodyLayer);
        event.registerLayerDefinition(SHIBA_BABY, BabyShibaModel::createBodyLayer);
        // Baby armadillo layer references the VB-typed model, so register it only when VB is present.
        if (net.minecraftforge.fml.ModList.get().isLoaded("vanillabackport")) {
            com.temog.notminelegacy.noaddedsugar.compat.vanillabackport.VbArmadilloCompat.registerLayer(event);
        }
        if (net.minecraftforge.fml.ModList.get().isLoaded("twilightforest")) {
            event.registerLayerDefinition(DWARF_HARE, DwarfHareModel::createBodyLayer);
            event.registerLayerDefinition(BABY_DWARF_HARE, BabyDwarfHareModel::createBodyLayer);
        }
        // BabyAerbunnyModel hard-imports buildingbridges.compat.aether.AerbunnyAnimation (used by
        // its setupAnim), so it must never be touched at all without BuildingBridges present —
        // gate on both, mirroring the buildingbridges check that must also be added to
        // AerbunnyBabyModelSwapMixin's condition in NoAddedSugarMixinPlugin.
        if ((net.minecraftforge.fml.ModList.get().isLoaded("aether")
                || net.minecraftforge.fml.ModList.get().isLoaded("aether_ii")
                || net.minecraftforge.fml.ModList.get().isLoaded("aetherii"))
                && net.minecraftforge.fml.ModList.get().isLoaded("buildingbridges")) {
            event.registerLayerDefinition(BABY_AERBUNNY, BabyAerbunnyModel::createBodyLayer);
        }
    }

    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(EntityType.RABBIT, BetterRabbitRenderer::new);
    }

    @SubscribeEvent
    public static void onAddLayers(EntityRenderersEvent.AddLayers event) {
        pigBabyModel = new BabyPigModel<>(event.getEntityModels().bakeLayer(PIG_BABY));
        cowBabyModel = new BabyCowModel<>(event.getEntityModels().bakeLayer(COW_BABY));
        chickenBabyModel = new BabyChickenModel<>(event.getEntityModels().bakeLayer(CHICKEN_BABY));
        // Baby sheep: body and wool overlay are the same baby mesh (new vanilla draws the wool with
        // the plain body model, not an inflated fur mesh), baked into two independent instances.
        sheepBabyModel = new BabySheepModel<>(event.getEntityModels().bakeLayer(SHEEP_BABY));
        sheepBabyWoolModel = new BabySheepModel<>(event.getEntityModels().bakeLayer(SHEEP_BABY));
        goatBabyModel = new BabyGoatModel<>(event.getEntityModels().bakeLayer(GOAT_BABY));
        llamaBabyModel = new BabyLlamaModel<>(event.getEntityModels().bakeLayer(LLAMA_BABY));
        horseBabyModel = new BabyHorseModel<>(event.getEntityModels().bakeLayer(HORSE_BABY));
        undeadHorseBabyModel = new BabyHorseModel<>(event.getEntityModels().bakeLayer(HORSE_BABY));
        donkeyBabyModel = new BabyDonkeyModel<>(event.getEntityModels().bakeLayer(DONKEY_BABY));
        camelBabyModel = new BabyCamelModel<>(event.getEntityModels().bakeLayer(CAMEL_BABY));
        turtleBabyModel = new BabyTurtleModel<>(event.getEntityModels().bakeLayer(TURTLE_BABY));
        pandaBabyModel = new BabyPandaModel<>(event.getEntityModels().bakeLayer(PANDA_BABY));
        polarBearBabyModel = new BabyPolarBearModel<>(event.getEntityModels().bakeLayer(POLAR_BEAR_BABY));
        foxBabyModel = new BabyFoxModel<>(event.getEntityModels().bakeLayer(FOX_BABY));
        beeBabyModel = new BabyBeeModel<>(event.getEntityModels().bakeLayer(BEE_BABY));
        axolotlBabyModel = new BabyAxolotlModel<>(event.getEntityModels().bakeLayer(AXOLOTL_BABY));
        striderBabyModel = new BabyStriderModel<>(event.getEntityModels().bakeLayer(STRIDER_BABY));
        hoglinBabyModel = new BabyHoglinModel(event.getEntityModels().bakeLayer(HOGLIN_BABY));
        sniffletModel = new BabySniffletModel<>(event.getEntityModels().bakeLayer(SNIFFLET));
        betterRabbitModel = new BetterRabbitModel<>(event.getEntityModels().bakeLayer(BETTER_RABBIT));
        rabbitBabyModel = new BabyRabbitModel<>(event.getEntityModels().bakeLayer(RABBIT_BABY));
        squidBabyModel = new BabySquidModel<>(event.getEntityModels().bakeLayer(SQUID_BABY));
        dolphinBabyModel = new BabyDolphinModel<>(event.getEntityModels().bakeLayer(DOLPHIN_BABY));
        felineBabyModel = new BabyFelineModel<>(event.getEntityModels().bakeLayer(FELINE_BABY));
        wolfBabyModel = new BabyWolfModel<>(event.getEntityModels().bakeLayer(WOLF_BABY));
        foxhoundBabyModel = new BabyFoxhoundModel<>(event.getEntityModels().bakeLayer(FOXHOUND_BABY));
        shibaBabyModel = new BabyShibaModel<>(event.getEntityModels().bakeLayer(SHIBA_BABY));
        // Reuses the WOLF_BABY layer geometry (same wolf-pup mesh) — no separate layer needed.
        hostileWolfBabyModel = new BabyHostileWolfModel<>(event.getEntityModels().bakeLayer(WOLF_BABY));
        // Attach the VB-wolf-armor render layer to Quark's Foxhound renderer (Quark only). The guard
        // keeps the Quark-typed compat class from loading when Quark is absent.
        if (net.minecraftforge.fml.ModList.get().isLoaded("quark")) {
            com.temog.notminelegacy.noaddedsugar.compat.quark.QuarkFoxhoundCompat.addArmorLayer(event);
        }
        if (net.minecraftforge.fml.ModList.get().isLoaded("vanillabackport")) {
            com.temog.notminelegacy.noaddedsugar.compat.vanillabackport.VbArmadilloCompat.bake(event);
        }
        // Invalidate lazily-cached Naturalist renderers so they re-bake from the fresh EntityModelSet
        // on next baby render (covers both startup and F3+T resource reloads).
        if (net.minecraftforge.fml.ModList.get().isLoaded("naturalist")) {
            com.temog.notminelegacy.noaddedsugar.compat.naturalist.DucklingRenderer.invalidate();
            // CubRenderer (and the BabyBearModel/CubHoneyOverlayLayer it wires up) hard-import
            // buildingbridges.compat.naturalist.IBearTameCompanion / NaturalistBearDevourHoneyGoal,
            // so it must never be classloaded at all without BuildingBridges present — gate on
            // both, mirroring the buildingbridges check that must also be added to
            // BearBabyRenderMixin's condition in NoAddedSugarMixinPlugin.
            if (net.minecraftforge.fml.ModList.get().isLoaded("buildingbridges")) {
                com.temog.notminelegacy.noaddedsugar.compat.naturalist.CubRenderer.invalidate();
            }
        }
    }

    /** The baked baby pig model, or {@code null} if layers have not been baked yet. */
    public static BabyPigModel<Pig> pigBabyModel() {
        return pigBabyModel;
    }

    /** The baked baby cow model, or {@code null} if layers have not been baked yet. */
    public static BabyCowModel<Cow> cowBabyModel() {
        return cowBabyModel;
    }

    /** The baked baby chicken model, or {@code null} if layers have not been baked yet. */
    public static BabyChickenModel<Chicken> chickenBabyModel() {
        return chickenBabyModel;
    }

    /** The baked baby sheep body model, or {@code null} if layers have not been baked yet. */
    public static BabySheepModel<Sheep> sheepBabyModel() {
        return sheepBabyModel;
    }

    /** The baked baby sheep wool-overlay model (a second instance), or {@code null} if not baked yet. */
    public static BabySheepModel<Sheep> sheepBabyWoolModel() {
        return sheepBabyWoolModel;
    }

    /** The baked baby goat model, or {@code null} if layers have not been baked yet. */
    public static BabyGoatModel<Goat> goatBabyModel() {
        return goatBabyModel;
    }

    /** The baked baby llama model, or {@code null} if layers have not been baked yet. */
    public static BabyLlamaModel<Llama> llamaBabyModel() {
        return llamaBabyModel;
    }

    /** The baked baby horse model, or {@code null} if layers have not been baked yet. */
    public static BabyHorseModel<Horse> horseBabyModel() {
        return horseBabyModel;
    }

    /** The baked baby horse model for skeleton/zombie horses (AbstractHorse-typed), or {@code null}. */
    public static BabyHorseModel<AbstractHorse> undeadHorseBabyModel() {
        return undeadHorseBabyModel;
    }

    /** The baked baby donkey model (shared by donkeys and mules), or {@code null} if not baked yet. */
    public static BabyDonkeyModel<AbstractChestedHorse> donkeyBabyModel() {
        return donkeyBabyModel;
    }

    /** The baked baby camel model, or {@code null} if layers have not been baked yet. */
    public static BabyCamelModel<Camel> camelBabyModel() {
        return camelBabyModel;
    }

    /** The baked baby turtle model, or {@code null} if layers have not been baked yet. */
    public static BabyTurtleModel<Turtle> turtleBabyModel() {
        return turtleBabyModel;
    }

    /** The baked baby panda model, or {@code null} if layers have not been baked yet. */
    public static BabyPandaModel<Panda> pandaBabyModel() {
        return pandaBabyModel;
    }

    /** The baked baby polar bear model, or {@code null} if layers have not been baked yet. */
    public static BabyPolarBearModel<PolarBear> polarBearBabyModel() {
        return polarBearBabyModel;
    }

    /** The baked baby fox model, or {@code null} if layers have not been baked yet. */
    public static BabyFoxModel<Fox> foxBabyModel() {
        return foxBabyModel;
    }

    /** The baked baby bee model, or {@code null} if layers have not been baked yet. */
    public static BabyBeeModel<Bee> beeBabyModel() {
        return beeBabyModel;
    }

    /** The baked baby axolotl model, or {@code null} if layers have not been baked yet. */
    public static BabyAxolotlModel<Axolotl> axolotlBabyModel() {
        return axolotlBabyModel;
    }

    /** The baked baby strider model, or {@code null} if layers have not been baked yet. */
    public static BabyStriderModel<Strider> striderBabyModel() {
        return striderBabyModel;
    }

    /** The baked baby hoglin model (shared by baby hoglins and zoglins), or {@code null} if not baked. */
    public static BabyHoglinModel hoglinBabyModel() {
        return hoglinBabyModel;
    }

    /** The baked baby sniffer (Snifflet) model, or {@code null} if layers have not been baked yet. */
    public static BabySniffletModel<Sniffer> sniffletModel() {
        return sniffletModel;
    }

    /** The baked Better Rabbits model, or {@code null} if layers have not been baked yet. */
    public static BetterRabbitModel<Rabbit> betterRabbitModel() {
        return betterRabbitModel;
    }

    /** The baked baby rabbit model, or {@code null} if layers have not been baked yet. */
    public static BabyRabbitModel<Rabbit> rabbitBabyModel() {
        return rabbitBabyModel;
    }

    /** The baked baby squid model (shared by baby squids and glow squids), or {@code null} if not baked. */
    public static BabySquidModel<Squid> squidBabyModel() {
        return squidBabyModel;
    }

    /** The baked baby dolphin model, or {@code null} if layers have not been baked yet. */
    public static BabyDolphinModel<Dolphin> dolphinBabyModel() {
        return dolphinBabyModel;
    }

    /** The baked baby feline model (shared by baby cats and baby ocelots), or {@code null} if not baked. */
    public static BabyFelineModel<LivingEntity> felineBabyModel() {
        return felineBabyModel;
    }

    /** The baked baby wolf (puppy) model, or {@code null} if layers have not been baked yet. */
    public static BabyWolfModel<Wolf> wolfBabyModel() {
        return wolfBabyModel;
    }

    /** The baked baby Quark Foxhound model, or {@code null} if layers have not been baked yet. */
    public static BabyFoxhoundModel<Wolf> foxhoundBabyModel() {
        return foxhoundBabyModel;
    }

    /** The baked baby Quark Shiba model, or {@code null} if layers have not been baked yet. */
    public static BabyShibaModel<net.minecraft.world.entity.Entity> shibaBabyModel() {
        return shibaBabyModel;
    }

    /** The baked baby model for TF Hostile/Mist/Winter wolves, or {@code null} if not baked yet. */
    public static BabyHostileWolfModel<net.minecraft.world.entity.Entity> hostileWolfBabyModel() {
        return hostileWolfBabyModel;
    }
}
