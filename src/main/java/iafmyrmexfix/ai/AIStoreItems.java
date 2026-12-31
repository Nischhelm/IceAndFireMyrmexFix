package iafmyrmexfix.ai;

import com.github.alexthe666.iceandfire.entity.EntityMyrmexWorker;
import com.github.alexthe666.iceandfire.entity.tile.TileEntityMyrmexCocoon;
import iafmyrmexfix.hive.IHive;
import iafmyrmexfix.hive.RoomTree;
import net.minecraft.item.ItemStack;
import net.minecraft.pathfinding.Path;
import net.minecraft.pathfinding.PathPoint;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.items.ItemHandlerHelper;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Carries items room by room to a cocoon in the nearest food room that isn't full */
public class AIStoreItems extends AIMyrmex<EntityMyrmexWorker> {
    private static final int RETRY_DELAY = 200;

    private static final double REACH_SQ = 5.5;
    /** For cocoons myrmex can't get close to, for example because of leaves on top of them */
    private static final double BLOCKED_REACH_SQ = 20;
    private static final int MIN_PROGRESS = 2;

    private final List<BlockPos> fullRooms = new ArrayList<>();
    private final Set<BlockPos> unreachableCocoons = new HashSet<>();
    private Path path;
    private BlockPos cocoonPos;
    private double reachSq;
    private boolean endsAtCocoon;
    private int nextTry;

    public AIStoreItems(EntityMyrmexWorker myrmex) {
        super(myrmex);
    }

    @Override
    public boolean shouldExecute() {
        IHive hive = this.getHive();
        if (hive == null || this.myrmex.ticksExisted < this.nextTry || !this.isIdle()) return false;
        if (this.myrmex.getHeldItemMainhand().isEmpty() || this.myrmex.holdingBaby() || !isInHive(this.myrmex) || this.isInShaft(hive)) return false;

        List<BlockPos> foodRooms = new ArrayList<>(hive.iafmyrmexfix$getFoodRooms());
        foodRooms.removeAll(this.fullRooms);
        RoomTree tree = hive.iafmyrmexfix$getRoomTree();
        RoomTree.Room room = this.getCurrentRoom(hive);
        RoomTree.Room foodRoom = tree.getNearestRoom(room, foodRooms);
        if (foodRoom == null) {
            this.fullRooms.clear();
            this.unreachableCocoons.clear();
            this.nextTry = this.myrmex.ticksExisted + RETRY_DELAY;
            return false;
        }

        if (room != foodRoom) {
            this.cocoonPos = null;
            this.path = this.getPathThroughHive(foodRoom.getPos(), foodRoom);
            return this.path != null;
        }

        if (this.cocoonPos == null || this.unreachableCocoons.contains(this.cocoonPos) || this.getUsableCocoon(this.cocoonPos) == null)
            this.cocoonPos = this.findCocoon(foodRoom.getPos());
        if (this.cocoonPos == null) {
            this.fullRooms.add(foodRoom.getPos());
            return false;
        }
        this.endsAtCocoon = false;
        this.path = this.getPath(this.cocoonPos);
        if (this.leadsToCocoon()) return true;
        this.unreachableCocoons.add(this.cocoonPos);
        return false;
    }

    /** Whether the path ends in reach of the cocoon, or at least gets the myrmex closer to it */
    private boolean leadsToCocoon() {
        this.reachSq = REACH_SQ;
        if (this.isCocoonInReach()) return true;
        PathPoint end = this.path == null ? null : this.path.getFinalPathPoint();
        double distanceSq = end == null ? Double.MAX_VALUE : this.cocoonPos.distanceSq(end.x + 0.5, end.y, end.z + 0.5);
        this.endsAtCocoon = distanceSq < REACH_SQ;
        if (this.endsAtCocoon || Math.sqrt(distanceSq) <= Math.sqrt(this.myrmex.getDistanceSq(this.cocoonPos)) - MIN_PROGRESS) return true;

        this.reachSq = BLOCKED_REACH_SQ;
        this.endsAtCocoon = distanceSq < BLOCKED_REACH_SQ;
        return this.endsAtCocoon || this.isCocoonInReach();
    }

    private boolean isCocoonInReach() {
        return this.myrmex.getDistanceSq(this.cocoonPos) < this.reachSq;
    }

    @Override
    public void startExecuting() {
        this.walk(this.path);
    }

    @Override
    public boolean shouldContinueExecuting() {
        return !this.myrmex.getHeldItemMainhand().isEmpty() && (this.cocoonPos != null && this.isCocoonInReach() || !this.myrmex.getNavigator().noPath());
    }

    @Override
    public void updateTask() {
        if (this.cocoonPos == null || !this.isCocoonInReach()) return;
        TileEntityMyrmexCocoon cocoon = this.getUsableCocoon(this.cocoonPos);
        if (cocoon != null) this.myrmex.setHeldItem(EnumHand.MAIN_HAND, store(cocoon, this.myrmex.getHeldItemMainhand()));
        this.myrmex.getNavigator().clearPath();
        this.cocoonPos = null;
    }

    @Override
    public void resetTask() {
        // Got stuck on the way
        if (this.cocoonPos != null && this.endsAtCocoon && this.myrmex.getAttackTarget() == null) this.unreachableCocoons.add(this.cocoonPos);
    }

    private static ItemStack store(TileEntityMyrmexCocoon cocoon, ItemStack stack) {
        ItemStack rest = stack.copy();
        for (int i = 0; i < cocoon.getSizeInventory() && !rest.isEmpty(); i++) {
            ItemStack stored = cocoon.getStackInSlot(i);
            if (!stored.isEmpty() && !ItemHandlerHelper.canItemStacksStack(stored, rest)) continue;
            int count = Math.min(rest.getCount(), Math.min(cocoon.getInventoryStackLimit(), rest.getMaxStackSize()) - stored.getCount());
            if (count <= 0) continue;
            cocoon.setInventorySlotContents(i, ItemHandlerHelper.copyStackWithSize(rest, stored.getCount() + count));
            rest.shrink(count);
        }
        cocoon.markDirty();
        return rest.isEmpty() ? ItemStack.EMPTY : rest;
    }

    private BlockPos findCocoon(BlockPos room) {
        List<BlockPos> cocoons = new ArrayList<>();
        for (BlockPos pos : BlockPos.getAllInBoxMutable(room.add(-15, -7, -15), room.add(15, 7, 15)))
            if (this.getUsableCocoon(pos) != null && !this.unreachableCocoons.contains(pos)) cocoons.add(pos.toImmutable());
        return cocoons.isEmpty() ? null : cocoons.get(this.myrmex.getRNG().nextInt(cocoons.size()));
    }

    /** Null if there's no cocoon or it has no space for the held item */
    private TileEntityMyrmexCocoon getUsableCocoon(BlockPos pos) {
        TileEntity tile = this.myrmex.world.getTileEntity(pos);
        if (!(tile instanceof TileEntityMyrmexCocoon)) return null;
        TileEntityMyrmexCocoon cocoon = (TileEntityMyrmexCocoon) tile;
        return cocoon.isFull(this.myrmex.getHeldItemMainhand()) ? null : cocoon;
    }
}
