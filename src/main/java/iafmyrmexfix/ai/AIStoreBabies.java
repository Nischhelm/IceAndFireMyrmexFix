package iafmyrmexfix.ai;

import com.github.alexthe666.iceandfire.entity.EntityMyrmexWorker;
import iafmyrmexfix.hive.IHive;
import iafmyrmexfix.hive.RoomTree;
import net.minecraft.entity.Entity;
import net.minecraft.pathfinding.Path;
import net.minecraft.util.math.BlockPos;

import java.util.Random;

/** Carries babies room by room to the nearest nursery, or to the queen's room if they are queens */
public class AIStoreBabies extends AIMyrmex<EntityMyrmexWorker> {
    private Path path;
    private BlockPos target;

    public AIStoreBabies(EntityMyrmexWorker myrmex) {
        super(myrmex);
    }

    @Override
    public boolean shouldExecute() {
        IHive hive = this.getHive();
        if (hive == null || !this.isIdle() || !this.myrmex.holdingBaby() || !isInHive(this.myrmex) || this.isInShaft(hive)) return false;

        RoomTree tree = hive.iafmyrmexfix$getRoomTree();
        RoomTree.Room room = this.getCurrentRoom(hive);
        RoomTree.Room targetRoom = tree.getNearestRoom(room, AIPickupBabies.getRooms(this.myrmex.getHeldEntity(), hive));
        if (targetRoom == null) return false;

        this.target = targetRoom.getPos();
        Random rand = this.myrmex.getRNG();
        this.path = this.getPathThroughHive(this.target.add(rand.nextInt(7) - 3, 0, rand.nextInt(7) - 3), targetRoom);
        return this.path != null;
    }

    @Override
    public void startExecuting() {
        this.walk(this.path);
    }

    @Override
    public boolean shouldContinueExecuting() {
        return this.myrmex.holdingBaby() && !this.myrmex.getNavigator().noPath();
    }

    @Override
    public void resetTask() {
        if (!this.myrmex.holdingBaby() || !AIPickupBabies.isInRoom(this.myrmex, this.target)) return;
        for (Entity baby : this.myrmex.getPassengers()) {
            baby.dismountRidingEntity();
            baby.copyLocationAndAnglesFrom(this.myrmex);
        }
    }
}
