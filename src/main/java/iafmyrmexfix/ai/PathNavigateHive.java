package iafmyrmexfix.ai;

import net.minecraft.entity.EntityLiving;
import net.minecraft.pathfinding.Path;
import net.minecraft.pathfinding.PathFinder;
import net.minecraft.pathfinding.PathNavigateGround;
import net.minecraft.pathfinding.PathPoint;
import net.minecraft.pathfinding.WalkNodeProcessor;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import javax.annotation.Nullable;

/** Ground navigation for the narrow and uneven tunnels of a hive */
public class PathNavigateHive extends PathNavigateGround {
    private static final double MAX_CENTERING_DISTANCE = 0.25;
    private static final int STUCK_CHECK_INTERVAL = 100;
    private static final double MIN_MOVED_DISTANCE_SQ = 2.25;
    private static final int MIN_TICKS_PER_POINT = 40;
    /** About three times as long as a myrmex usually needs */
    private static final int MAX_TICKS_PER_BLOCK = 15;

    private Vec3d lastPos = Vec3d.ZERO;
    private int lastPosTick;
    private Vec3d lastPoint = Vec3d.ZERO;
    private int pointTimeout;

    public PathNavigateHive(EntityLiving entity, World world) {
        super(entity, world);
    }

    @Override
    protected PathFinder getPathFinder() {
        this.nodeProcessor = new NodeProcessor();
        this.nodeProcessor.setCanEnterDoors(true);
        return new PathFinder(this.nodeProcessor);
    }

    /** Keeps falling myrmex heading for the point below them. Vanilla sends them on to the next one before they land */
    @Override
    protected boolean canNavigate() {
        return true;
    }

    /** Random positions are checked with this, which would load the chunks of far away ones */
    @Override
    public boolean canEntityStandOnPos(BlockPos pos) {
        return this.world.isBlockLoaded(pos) && super.canEntityStandOnPos(pos);
    }

    @Override
    protected void pathFollow() {
        if (!this.currentPath.isFinished() && this.entity.onGround) this.handleGap();
        if (!this.currentPath.isFinished()) super.pathFollow();
    }

    /** Myrmex are almost one block wide, so they don't fall into gaps of that size by themselves */
    private void handleGap() {
        int index = this.currentPath.getCurrentPathIndex();
        PathPoint point = this.currentPath.getPathPointFromIndex(index);
        double height = this.entity.posY - point.y;
        double distance = Math.max(Math.abs(this.entity.posX - point.x - 0.5), Math.abs(this.entity.posZ - point.z - 0.5));
        if (height < 1 || distance >= 0.5) return;

        boolean isDip = index + 1 < this.currentPath.getCurrentPathLength() && this.currentPath.getPathPointFromIndex(index + 1).y > point.y;
        if (isDip && height <= this.entity.stepHeight) this.currentPath.incrementPathIndex();
        else if (distance < MAX_CENTERING_DISTANCE) {
            this.entity.setPosition(point.x + 0.5, this.entity.posY, point.z + 0.5);
            // Entities on the ground step back out of the gap right away
            this.entity.onGround = false;
        }
    }

    @Override
    public boolean setPath(@Nullable Path path, double speed) {
        this.lastPos = this.getEntityPosition();
        this.lastPosTick = this.totalTicks;
        this.lastPoint = Vec3d.ZERO;
        return super.setPath(path, speed);
    }

    /** The vanilla timeout adds up over all points and uses real time, so it drops new paths after long walks and on slow servers */
    @Override
    protected void checkForStuck(Vec3d pos) {
        if (this.totalTicks - this.lastPosTick > STUCK_CHECK_INTERVAL) {
            if (pos.squareDistanceTo(this.lastPos) < MIN_MOVED_DISTANCE_SQ) this.clearPath();
            this.lastPos = pos;
            this.lastPosTick = this.totalTicks;
        }
        if (this.noPath()) return;

        Vec3d point = this.currentPath.getCurrentPos();
        if (!point.equals(this.lastPoint)) {
            this.lastPoint = point;
            this.pointTimeout = this.totalTicks + MIN_TICKS_PER_POINT + (int) (pos.distanceTo(point) * MAX_TICKS_PER_BLOCK);
        } else if (this.totalTicks > this.pointTimeout) this.clearPath();
    }

    private static class NodeProcessor extends WalkNodeProcessor {

        /** Leaves out diagonal steps past solid corners */
        @Override
        public int findPathOptions(PathPoint[] options, PathPoint current, PathPoint target, float maxDistance) {
            int count = super.findPathOptions(options, current, target, maxDistance);
            int kept = 0;
            for (int i = 0; i < count; i++)
                if (!this.isBlockedDiagonal(current, options[i])) options[kept++] = options[i];
            return kept;
        }

        private boolean isBlockedDiagonal(PathPoint from, PathPoint to) {
            if (from.x == to.x || from.z == to.z) return false;
            int y = Math.max(from.y, to.y);
            return this.isSolid(from.x, y, to.z) || this.isSolid(to.x, y, from.z);
        }

        private boolean isSolid(int x, int y, int z) {
            BlockPos pos = new BlockPos(x, y, z);
            return !this.blockaccess.getBlockState(pos).getBlock().isPassable(this.blockaccess, pos);
        }
    }
}
