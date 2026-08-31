package com.temog.notminelegacy.noaddedsugar;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * Baby-pig sound events. Backports the new vanilla {@code entity.baby_pig.*} sounds:
 * baby pigs get their own softer, higher "piglet" voice instead of the adult oink.
 *
 * <p>These ship the real baby-pig {@code .ogg} files extracted from vanilla 26.1.2
 * ({@code assets/noaddedsugar/sounds/mob/pig/baby_pig/}); {@code sounds.json} maps the
 * three events to them at vanilla's authored pitch (0.75). 26.x keeps the same ~1.5x baby
 * voice-pitch boost as 1.20.1 ({@code LivingEntity.getVoicePitch()}), so matching vanilla's
 * 0.75 reproduces the vanilla effective pitch exactly — no compensation needed.
 */
public final class NoAddedSugarSounds {

    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, NoAddedSugar.MODID);

    // Temperate (default) baby pig.
    public static final RegistryObject<SoundEvent> PIG_BABY_AMBIENT = reg("entity.pig.baby_ambient");
    public static final RegistryObject<SoundEvent> PIG_BABY_HURT    = reg("entity.pig.baby_hurt");
    public static final RegistryObject<SoundEvent> PIG_BABY_DEATH   = reg("entity.pig.baby_death");
    public static final RegistryObject<SoundEvent> PIG_BABY_STEP    = reg("entity.pig.baby_step");
    public static final RegistryObject<SoundEvent> PIG_BABY_EAT     = reg("entity.pig.baby_eat");

    // Warm / cold biome-variant babies — same baby oggs with Building Bridges' warm/cold
    // pitch+volume edit applied (see sounds.json). Step/eat aren't variant-filtered (neither are adults').
    public static final RegistryObject<SoundEvent> PIG_BABY_WARM_AMBIENT = reg("entity.pig.baby_warm_ambient");
    public static final RegistryObject<SoundEvent> PIG_BABY_WARM_HURT    = reg("entity.pig.baby_warm_hurt");
    public static final RegistryObject<SoundEvent> PIG_BABY_WARM_DEATH   = reg("entity.pig.baby_warm_death");
    public static final RegistryObject<SoundEvent> PIG_BABY_COLD_AMBIENT = reg("entity.pig.baby_cold_ambient");
    public static final RegistryObject<SoundEvent> PIG_BABY_COLD_HURT    = reg("entity.pig.baby_cold_hurt");
    public static final RegistryObject<SoundEvent> PIG_BABY_COLD_DEATH   = reg("entity.pig.baby_cold_death");

    // ── Chicken (real 26.x baby-chicken oggs; warm/cold use BB's chicken filter) ──
    public static final RegistryObject<SoundEvent> CHICKEN_BABY_AMBIENT = reg("entity.chicken.baby_ambient");
    public static final RegistryObject<SoundEvent> CHICKEN_BABY_HURT    = reg("entity.chicken.baby_hurt");
    public static final RegistryObject<SoundEvent> CHICKEN_BABY_DEATH   = reg("entity.chicken.baby_death");
    public static final RegistryObject<SoundEvent> CHICKEN_BABY_STEP    = reg("entity.chicken.baby_step");
    public static final RegistryObject<SoundEvent> CHICKEN_BABY_WARM_AMBIENT = reg("entity.chicken.baby_warm_ambient");
    public static final RegistryObject<SoundEvent> CHICKEN_BABY_WARM_HURT    = reg("entity.chicken.baby_warm_hurt");
    public static final RegistryObject<SoundEvent> CHICKEN_BABY_WARM_DEATH   = reg("entity.chicken.baby_warm_death");
    public static final RegistryObject<SoundEvent> CHICKEN_BABY_COLD_AMBIENT = reg("entity.chicken.baby_cold_ambient");
    public static final RegistryObject<SoundEvent> CHICKEN_BABY_COLD_HURT    = reg("entity.chicken.baby_cold_hurt");
    public static final RegistryObject<SoundEvent> CHICKEN_BABY_COLD_DEATH   = reg("entity.chicken.baby_cold_death");

    // ── Horse (real 26.x baby-horse oggs — the higher "foal" whinny). Horses have no biome
    // variants, so there are no warm/cold horse sounds. ──
    public static final RegistryObject<SoundEvent> HORSE_BABY_AMBIENT = reg("entity.horse.baby_ambient");
    public static final RegistryObject<SoundEvent> HORSE_BABY_HURT    = reg("entity.horse.baby_hurt");
    public static final RegistryObject<SoundEvent> HORSE_BABY_DEATH   = reg("entity.horse.baby_death");
    public static final RegistryObject<SoundEvent> HORSE_BABY_EAT     = reg("entity.horse.baby_eat");
    public static final RegistryObject<SoundEvent> HORSE_BABY_ANGRY   = reg("entity.horse.baby_angry");
    public static final RegistryObject<SoundEvent> HORSE_BABY_LAND    = reg("entity.horse.baby_land");
    public static final RegistryObject<SoundEvent> HORSE_BABY_STEP    = reg("entity.horse.baby_step");

    // ── Wolf (real 26.x baby-wolf oggs — the higher "pup" yip; growl when angry). No biome variants. ──
    public static final RegistryObject<SoundEvent> WOLF_BABY_AMBIENT = reg("entity.wolf.baby_ambient");
    public static final RegistryObject<SoundEvent> WOLF_BABY_GROWL   = reg("entity.wolf.baby_growl");
    public static final RegistryObject<SoundEvent> WOLF_BABY_HURT    = reg("entity.wolf.baby_hurt");
    public static final RegistryObject<SoundEvent> WOLF_BABY_DEATH   = reg("entity.wolf.baby_death");
    public static final RegistryObject<SoundEvent> WOLF_BABY_PANT    = reg("entity.wolf.baby_pant");
    public static final RegistryObject<SoundEvent> WOLF_BABY_STEP    = reg("entity.wolf.baby_step");
    public static final RegistryObject<SoundEvent> WOLF_BABY_WHINE   = reg("entity.wolf.baby_whine");

    // ── Cat (real 26.x baby-cat oggs — the higher "kitten" mew). ──
    public static final RegistryObject<SoundEvent> CAT_BABY_AMBIENT = reg("entity.cat.baby_ambient");
    public static final RegistryObject<SoundEvent> CAT_BABY_HURT    = reg("entity.cat.baby_hurt");
    public static final RegistryObject<SoundEvent> CAT_BABY_DEATH   = reg("entity.cat.baby_death");

    // ── Duck (Naturalist, modded — Naturalist-gated). Custom "duckling" voice: the Naturalist duck
    // calls tape-sped (faster + higher) layered with the baby-chick peeps, synthesized by
    // reference/no_added_sugar_analysis/gen_duckling_sounds.py. sounds.json authors pitch 0.75 so the
    // baked speed-up plus the ~1.5x baby getVoicePitch() boost net a clearly-higher baby quack rather
    // than an extreme chipmunk. There is no separate duckling step sound (Naturalist's Duck doesn't
    // override playStepSound). ──
    public static final RegistryObject<SoundEvent> DUCK_BABY_AMBIENT = reg("entity.duck.baby_ambient");
    public static final RegistryObject<SoundEvent> DUCK_BABY_HURT    = reg("entity.duck.baby_hurt");
    public static final RegistryObject<SoundEvent> DUCK_BABY_DEATH   = reg("entity.duck.baby_death");

    // ── Bear cub (Naturalist, modded — Naturalist-gated). Uses custom cub oggs synthesized from
    // the normal vanilla polar-bear call set, tape-sped and pitched up into a smaller voice.
    // sounds.json keeps playback quieter so the cub stays lighter than adult bears. ──
    public static final RegistryObject<SoundEvent> BEAR_BABY_AMBIENT = reg("entity.bear.baby_ambient");
    public static final RegistryObject<SoundEvent> BEAR_BABY_HURT    = reg("entity.bear.baby_hurt");
    public static final RegistryObject<SoundEvent> BEAR_BABY_DEATH   = reg("entity.bear.baby_death");
    public static final RegistryObject<SoundEvent> BEAR_BABY_SNORE   = reg("entity.bear.baby_snore");

    private NoAddedSugarSounds() {}

    private static RegistryObject<SoundEvent> reg(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(
                ResourceLocation.fromNamespaceAndPath(NoAddedSugar.MODID, name)));
    }

    public static void register(IEventBus modEventBus) {
        SOUNDS.register(modEventBus);
    }
}
