package iafmyrmexfix.ai;

import com.github.alexthe666.iceandfire.entity.EntityMyrmexBase;
import iafmyrmexfix.hive.IHive;
import net.minecraft.pathfinding.Path;
import net.minecraft.pathfinding.PathPoint;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/** Walks room by room to the nearest entrance, climbs up its shaft in short stretches and walks outside */
public class AILeaveHive extends AIMyrmex<EntityMyrmexBase> {
    private static final int RETRY_DELAY = 50;
    private static final int MAX_FAILURES = 3;
    private static final int PATH_DELAY = 5;
    private static final int CLIMB_HEIGHT = 8;
    private static final int MIN_PROGRESS = 2;

    private int nextTry;
    private int failures;
    private int ticksWithoutPath;
    private boolean isWalkingToShaft;

    public AILeaveHive(EntityMyrmexBase myrmex) {
        super(myrmex);
    }

    @Override
    public boolean shouldExecute() {
        return this.myrmex.ticksExisted >= this.nextTry && this.isIdle() && !this.myrmex.isEnteringHive && this.shouldLeave();
    }

    @Override
    public boolean shouldContinueExecuting() {
        return this.failures < MAX_FAILURES && this.shouldLeave();
    }

    private boolean shouldLeave() {
        return this.getHive() != null && this.myrmex.canMove() && this.myrmex.shouldLeaveHive() && (isInHive(this.myrmex) || this.myrmex.isOnResin());
    }

    @Override
    public void startExecuting() {
        this.failures = 0;
        this.ticksWithoutPath = PATH_DELAY;
        this.isWalkingToShaft = false;
    }

    @Override
    public void updateTask() {
        BlockPos bottom = this.getHive().iafmyrmexfix$getNearestEntranceBottom(this.myrmex);
        if (this.isWalkingToShaft && this.hasReachedShaft(bottom)) {
            this.isWalkingToShaft = false;
            this.myrmex.getNavigator().clearPath();
        }
        // The delay lets workers pick up items and babies on the way
        if (!this.myrmex.getNavigator().noPath() || this.ticksWithoutPath++ < PATH_DELAY) return;
        this.ticksWithoutPath = 0;

        Path path = this.getNextPath(bottom);
        if (path != null) {
            this.failures = 0;
            this.walk(path);
        } else {
            this.failures++;
            this.isWalkingToShaft = false;
            this.moveSomewhereElse();
        }
    }

    @Override
    public void resetTask() {
        // Gives other tasks the chance to move the myrmex somewhere it can find the way from
        if (this.failures >= MAX_FAILURES) this.nextTry = this.myrmex.ticksExisted + RETRY_DELAY;
    }

    private boolean hasReachedShaft(BlockPos bottom) {
        return this.myrmex.getDistanceSq(bottom) < 20 || this.isInShaft(this.getHive()) || !this.getHive().iafmyrmexfix$getEntranceBottoms().contains(bottom);
    }

    private Path getNextPath(BlockPos bottom) {
        IHive hive = this.getHive();
        this.isWalkingToShaft = !this.hasReachedShaft(bottom);
        if (this.isWalkingToShaft) return this.getPathThroughHive(bottom, hive.iafmyrmexfix$getRoomTree().getConnectedRoom(bottom));

        BlockPos top = getShaftTop(hive, bottom);
        if (top != null && this.myrmex.posY < top.getY() - 4) {
            // The shaft leads straight from the bottom to the top
            double progress = MathHelper.clamp((this.myrmex.posY + CLIMB_HEIGHT - bottom.getY()) / (top.getY() - bottom.getY()), 0, 1);
            Path path = this.getPathCloserTo(new BlockPos(new Vec3d(bottom).add(new Vec3d(top.subtract(bottom)).scale(progress))));
            if (path != null) return path;
        }

        BlockPos center = hive.iafmyrmexfix$getCenter();
        BlockPos entrance = hive.iafmyrmexfix$getNearestEntrance(this.myrmex, false);
        BlockPos outside = hive.iafmyrmexfix$getNearestEntrance(this.myrmex, true);
        // The random offset can lead back into the hive
        Path path = center.distanceSq(outside) > center.distanceSq(entrance) ? this.getPathCloserTo(outside) : null;
        return path != null ? path : this.getPathCloserTo(entrance);
    }

    private Path getPathCloserTo(BlockPos target) {
        target = getGround(this.myrmex.world, target);
        Path path = this.getPath(target);
        PathPoint end = path == null ? null : path.getFinalPathPoint();
        if (end == null) return null;
        double distance = Math.sqrt(target.distanceSq(end.x, end.y, end.z));
        return distance <= this.myrmex.getDistance(target.getX(), target.getY(), target.getZ()) - MIN_PROGRESS ? path : null;
    }
}
