package com.temog.notminelegacy.noaddedsugar.compat.naturalist;

import com.starfish_studios.naturalist.common.entity.Duck;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.MobSpawnType;

import net.minecraftforge.event.entity.living.MobSpawnEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * When a Naturalist {@link Duck} finalizes a natural or chunk-generation spawn, rolls a 30%
 * chance to also spawn a brood of 1–5 baby ducks (ducklings) scattered around it. This mirrors
 * real mallard broods — a mother duck on a pond comes with a string of ducklings, not just one.
 *
 * <p>Only triggers on {@link MobSpawnType#NATURAL} / {@link MobSpawnType#CHUNK_GENERATION} adults;
 * babies and breeding-spawned ducks are skipped. The newly created babies call their own
 * {@code finalizeSpawn} (which re-fires this event but immediately returns — they are babies), then
 * {@code setBaby(true)} is forced afterward so Naturalist's AgeableMob group-data cannot override it.
 *
 * <p>Registered on the Forge event bus only when Naturalist is loaded (see
 * {@code NoAddedSugar.onCommonSetup}); all {@link Duck} references are therefore safe to load.
 */
public class NaturalistDuckBroodEvents {

    private static final float BROOD_CHANCE   = 0.30F;
    private static final int   BROOD_MAX      = 5;
    private static final double SCATTER_INNER = 0.5;
    private static final double SCATTER_OUTER = 2.5;

    @SubscribeEvent
    public static void onFinalizeSpawn(MobSpawnEvent.FinalizeSpawn event) {
        if (!(event.getEntity() instanceof Duck duck)) return;
        if (duck.isBaby()) return;
        if (!(event.getLevel() instanceof ServerLevel serverLevel)) return;

        MobSpawnType spawnType = event.getSpawnType();
        if (spawnType != MobSpawnType.NATURAL && spawnType != MobSpawnType.CHUNK_GENERATION) return;
        if (duck.getRandom().nextFloat() >= BROOD_CHANCE) return;

        int count = 1 + duck.getRandom().nextInt(BROOD_MAX); // 1-5 ducklings
        for (int i = 0; i < count; i++) {
            @SuppressWarnings("unchecked")
            Duck baby = ((net.minecraft.world.entity.EntityType<Duck>) duck.getType()).create(serverLevel);
            if (baby == null) continue;

            double angle  = duck.getRandom().nextDouble() * Math.PI * 2.0;
            double radius = SCATTER_INNER + duck.getRandom().nextDouble() * (SCATTER_OUTER - SCATTER_INNER);
            baby.moveTo(
                    duck.getX() + Math.cos(angle) * radius,
                    duck.getY(),
                    duck.getZ() + Math.sin(angle) * radius,
                    duck.getYRot(), 0.0F);
            baby.finalizeSpawn(serverLevel,
                    serverLevel.getCurrentDifficultyAt(baby.blockPosition()),
                    MobSpawnType.NATURAL, null, null);
            baby.setBaby(true); // force after finalizeSpawn so group-data cannot override
            serverLevel.addFreshEntityWithPassengers(baby);
        }
    }
}
