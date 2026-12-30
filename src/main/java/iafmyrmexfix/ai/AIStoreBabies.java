package iafmyrmexfix.ai;

import com.github.alexthe666.iceandfire.entity.EntityMyrmexWorker;
import iafmyrmexfix.hive.IHive;
import iafmyrmexfix.hive.RoomTree;
import net.minecraft.entity.Entity;
import net.minecraft.pathfinding.Path;
import net.minecraft.util.math.BlockPos;

import java.util.Random;

/** Carries babies room by room to the nearest nursery */
public class AIStoreBabies extends AIMyrmex<EntityMyrmexWorker> {
    private Path path;
    private BlockPos nursery;

    public AIStoreBabies(EntityMyrmexWorker myrmex) {
        super(myrmex);
    }

    @Override
    public boolean shouldExecute() {
        IHive hive = this.getHive();
        if (hive == null || !this.isIdle() || !this.myrmex.holdingBaby() || !isInHive(this.myrmex) || this.isInShaft(hive)) return false;

        RoomTree tree = hive.iafmyrmexfix$getRoomTree();
        RoomTree.Room room = tree.getNearestRoom(this.myrmex.getPosition());
        RoomTree.Room nurseryRoom = tree.getNearestRoom(room, hive.iafmyrmexfix$getNurseries());
        if (nurseryRoom == null) return false;

        this.nursery = nurseryRoom.getPos();
        Random rand = this.myrmex.getRNG();
        this.path = this.getPathThroughHive(this.nursery.add(rand.nextInt(7) - 3, 0, rand.nextInt(7) - 3), nurseryRoom);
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
        if (!this.myrmex.holdingBaby() || !AIPickupBabies.isInNursery(this.myrmex, this.nursery)) return;
        for (Entity baby : this.myrmex.getPassengers()) {
            baby.dismountRidingEntity();
            baby.copyLocationAndAnglesFrom(this.myrmex);
        }
    }
}
