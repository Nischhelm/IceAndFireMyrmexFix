package iafmyrmexfix.ai;

import com.github.alexthe666.iceandfire.entity.EntityMyrmexBase;
import iafmyrmexfix.hive.IHive;
import iafmyrmexfix.hive.RoomTree;
import net.minecraft.pathfinding.Path;
import net.minecraft.util.math.BlockPos;

/** Walks from room to room, mostly away from the queen */
public class AIMoveThroughHive extends AIMyrmex<EntityMyrmexBase> {
    private static final int MAX_HIVE_DISTANCE = 200;

    private Path path;

    public AIMoveThroughHive(EntityMyrmexBase myrmex) {
        super(myrmex);
    }

    @Override
    public boolean shouldExecute() {
        if (!this.isIdle() || this.isCarrying() || !this.myrmex.shouldMoveThroughHive() || !isInHive(this.myrmex)) return false;
        IHive hive = this.getHive();
        BlockPos pos = this.myrmex.getPosition();
        if (hive == null || hive.iafmyrmexfix$getCenter().distanceSq(pos) > MAX_HIVE_DISTANCE * MAX_HIVE_DISTANCE) return false;

        RoomTree.Room room = hive.iafmyrmexfix$getRoomTree().getNearestRoom(pos);
        RoomTree.Room nextRoom = this.myrmex.getRNG().nextInt(4) == 0 ? room.getRoomTowardsQueen() : room.getRandomRoomBehind(this.myrmex.getRNG());
        this.path = this.getPath(getGround(this.myrmex.world, nextRoom.getPos()));
        return this.path != null;
    }

    @Override
    public void startExecuting() {
        this.walk(this.path);
    }

    @Override
    public boolean shouldContinueExecuting() {
        return !this.myrmex.getNavigator().noPath() && !this.isCarrying();
    }
}
