package iafmyrmexfix.ai;

import com.github.alexthe666.iceandfire.entity.EntityMyrmexWorker;
import com.github.alexthe666.iceandfire.entity.tile.TileEntityMyrmexCocoon;
import iafmyrmexfix.hive.IHive;
import iafmyrmexfix.hive.RoomTree;
import net.minecraft.item.ItemStack;
import net.minecraft.pathfinding.Path;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.items.ItemHandlerHelper;

import java.util.ArrayList;
import java.util.List;

/** Carries items room by room to a cocoon in the nearest food room that isn't full */
public class AIStoreItems extends AIMyrmex<EntityMyrmexWorker> {
    private static final int RETRY_DELAY = 200;

    private final List<BlockPos> fullRooms = new ArrayList<>();
    private Path path;
    private BlockPos cocoonPos;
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
        RoomTree.Room room = tree.getNearestRoom(this.myrmex.getPosition());
        RoomTree.Room foodRoom = tree.getNearestRoom(room, foodRooms);
        if (foodRoom == null) {
            this.fullRooms.clear();
            this.nextTry = this.myrmex.ticksExisted + RETRY_DELAY;
            return false;
        }

        this.cocoonPos = null;
        if (room == foodRoom) {
            this.cocoonPos = this.findCocoon(foodRoom.getPos());
            if (this.cocoonPos == null) {
                this.fullRooms.add(foodRoom.getPos());
                return false;
            }
        }
        this.path = this.cocoonPos != null ? this.getPath(this.cocoonPos) : this.getPathThroughHive(foodRoom.getPos(), foodRoom);
        return this.path != null;
    }

    @Override
    public void startExecuting() {
        this.walk(this.path);
    }

    @Override
    public boolean shouldContinueExecuting() {
        return !this.myrmex.getHeldItemMainhand().isEmpty() && !this.myrmex.getNavigator().noPath();
    }

    @Override
    public void updateTask() {
        if (this.cocoonPos == null || this.myrmex.getDistanceSq(this.cocoonPos) >= 5.5D) return;
        TileEntityMyrmexCocoon cocoon = this.getUsableCocoon(this.cocoonPos);
        if (cocoon != null) this.myrmex.setHeldItem(EnumHand.MAIN_HAND, store(cocoon, this.myrmex.getHeldItemMainhand()));
        this.myrmex.getNavigator().clearPath();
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
            if (this.getUsableCocoon(pos) != null) cocoons.add(pos.toImmutable());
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
