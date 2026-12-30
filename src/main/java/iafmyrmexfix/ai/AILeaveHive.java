package iafmyrmexfix.ai;

import com.github.alexthe666.iceandfire.entity.EntityMyrmexBase;
import iafmyrmexfix.hive.IHive;
import net.minecraft.pathfinding.Path;
import net.minecraft.pathfinding.PathPoint;
import net.minecraft.util.math.BlockPos;

public class AILeaveHive extends AIMyrmex<EntityMyrmexBase> {
    private static final int RETRY_DELAY = 50;

    private Path path;
    private int nextTry;

    public AILeaveHive(EntityMyrmexBase myrmex) {
        super(myrmex);
    }

    @Override
    public boolean shouldExecute() {
        IHive hive = this.getHive();
        if (hive == null || this.myrmex.ticksExisted < this.nextTry || !this.isIdle() || this.myrmex.isEnteringHive) return false;
        if (!this.myrmex.shouldLeaveHive() || !isInHive(this.myrmex) && !isOnHiveBlock(this.myrmex)) return false;

        this.path = this.getPathCloseTo(getGround(this.myrmex.world, this.getTargetOutside(hive)));
        if (this.path == null) this.path = this.getPathCloseTo(hive.iafmyrmexfix$getNearestEntranceBottom(this.myrmex));
        if (this.path == null) {
            BlockPos room = hive.iafmyrmexfix$getRoomTree().getNearestRoom(this.myrmex.getPosition()).getRoomTowardsQueen().getPos();
            this.path = this.getPathCloseTo(getGround(this.myrmex.world, room));
        }
        // Gives other tasks the chance to move the myrmex somewhere it can find the way from
        if (this.path == null) this.nextTry = this.myrmex.ticksExisted + RETRY_DELAY;
        return this.path != null;
    }

    private BlockPos getTargetOutside(IHive hive) {
        BlockPos center = hive.iafmyrmexfix$getCenter();
        BlockPos entrance = hive.iafmyrmexfix$getNearestEntrance(this.myrmex, false);
        BlockPos target = hive.iafmyrmexfix$getNearestEntrance(this.myrmex, true);
        // The random offset can lead back into the hive
        return center.distanceSq(target) > center.distanceSq(entrance) ? target : entrance;
    }

    /** Null if the path ends too far away from the target */
    private Path getPathCloseTo(BlockPos target) {
        Path path = this.getPath(target);
        PathPoint end = path == null ? null : path.getFinalPathPoint();
        if (end == null) return null;
        int x = end.x - target.getX();
        int z = end.z - target.getZ();
        return x * x + z * z > 45 * 45 || Math.abs(end.y - target.getY()) > 15 ? null : path;
    }

    @Override
    public void startExecuting() {
        this.walk(this.path);
    }

    @Override
    public boolean shouldContinueExecuting() {
        return !this.myrmex.getNavigator().noPath() && this.myrmex.shouldLeaveHive();
    }
}
