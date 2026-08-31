package com.temog.notminelegacy.noaddedsugar.compat.naturalist;

import com.starfish_studios.naturalist.common.entity.Duck;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Computes and caches, per adult duck, the single-file formation order of nearby ducklings —
 * closest to the adult sorts first (the leader), the rest trail behind by increasing distance.
 * {@link DucklingTrainGoal} reads this order to decide whether a duckling should shadow the
 * adult directly (leader) or follow the duckling immediately ahead of it in line (everyone
 * else), which is what actually produces a single-file train instead of every duckling
 * beelining for the same point next to the adult.
 *
 * <p>Recomputed at most once every {@link #RECALC_INTERVAL} ticks per adult (keyed off the
 * adult's own {@code tickCount} so every duckling querying the same adult agrees on when the
 * next recalc is due, rather than each duckling racing its own timer) — same lazy, per-entity
 * cache shape as the model-side {@code AnimationState} pattern used elsewhere in this codebase.
 */
final class DucklingFormationTracker {

    private static final int    SEARCH_RADIUS    = 12;
    private static final int    RECALC_INTERVAL  = 20; // 1s

    private static final Map<Integer, List<Duck>> ORDER_CACHE     = new ConcurrentHashMap<>();
    private static final Map<Integer, Integer>    LAST_CALC_TICK  = new ConcurrentHashMap<>();

    private DucklingFormationTracker() {}

    /** Returns the current formation order for {@code adult}, recalculating if the cached order has gone stale. */
    static List<Duck> getOrder(Duck adult) {
        int adultId = adult.getId();
        int tick = adult.tickCount;
        Integer last = LAST_CALC_TICK.get(adultId);
        if (last == null || tick - last >= RECALC_INTERVAL) {
            List<Duck> nearby = adult.level().getEntitiesOfClass(
                    Duck.class,
                    adult.getBoundingBox().inflate(SEARCH_RADIUS),
                    e -> e.isBaby() && e.isAlive());
            List<Duck> sorted = new ArrayList<>(nearby);
            sorted.sort(Comparator.comparingDouble(adult::distanceToSqr));
            ORDER_CACHE.put(adultId, sorted);
            LAST_CALC_TICK.put(adultId, tick);
        }
        return ORDER_CACHE.getOrDefault(adultId, Collections.emptyList());
    }

    /** Duck directly ahead of {@code duckling} in its adult's formation, or {@code null} if it's the leader. */
    static Duck getFollowTarget(Duck adult, Duck duckling) {
        List<Duck> order = getOrder(adult);
        int idx = order.indexOf(duckling);
        if (idx <= 0) return null; // leader (or not yet in a cached order) shadows the adult directly
        Duck ahead = order.get(idx - 1);
        return ahead.isAlive() ? ahead : null;
    }
}
