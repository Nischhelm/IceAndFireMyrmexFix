package iafmyrmexfix.ai;

import com.github.alexthe666.iceandfire.entity.EntityMyrmexBase;
import com.github.alexthe666.iceandfire.entity.EntityMyrmexWorker;
import iafmyrmexfix.hive.IHive;
import iafmyrmexfix.hive.IHiveMember;
import iafmyrmexfix.hive.RoomTree;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.RandomPositionGenerator;
import net.minecraft.pathfinding.Path;
import net.minecraft.pathfinding.PathPoint;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.Comparator;

/** Base of all tasks that move a myrmex around */
public abstract class AIMyrmex<T extends EntityMyrmexBase> extends EntityAIBase {
    private static final int SHAFT_RADIUS = 10;
    private static final int STUCK_TIME = 400;

    protected final T myrmex;
    private Vec3d lastStart;
    private int lastStartTick;

    protected AIMyrmex(T myrmex) {
        this.myrmex = myrmex;
        this.setMutexBits(1);
    }

    @Nullable
    protected IHive getHive() {
        return IHiveMember.getHive(this.myrmex);
    }

    protected boolean isIdle() {
        return this.myrmex.canMove() && this.myrmex.getAttackTarget() == null && this.myrmex.getNavigator().noPath();
    }

    protected boolean isCarrying() {
        return this.myrmex instanceof EntityMyrmexWorker
                && (((EntityMyrmexWorker) this.myrmex).holdingBaby() || !this.myrmex.getHeldItemMainhand().isEmpty());
    }

    @Nullable
    protected Path getPath(BlockPos pos) {
        return this.myrmex.getNavigator().getPathToPos(pos);
    }

    /** The upper end of the shaft that starts at the given entrance bottom, null if there is none */
    @Nullable
    protected static BlockPos getShaftTop(IHive hive, BlockPos bottom) {
        if (!hive.iafmyrmexfix$getEntranceBottoms().contains(bottom)) return null;
        return hive.iafmyrmexfix$getEntrances().stream()
                .min(Comparator.<BlockPos>comparingInt(top -> isGeneratedShaft(bottom, top) ? 0 : 1).thenComparingDouble(bottom::distanceSq)).orElse(null);
    }

    /** Generated shafts lead one block up for every block to the side */
    private static boolean isGeneratedShaft(BlockPos bottom, BlockPos top) {
        BlockPos shaft = top.subtract(bottom);
        return (shaft.getX() == 0 || shaft.getZ() == 0) && Math.abs(shaft.getX() + shaft.getZ()) == shaft.getY();
    }

    /** Whether the myrmex is between the hive and the surface */
    protected boolean isInShaft(IHive hive) {
        BlockPos bottom = hive.iafmyrmexfix$getNearestEntranceBottom(this.myrmex);
        BlockPos top = getShaftTop(hive, bottom);
        if (top == null || this.myrmex.posY <= bottom.getY() + 2) return false;
        return RoomTree.isNearLine(this.myrmex.getPositionVector(), bottom, top, SHAFT_RADIUS);
    }

    /** The nearest room can be behind a wall, so rooms connected to the tunnel the myrmex is in are preferred */
    protected RoomTree.Room getCurrentRoom(IHive hive) {
        RoomTree tree = hive.iafmyrmexfix$getRoomTree();
        Vec3d pos = this.myrmex.getPositionVector();
        RoomTree.Room room = tree.getRoomAt(pos);
        if (room != null) return room;
        for (BlockPos bottom : hive.iafmyrmexfix$getEntranceBottoms()) {
            RoomTree.Room connected = tree.getConnectedRoom(bottom);
            if (RoomTree.isNearLine(pos, connected.getPos(), bottom, RoomTree.TUNNEL_RADIUS)) return connected;
        }
        return tree.getNearestRoom(this.myrmex.getPosition());
    }

    /** The direct path if the target is near enough for the pathfinder, otherwise a path to the next room on the way */
    @Nullable
    protected Path getPathThroughHive(BlockPos target, RoomTree.Room targetRoom) {
        target = getGround(this.myrmex.world, target);
        Path path = this.getPath(target);
        PathPoint end = path == null ? null : path.getFinalPathPoint();
        if (end != null && target.distanceSq(end.x, end.y, end.z) < 25) return path;

        RoomTree.Room room = this.getCurrentRoom(this.getHive());
        Path nextPath = room == targetRoom ? null : this.getPath(getGround(this.myrmex.world, room.getRoomTowards(targetRoom).getPos()));
        return nextPath != null ? nextPath : path;
    }

    /** Moves to a random spot nearby, for when there is no path to the actual target */
    protected void moveSomewhereElse() {
        Vec3d pos = RandomPositionGenerator.findRandomTarget(this.myrmex, 5, 3);
        if (pos == null) return;
        Path path = this.getPath(new BlockPos(pos));
        if (path != null) this.setPath(path);
        else this.myrmex.getMoveHelper().setMoveTo(pos.x, pos.y, pos.z, 1.0D);
    }

    /** Moves somewhere else first if the last walk from here got stuck */
    protected void walk(@Nullable Path path) {
        Vec3d pos = this.myrmex.getPositionVector();
        boolean isStuck = this.lastStart != null && this.lastStart.squareDistanceTo(pos) < 1 && this.myrmex.ticksExisted - this.lastStartTick < STUCK_TIME;
        this.lastStart = isStuck ? null : pos;
        this.lastStartTick = this.myrmex.ticksExisted;
        if (isStuck) this.moveSomewhereElse();
        else this.setPath(path);
    }

    private void setPath(@Nullable Path path) {
        // Passengers overwrite the path of the entity they ride with their own every tick
        for (Entity passenger : this.myrmex.getPassengers())
            if (passenger instanceof EntityLiving) ((EntityLiving) passenger).getNavigator().setPath(path, 1.0D);
        this.myrmex.getNavigator().setPath(path, 1.0D);
    }

    /** The standing position below the given one */
    protected static BlockPos getGround(World world, BlockPos pos) {
        while (pos.getY() > 0 && world.isAirBlock(pos.down())) pos = pos.down();
        return pos;
    }

    /** The floor of a hive isn't always resin, so the positions of its rooms and tunnels count as well */
    protected static boolean isInHive(EntityMyrmexBase myrmex) {
        if (myrmex.canSeeSky()) return false;
        if (myrmex.isOnResin()) return true;
        IHive hive = IHiveMember.getHive(myrmex);
        if (hive == null) return false;
        Vec3d pos = myrmex.getPositionVector();
        RoomTree tree = hive.iafmyrmexfix$getRoomTree();
        if (tree.getRoomAt(pos) != null) return true;
        for (BlockPos bottom : hive.iafmyrmexfix$getEntranceBottoms()) {
            if (RoomTree.isNearLine(pos, tree.getConnectedRoom(bottom).getPos(), bottom, RoomTree.TUNNEL_RADIUS)) return true;
            BlockPos top = getShaftTop(hive, bottom);
            if (top != null && RoomTree.isNearLine(pos, bottom, top, RoomTree.TUNNEL_RADIUS)) return true;
        }
        return false;
    }
}
