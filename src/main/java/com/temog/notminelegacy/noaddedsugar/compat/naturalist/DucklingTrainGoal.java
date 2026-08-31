package com.temog.notminelegacy.noaddedsugar.compat.naturalist;

import com.starfish_studios.naturalist.common.entity.Duck;

import net.minecraft.world.entity.ai.goal.Goal;

import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;

/**
 * Makes baby ducks (ducklings) form a single-file train behind the nearest adult duck. The
 * closest duckling to the adult is the leader and shadows the adult directly; every other
 * duckling instead follows whichever duckling is immediately ahead of it in
 * {@link DucklingFormationTracker}'s distance-sorted order, so the train chains back
 * organically instead of every duckling beelining for the same spot next to the adult.
 *
 * <p>Performance notes: {@code canUse()} is called every tick when the goal is inactive, so
 * the entity search is rate-limited by {@link #failCooldown} — after a failed search, another
 * search is not attempted for {@link #FAIL_COOLDOWN} ticks. While the goal is active,
 * {@link #findAdult()} runs every {@link #RECALC_INTERVAL} ticks to swap to a closer adult
 * if one appears; the formation order itself is recalculated on its own schedule by
 * {@link DucklingFormationTracker}.
 */
public class DucklingTrainGoal extends Goal {

    private final Duck duckling;
    private Duck targetAdult;
    private int recalcTicks;
    private int failCooldown;

    private static final int   SEARCH_RADIUS   = 12;
    private static final double STOP_DIST_SQ   = 2.25D;  // 1.5 blocks — stop navigating here
    private static final double ABANDON_DIST_SQ = 324.0D; // 18 blocks — give up if adult sprints away
    private static final double FOLLOW_SPEED    = 1.1D;
    private static final int   RECALC_INTERVAL  = 20;    // re-check adult every 1 second while active
    private static final int   FAIL_COOLDOWN    = 60;    // 3s back-off after a failed search

    public DucklingTrainGoal(Duck duck) {
        this.duckling = duck;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (!duckling.isBaby()) return false;
        if (--failCooldown > 0) return false;
        return findAdult();
    }

    @Override
    public boolean canContinueToUse() {
        return duckling.isBaby()
                && targetAdult != null
                && targetAdult.isAlive()
                && duckling.distanceToSqr(targetAdult) < ABANDON_DIST_SQ;
    }

    @Override
    public void start() {
        recalcTicks = 0;
    }

    @Override
    public void stop() {
        targetAdult = null;
        duckling.getNavigation().stop();
        failCooldown = FAIL_COOLDOWN;
    }

    @Override
    public void tick() {
        if (targetAdult == null) return;

        if (--recalcTicks <= 0) {
            recalcTicks = RECALC_INTERVAL;
            findAdult(); // may swap to a closer adult
        }

        Duck ahead = DucklingFormationTracker.getFollowTarget(targetAdult, duckling);
        Duck moveTarget = ahead != null ? ahead : targetAdult;

        duckling.getLookControl().setLookAt(moveTarget, 10.0F, duckling.getMaxHeadXRot());

        double distSq = duckling.distanceToSqr(moveTarget);
        if (distSq > STOP_DIST_SQ) {
            duckling.getNavigation().moveTo(moveTarget, FOLLOW_SPEED);
        } else {
            duckling.getNavigation().stop();
        }
    }

    private boolean findAdult() {
        List<Duck> adults = duckling.level().getEntitiesOfClass(
                Duck.class,
                duckling.getBoundingBox().inflate(SEARCH_RADIUS),
                e -> !e.isBaby() && e.isAlive());
        if (adults.isEmpty()) {
            failCooldown = FAIL_COOLDOWN;
            return false;
        }
        targetAdult = adults.stream()
                .min(Comparator.comparingDouble(duckling::distanceToSqr))
                .orElse(null);
        return targetAdult != null;
    }
}
