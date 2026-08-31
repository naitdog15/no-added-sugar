package com.temog.notminelegacy.noaddedsugar.mixin.common;

import com.temog.notminelegacy.noaddedsugar.entity.RabbitHollowLogNavigation;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Rabbit;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Makes vanilla rabbits crawl smoothly through Quark hollow logs instead of getting glitched and
 * stuck.
 *
 * <p>The pathfinding half lives in {@link RabbitHollowLogNavigation} (installed via the
 * {@code createNavigation} override): it guarantees the rabbit only ever plans to enter
 * or leave a hollow log through its open ends, never through a bark wall. This mixin handles the
 * physical half:
 *
 * <ul>
 *   <li>{@code jumpFromGround} is cancelled while the rabbit is inside (or stepping into) a hollow
 *       log, so it stops hopping and bonking the interior ceiling (the tube is only ~0.75 blocks of
 *       headroom);</li>
 *   <li>{@code aiStep} steers the now-grounded rabbit along the log's centre-line toward the open
 *       end, replacing the hop-driven motion it just lost with a steady crawl, and clamps any
 *       residual upward velocity so it stays on the floor.</li>
 * </ul>
 *
 * <p>Extends {@link Animal} (Rabbit's superclass) so {@code createNavigation} can be overridden —
 * vanilla {@code Rabbit} does not declare it, so a plain {@code @Inject} cannot target it. Gated on
 * Vanilla&nbsp;Backport/Quark by the mixin plugin; with no hollow logs present every check below
 * short-circuits and the rabbit behaves exactly like vanilla.
 */
@Mixin(Rabbit.class)
public abstract class RabbitHollowLogCrawlMixin extends Animal {

    @Unique
    private static final double NAS_CRAWL_ACCEL = 0.08D;

    @Unique
    private static final double NAS_CRAWL_MAX_SPEED = 0.16D;

    protected RabbitHollowLogCrawlMixin(EntityType<? extends Animal> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        return new RabbitHollowLogNavigation(this, level);
    }

    @Inject(method = "jumpFromGround", at = @At("HEAD"), cancellable = true)
    private void noAddedSugar$suppressHopWhileCrawling(CallbackInfo ci) {
        if (noAddedSugar$hollowLogCrawlTarget() != null) {
            ci.cancel();
        }
    }

    @Inject(method = "aiStep", at = @At("RETURN"))
    private void noAddedSugar$crawlThroughHollowLog(CallbackInfo ci) {
        if (this.level().isClientSide) {
            return;
        }
        Vec3 target = noAddedSugar$hollowLogCrawlTarget();
        if (target == null) {
            return;
        }

        Vec3 pos = this.position();
        double toX = target.x - pos.x;
        double toZ = target.z - pos.z;
        double lengthSqr = toX * toX + toZ * toZ;
        if (lengthSqr < 1.0E-6D) {
            return;
        }

        double inv = 1.0D / Math.sqrt(lengthSqr);
        Vec3 motion = this.getDeltaMovement();
        double newX = motion.x + toX * inv * NAS_CRAWL_ACCEL;
        double newZ = motion.z + toZ * inv * NAS_CRAWL_ACCEL;
        double speed = Math.sqrt(newX * newX + newZ * newZ);
        if (speed > NAS_CRAWL_MAX_SPEED) {
            double scale = NAS_CRAWL_MAX_SPEED / speed;
            newX *= scale;
            newZ *= scale;
        }

        this.setDeltaMovement(newX, Math.min(motion.y, 0.0D), newZ);
        this.setJumping(false);
    }

    /**
     * The point this rabbit should crawl toward when dealing with a horizontal hollow log: the
     * log's centre-line, one block past it along its axis (so the steering keeps pulling it through
     * the open end). Returns {@code null} whenever the rabbit is neither inside nor about to step
     * into a hollow log, leaving its normal hopping untouched.
     */
    @Unique
    private Vec3 noAddedSugar$hollowLogCrawlTarget() {
        Level level = this.level();
        BlockPos foot = this.blockPosition();
        BlockPos logPos = null;

        if (RabbitHollowLogNavigation.isHorizontalHollowLog(level, foot)) {
            logPos = foot;
        } else {
            Path path = this.getNavigation().getPath();
            if (path != null && !path.isDone()) {
                BlockPos next = path.getNextNodePos();
                if (RabbitHollowLogNavigation.isHorizontalHollowLog(level, next)) {
                    logPos = next;
                }
            }
        }
        if (logPos == null) {
            return null;
        }

        BlockState logState = level.getBlockState(logPos);
        Direction.Axis axis = RabbitHollowLogNavigation.hollowLogAxis(logState);
        int sign = noAddedSugar$crawlForwardSign(foot, logPos, axis);
        double interiorFloor = logPos.getY() + 0.125D;

        if (axis == Direction.Axis.X) {
            return new Vec3(logPos.getX() + 0.5D + sign, interiorFloor, logPos.getZ() + 0.5D);
        }
        return new Vec3(logPos.getX() + 0.5D, interiorFloor, logPos.getZ() + 0.5D + sign);
    }

    /** Which way (+1/-1) along the log axis the rabbit is travelling. */
    @Unique
    private int noAddedSugar$crawlForwardSign(BlockPos foot, BlockPos logPos, Direction.Axis axis) {
        // Approaching the log: head inward, from the rabbit's block toward the log.
        if (!foot.equals(logPos)) {
            int entering = axis == Direction.Axis.X
                    ? logPos.getX() - foot.getX()
                    : logPos.getZ() - foot.getZ();
            if (entering != 0) {
                return Integer.signum(entering);
            }
        }
        // Inside the log: follow the path's next node, which axis-only navigation keeps aligned.
        Path path = this.getNavigation().getPath();
        if (path != null && !path.isDone()) {
            BlockPos next = path.getNextNodePos();
            int ahead = axis == Direction.Axis.X
                    ? next.getX() - logPos.getX()
                    : next.getZ() - logPos.getZ();
            if (ahead != 0) {
                return Integer.signum(ahead);
            }
        }
        // Fall back to current momentum, then to facing, so it never stalls mid-log.
        double velocity = axis == Direction.Axis.X ? this.getDeltaMovement().x : this.getDeltaMovement().z;
        if (Math.abs(velocity) > 1.0E-3D) {
            return velocity > 0.0D ? 1 : -1;
        }
        Vec3 look = Vec3.directionFromRotation(0.0F, this.getYRot());
        double facing = axis == Direction.Axis.X ? look.x : look.z;
        return facing >= 0.0D ? 1 : -1;
    }
}
