package iafmyrmexfix.hive;

import net.minecraft.util.math.BlockPos;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * How the rooms of a hive are connected, with the queen's room as root.
 * Hives only store room positions, so every room is connected to the nearest room that's already in the tree.
 */
public class RoomTree {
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
            double minDistSq = Double.MAX_VALUE;
            for (BlockPos pos : missing) {
                Room nearest = this.getNearestRoom(pos);
                double distSq = nearest.pos.distanceSq(pos);
                if (distSq < minDistSq) {
                    next = pos;
                    parent = nearest;
                    minDistSq = distSq;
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

    public Room getNearestRoom(BlockPos pos) {
        Room nearest = this.root;
        for (Room room : this.rooms)
            if (room.pos.distanceSq(pos) < nearest.pos.distanceSq(pos)) nearest = room;
        return nearest;
    }

    public static class Room {
        private final BlockPos pos;
        private final Room parent;
        private final List<Room> children = new ArrayList<>();

        private Room(BlockPos pos, Room parent) {
            this.pos = pos;
            this.parent = parent;
        }

        public BlockPos getPos() {
            return this.pos;
        }

        /** The room itself if it's the queen's room */
        public Room getRoomTowardsQueen() {
            return this.parent == null ? this : this.parent;
        }

        /** The room itself if no rooms are behind it */
        public Room getRandomRoomBehind(Random rand) {
            return this.children.isEmpty() ? this : this.children.get(rand.nextInt(this.children.size()));
        }
    }
}
