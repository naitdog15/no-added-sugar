package com.temog.notminelegacy.noaddedsugar.entity;

/**
 * Duck interface implemented (via mixin) by the water mobs that 26.x made ageable but 1.20.1 left as
 * plain {@code WaterAnimal}s — {@link net.minecraft.world.entity.animal.Squid Squid} (and so
 * {@code GlowSquid}) and {@link net.minecraft.world.entity.animal.Dolphin Dolphin}.
 *
 * <p>It reproduces the relevant slice of vanilla {@code AgeableMob}: a server-side {@code age}
 * counter plus a single synched boolean ("is baby") so the client knows to render the baby model.
 * Breeding is intentionally <em>not</em> ported — 26.x does not let players breed these mobs either;
 * babies arise only from the natural-spawn baby chance (handled by the spawn event handler) and then
 * grow up. The age machinery lives in the implementing mixin's {@code @Unique} fields and synched
 * accessor; this interface holds only the shared, faithful-to-vanilla logic as {@code default}s.
 */
public interface NasAgeable {

    /** Vanilla {@code AgeableMob.BABY_START_AGE} — ticks (negative) a freshly-spawned baby starts at. */
    int NAS_BABY_START_AGE = -24000;

    // --- hooks the implementing mixin provides -------------------------------------------------

    /** Server-authoritative age field (negative = baby, counts up toward 0 = adult). */
    int nas$getAgeRaw();

    void nas$setAgeRaw(int age);

    /** The synched "is baby" flag (the only piece the client sees). */
    boolean nas$getSyncedBaby();

    void nas$setSyncedBaby(boolean baby);

    boolean nas$isClientSide();

    /** Recompute the hitbox after the baby flag flips (mirrors {@code AgeableMob.onSyncedDataUpdated}). */
    void nas$refreshDimensions();

    // --- shared logic (mirrors AgeableMob) -----------------------------------------------------

    /** Mirrors {@code AgeableMob.getAge()} — client reads the synched flag, server the real counter. */
    default int nas$age() {
        return nas$isClientSide() ? (nas$getSyncedBaby() ? -1 : 1) : nas$getAgeRaw();
    }

    /** Mirrors {@code AgeableMob.setAge(int)} (without forced-age/breeding). */
    default void nas$setAge(int age) {
        int old = nas$age();
        nas$setAgeRaw(age);
        if ((old < 0) != (age < 0)) {
            nas$setSyncedBaby(age < 0);
            nas$refreshDimensions();
            if (old < 0 && age >= 0) {
                nas$onGrewUp();
            }
        }
    }

    /** Hook fired once when a baby crosses into adulthood (server side). Default no-op. */
    default void nas$onGrewUp() {
    }

    default boolean nas$computeBaby() {
        return nas$age() < 0;
    }

    default void nas$setBaby(boolean baby) {
        nas$setAge(baby ? NAS_BABY_START_AGE : 0);
    }

    /** Mirrors the server branch of {@code AgeableMob.aiStep()} — tick the age toward adulthood. */
    default void nas$serverTickAge() {
        if (nas$isClientSide()) {
            return;
        }
        int i = nas$age();
        if (i < 0) {
            nas$setAge(i + 1);
        } else if (i > 0) {
            nas$setAge(i - 1);
        }
    }
}
