package com.temog.notminelegacy.noaddedsugar.event;

import com.temog.notminelegacy.noaddedsugar.NoAddedSugar;
import com.temog.notminelegacy.noaddedsugar.entity.NasAgeable;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Dolphin;
import net.minecraft.world.entity.animal.Squid;
import net.minecraftforge.event.entity.living.MobSpawnEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Reproduces 26.x's natural-spawn baby chance for the grafted-ageable water mobs (see
 * {@link NasAgeable}). 26.x rolls an {@code AgeableMob.AgeableMobGroupData} in their
 * {@code finalizeSpawn}: 10% of spawned dolphins and 5% of spawned squids/glow squids start as
 * babies. Forge's {@code FinalizeSpawn} fires at the same point, so we roll there rather than mixing
 * into {@code finalizeSpawn} (which Squid does not even override). Forge-bus, server-side only.
 */
@Mod.EventBusSubscriber(modid = NoAddedSugar.MODID)
public final class NoAddedSugarAgeableEvents {

    private NoAddedSugarAgeableEvents() {
    }

    @SubscribeEvent
    public static void onFinalizeSpawn(MobSpawnEvent.FinalizeSpawn event) {
        Mob mob = event.getEntity();
        final float babyChance;
        if (mob instanceof Dolphin) {
            babyChance = 0.1F;
        } else if (mob instanceof Squid) { // also covers GlowSquid (extends Squid)
            babyChance = 0.05F;
        } else {
            return;
        }
        if (mob instanceof NasAgeable ageable && mob.getRandom().nextFloat() < babyChance) {
            ageable.nas$setBaby(true);
        }
    }
}
