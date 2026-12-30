package iafmyrmexfix.ai;

import com.github.alexthe666.iceandfire.entity.EntityMyrmexBase;
import com.github.alexthe666.iceandfire.entity.EntityMyrmexWorker;
import iafmyrmexfix.hive.IHive;
import iafmyrmexfix.hive.IHiveMember;
import iafmyrmexfix.hive.RoomTree;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.pathfinding.Path;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Walks from room to room, mostly away from the queen */
public class AIMoveThroughHive extends EntityAIBase {
    private static final int MAX_HIVE_DISTANCE = 200;

    private final EntityMyrmexBase myrmex;
    private Path path;

    public AIMoveThroughHive(EntityMyrmexBase myrmex) {
        this.myrmex = myrmex;
        this.setMutexBits(1);
    }

    @Override
    public boolean shouldExecute() {
        if (!this.myrmex.canMove() || !this.myrmex.shouldMoveThroughHive() || !this.myrmex.getNavigator().noPath()) return false;
        if (this.isCarrying() || this.myrmex.canSeeSky()) return false;

        IHive hive = IHiveMember.getHive(this.myrmex);
        BlockPos pos = this.myrmex.getPosition();
        if (hive == null || hive.iafmyrmexfix$getCenter().distanceSq(pos) > MAX_HIVE_DISTANCE * MAX_HIVE_DISTANCE) return false;

        RoomTree.Room room = hive.iafmyrmexfix$getRoomTree().getNearestRoom(pos);
        RoomTree.Room nextRoom = this.myrmex.getRNG().nextInt(4) == 0 ? room.getRoomTowardsQueen() : room.getRandomRoomBehind(this.myrmex.getRNG());
        this.path = this.myrmex.getNavigator().getPathToPos(getGround(this.myrmex.world, nextRoom.getPos()));
        return this.path != null;
    }

    @Override
    public void startExecuting() {
        this.myrmex.getNavigator().setPath(this.path, 1.0D);
    }

    @Override
    public boolean shouldContinueExecuting() {
        return !this.myrmex.getNavigator().noPath() && !this.isCarrying();
    }

    @Override
    public void resetTask() {
        this.path = null;
    }

    private boolean isCarrying() {
        return this.myrmex instanceof EntityMyrmexWorker
                && (((EntityMyrmexWorker) this.myrmex).holdingBaby() || !this.myrmex.getHeldItemMainhand().isEmpty());
    }

    private static BlockPos getGround(World world, BlockPos pos) {
        while (pos.getY() > 0 && world.isAirBlock(pos.down())) pos = pos.down();
        return pos;
    }
}
