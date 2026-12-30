package iafmyrmexfix.ai;

import net.minecraft.entity.EntityLiving;
import net.minecraft.pathfinding.PathFinder;
import net.minecraft.pathfinding.PathNavigateGround;
import net.minecraft.pathfinding.PathPoint;
import net.minecraft.pathfinding.WalkNodeProcessor;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Ground navigation for the narrow and uneven tunnels of a hive */
public class PathNavigateHive extends PathNavigateGround {

    public PathNavigateHive(EntityLiving entity, World world) {
        super(entity, world);
    }

    @Override
    protected PathFinder getPathFinder() {
        this.nodeProcessor = new NodeProcessor();
        this.nodeProcessor.setCanEnterDoors(true);
        return new PathFinder(this.nodeProcessor);
    }

    /** Myrmex are almost one block wide, so they walk over dips of that size instead of into them */
    @Override
    protected void pathFollow() {
        if (!this.currentPath.isFinished()) {
            PathPoint point = this.currentPath.getPathPointFromIndex(this.currentPath.getCurrentPathIndex());
            double height = this.entity.posY - point.y;
            if (height >= 1 && height <= this.entity.stepHeight && Math.abs(this.entity.posX - point.x - 0.5) < 0.5 && Math.abs(this.entity.posZ - point.z - 0.5) < 0.5)
                this.currentPath.incrementPathIndex();
        }
        if (!this.currentPath.isFinished()) super.pathFollow();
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
