package com.temog.notminelegacy.noaddedsugar.compat.twilightforest;

import com.temog.notminelegacy.noaddedsugar.entity.NasAgeable;
import com.temog.notminelegacy.noaddedsugar.entity.PacifiableHostile;

import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingChangeTargetEvent;
import net.minecraftforge.event.entity.living.MobSpawnEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import twilightforest.entity.monster.HostileWolf;

/**
 * Twilight Forest wolf-baby behaviour (Forge bus). Registered only when {@code twilightforest} is present
 * (so this TF-typed class loads only then). Covers Hostile/Mist/Winter wolves via {@link HostileWolf}.
 *
 * <ul>
 *   <li><b>Spawn:</b> a small chance of any naturally-spawned TF wolf being a baby (it then grows up).</li>
 *   <li><b>Passive while baby:</b> baby TF wolves never acquire a target.</li>
 *   <li><b>Neutral if pacified:</b> a wolf that grew up with no hostile adult nearby
 *       ({@link PacifiableHostile#nas$isPacified()}) won't hunt on sight — it only targets whatever last
 *       hurt it (retaliation).</li>
 * </ul>
 */
public final class TwilightWolfEvents {

    private static final float BABY_SPAWN_CHANCE = 0.10F;

    private TwilightWolfEvents() {
    }

    @SubscribeEvent
    public static void onFinalizeSpawn(MobSpawnEvent.FinalizeSpawn event) {
        if (event.getEntity() instanceof HostileWolf wolf && wolf instanceof NasAgeable ageable
                && wolf.getRandom().nextFloat() < BABY_SPAWN_CHANCE) {
            ageable.nas$setBaby(true);
        }
    }

    @SubscribeEvent
    public static void onChangeTarget(LivingChangeTargetEvent event) {
        if (!(event.getEntity() instanceof HostileWolf wolf)) {
            return;
        }
        if (wolf.isBaby()) {
            event.setCanceled(true); // babies are passive — never acquire a target
            return;
        }
        if (wolf instanceof PacifiableHostile pacifiable && pacifiable.nas$isPacified()) {
            LivingEntity newTarget = event.getNewTarget();
            if (newTarget != null && newTarget != wolf.getLastHurtByMob()) {
                event.setCanceled(true); // neutral — won't hunt on sight, only retaliates
            }
        }
    }
}
