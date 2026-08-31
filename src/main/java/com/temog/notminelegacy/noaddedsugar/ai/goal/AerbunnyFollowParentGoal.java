package com.temog.notminelegacy.noaddedsugar.ai.goal;

import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.animal.Animal;

import javax.annotation.Nullable;
import java.util.EnumSet;
import java.util.List;

/**
 * Tighter follow-parent goal for baby Aerbunnies.
 *
 * <p>Differences from vanilla {@link net.minecraft.world.entity.ai.goal.FollowParentGoal}:
 * <ul>
 *   <li>Search radius: 16 blocks (vanilla 8) — babies find parents from further away.</li>
 *   <li>Start following when ≥ 2 blocks away (vanilla 3 blocks).</li>
 *   <li>Stop following when &lt; 2 blocks away (vanilla 3 blocks).</li>
 *   <li>Give-up distance: 32 blocks (vanilla 16) — won't abandon the chase easily.</li>
 *   <li>Path recalculates every 5 ticks (vanilla 10) — more responsive steering.</li>
 * </ul>
 *
 * <p>This goal carries {@link Goal.Flag#MOVE} and runs at the caller's priority
 * (registered at priority 3 in {@link
 * com.temog.notminelegacy.noaddedsugar.mixin.common.AerbunnyBabyMixin},
 * overriding most other movement goals).
 */
public class AerbunnyFollowParentGoal extends Goal {

    private static final double SEARCH_RADIUS   = 16.0;
    private static final double START_DIST_SQ   = 2.0 * 2.0;   // start when > 2 blocks away
    private static final double STOP_DIST_SQ    = 2.0 * 2.0;   // stop when < 2 blocks away
    private static final double GIVE_UP_DIST_SQ = 32.0 * 32.0; // give up if > 32 blocks away

    private final Animal baby;
    private final double speedModifier;

    @Nullable
    private Animal parent;
    private int pathRecalcCooldown;

    public AerbunnyFollowParentGoal(Animal baby, double speedModifier) {
        this.baby          = baby;
        this.speedModifier = speedModifier;
        this.setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (this.baby.getAge() >= 0) return false;

        List<? extends Animal> nearby = this.baby.level().getEntitiesOfClass(
                this.baby.getClass(),
                this.baby.getBoundingBox().inflate(SEARCH_RADIUS),
                candidate -> candidate.getAge() > 0);

        Animal closest = null;
        double bestSq = Double.MAX_VALUE;
        for (Animal candidate : nearby) {
            double dSq = this.baby.distanceToSqr(candidate);
            if (dSq < bestSq) {
                bestSq  = dSq;
                closest = candidate;
            }
        }

        // No adult found, or already close enough.
        if (closest == null || bestSq < START_DIST_SQ) return false;

        this.parent = closest;
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        if (this.parent == null || !this.parent.isAlive() || this.parent.isRemoved()) return false;
        double dSq = this.baby.distanceToSqr(this.parent);
        return dSq >= STOP_DIST_SQ && dSq <= GIVE_UP_DIST_SQ;
    }

    @Override
    public void stop() {
        this.parent = null;
        this.baby.getNavigation().stop();
    }

    @Override
    public void tick() {
        if (--this.pathRecalcCooldown <= 0) {
            this.pathRecalcCooldown = 5;
            this.baby.getNavigation().moveTo(this.parent, this.speedModifier);
        }
    }
}
