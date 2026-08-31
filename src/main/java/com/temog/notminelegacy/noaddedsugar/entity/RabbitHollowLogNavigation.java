package com.temog.notminelegacy.noaddedsugar.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.PathFinder;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;

/**
 * Ground navigation for vanilla rabbits that makes Quark hollow logs only traversable along the
 * log's own axis — entering and leaving through the open ends, never through a bark wall.
 *
 * <p>A hollow log's collision shape is a tube: open along the log axis, walled off on the four
 * perpendicular faces. Vanilla pathfinding sees the block as non-full-collision and therefore
 * treats it like open air reachable from any side, so rabbits get routed sideways into the bark
 * and jam. This evaluator rejects any path step that would cross one of those bark walls, leaving
 * only axis-aligned moves. As a side effect, <em>vertical</em> hollow logs become unreachable for a
 * ground rabbit (no horizontal move matches the Y axis) — which is correct, it cannot crawl up one.
 *
 * <p>Away from hollow logs the evaluator is identical to vanilla {@link WalkNodeEvaluator}: the only
 * blocks it special-cases are those in the {@code quark:hollow_logs} tag (which Quark and its addons
 * such as ascended_quark both contribute to), so non-Quark worlds see no behavioural change.
 *
 * <p>The smooth crawl-through movement itself (hop suppression + centre-line steering) lives in
 * {@code RabbitHollowLogCrawlMixin}; this class only fixes which paths the rabbit is willing to plan.
 */
public class RabbitHollowLogNavigation extends GroundPathNavigation {

    private static final TagKey<Block> QUARK_HOLLOW_LOGS =
            TagKey.create(Registries.BLOCK, new ResourceLocation("quark", "hollow_logs"));

    public RabbitHollowLogNavigation(Mob mob, Level level) {
        super(mob, level);
    }

    @Override
    protected PathFinder createPathFinder(int maxVisitedNodes) {
        this.nodeEvaluator = new HollowLogNodeEvaluator();
        this.nodeEvaluator.setCanPassDoors(true);
        return new PathFinder(this.nodeEvaluator, maxVisitedNodes);
    }

    /** A Quark hollow log laid horizontally — the only orientation a rabbit can crawl through. */
    public static boolean isHorizontalHollowLog(BlockGetter level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return isHollowLog(state)
                && state.hasProperty(RotatedPillarBlock.AXIS)
                && state.getValue(RotatedPillarBlock.AXIS).isHorizontal();
    }

    public static boolean isHollowLog(BlockState state) {
        return state.is(QUARK_HOLLOW_LOGS);
    }

    public static Direction.Axis hollowLogAxis(BlockState state) {
        return state.getValue(RotatedPillarBlock.AXIS);
    }

    private static final class HollowLogNodeEvaluator extends WalkNodeEvaluator {
        @Override
        protected Node findAcceptedNode(int x, int y, int z, int verticalDeltaLimit,
                                        double nodeFloorLevel, Direction direction, BlockPathTypes pathType) {
            if (crossesHollowLogWall(x, y, z, direction)) {
                return null;
            }
            return super.findAcceptedNode(x, y, z, verticalDeltaLimit, nodeFloorLevel, direction, pathType);
        }

        /** True if moving {@code direction} into (x,y,z) would cross a hollow-log bark wall, either
         *  entering the destination or leaving the source. */
        private boolean crossesHollowLogWall(int x, int y, int z, Direction direction) {
            Direction.Axis moveAxis = direction.getAxis();
            BlockPos target = new BlockPos(x, y, z);
            if (isMisalignedHollowLog(target, moveAxis)) {
                return true;
            }
            BlockPos source = target.relative(direction.getOpposite());
            return isMisalignedHollowLog(source, moveAxis);
        }

        private boolean isMisalignedHollowLog(BlockPos pos, Direction.Axis moveAxis) {
            BlockState state = this.level.getBlockState(pos);
            if (!isHollowLog(state) || !state.hasProperty(RotatedPillarBlock.AXIS)) {
                return false;
            }
            return state.getValue(RotatedPillarBlock.AXIS) != moveAxis;
        }
    }
}
