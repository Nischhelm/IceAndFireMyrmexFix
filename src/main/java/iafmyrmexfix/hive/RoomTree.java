package iafmyrmexfix.hive;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Random;

/**
 * How the rooms of a hive are connected, with the queen's room as root.
 * Hives only store room positions. Generated tunnels are always straight along the x or z axis,
 * so every room is connected to the nearest room it could share such a tunnel with, or any other room if there is none.
 */
public class RoomTree {
    private static final int MAX_TUNNEL_HEIGHT_DIFFERENCE = 5;
    private static final int NO_STRAIGHT_TUNNEL = 1000;
    private static final int QUEEN_ROOM_RADIUS = 12;
    private static final int ROOM_RADIUS = 8;
    public static final int TUNNEL_RADIUS = 5;

    private final List<BlockPos> positions;
    private final Room root;
    private final List<Room> rooms = new ArrayList<>();

    /** @param positions the queen's room, followed by all other rooms */
    public RoomTree(List<BlockPos> positions) {
        this.positions = positions;
        this.root = new Room(positions.get(0), null);
        this.rooms.add(this.root);

        List<BlockPos> missing = new ArrayList<>(positions.subList(1, positions.size()));
        while (!missing.isEmpty()) {
            BlockPos next = null;
            Room parent = null;
            double minLength = Double.MAX_VALUE;
            for (BlockPos pos : missing) {
                Room connected = this.getConnectedRoom(pos);
                double length = getTunnelLength(connected.pos, pos);
                if (length < minLength) {
                    next = pos;
                    parent = connected;
                    minLength = length;
                }
            }
            missing.remove(next);
            Room room = new Room(next, parent);
            parent.children.add(room);
            this.rooms.add(room);
        }
    }

    public boolean isBuiltFrom(List<BlockPos> positions) {
        return this.positions.equals(positions);
    }

    private static double getTunnelLength(BlockPos from, BlockPos to) {
        boolean isStraight = (from.getX() == to.getX() || from.getZ() == to.getZ()) && Math.abs(from.getY() - to.getY()) <= MAX_TUNNEL_HEIGHT_DIFFERENCE;
        return Math.sqrt(from.distanceSq(to)) + (isStraight ? 0 : NO_STRAIGHT_TUNNEL);
    }

    /** The room the position is in or, inside of a tunnel, the nearer one of the two rooms it connects. Null if it's in neither. */
    @Nullable
    public Room getRoomAt(Vec3d pos) {
        for (Room room : this.rooms)
            if (isNearLine(pos, room.pos, room.pos, room == this.root ? QUEEN_ROOM_RADIUS : ROOM_RADIUS)) return room;
        for (Room room : this.rooms) {
            Room parent = room.parent;
            if (parent != null && getTunnelLength(parent.pos, room.pos) < NO_STRAIGHT_TUNNEL && isNearLine(pos, parent.pos, room.pos, TUNNEL_RADIUS))
                return pos.squareDistanceTo(new Vec3d(room.pos)) < pos.squareDistanceTo(new Vec3d(parent.pos)) ? room : parent;
        }
        return null;
    }

    public static boolean isNearLine(Vec3d pos, BlockPos from, BlockPos to, double distance) {
        Vec3d line = new Vec3d(to.subtract(from));
        Vec3d offset = pos.subtract(new Vec3d(from));
        double progress = from.equals(to) ? 0 : MathHelper.clamp(offset.dotProduct(line) / line.lengthSquared(), 0, 1);
        return offset.squareDistanceTo(line.scale(progress)) < distance * distance;
    }

    /** The room a tunnel ending at the position most likely comes from */
    public Room getConnectedRoom(BlockPos pos) {
        Room connected = this.root;
        for (Room room : this.rooms)
            if (getTunnelLength(room.pos, pos) < getTunnelLength(connected.pos, pos)) connected = room;
        return connected;
    }

    public Room getNearestRoom(BlockPos pos) {
        Room nearest = this.root;
        for (Room room : this.rooms)
            if (room.pos.distanceSq(pos) < nearest.pos.distanceSq(pos)) nearest = room;
        return nearest;
    }

    /** The room out of the given positions that is the fewest rooms away, null if none of them is in the tree */
    @Nullable
    public Room getNearestRoom(Room from, Collection<BlockPos> positions) {
        Room nearest = null;
        for (Room room : this.rooms)
            if (positions.contains(room.pos) && (nearest == null || from.getRoomsTo(room) < from.getRoomsTo(nearest))) nearest = room;
        return nearest;
    }

    public static class Room {
        private final BlockPos pos;
        private final Room parent;
        private final int depth;
        private final List<Room> children = new ArrayList<>();

        private Room(BlockPos pos, Room parent) {
            this.pos = pos;
            this.parent = parent;
            this.depth = parent == null ? 0 : parent.depth + 1;
        }

        public BlockPos getPos() {
            return this.pos;
        }

        /** The room itself if it's the queen's room */
        public Room getRoomTowardsQueen() {
            return this.parent == null ? this : this.parent;
        }

        /** The next room on the way to the target, the room itself if it's the target */
        public Room getRoomTowards(Room target) {
            Room room = target;
            while (room.depth > this.depth + 1) room = room.parent;
            return room.parent == this || room == this ? room : this.parent;
        }

        private int getRoomsTo(Room target) {
            int count = 0;
            for (Room room = this; room != target; room = room.getRoomTowards(target)) count++;
            return count;
        }

        /** The room itself if no rooms are behind it */
        public Room getRandomRoomBehind(Random rand) {
            return this.children.isEmpty() ? this : this.children.get(rand.nextInt(this.children.size()));
        }
    }
}
