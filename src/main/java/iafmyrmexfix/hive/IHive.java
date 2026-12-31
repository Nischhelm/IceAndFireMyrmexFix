package iafmyrmexfix.hive;

import com.github.alexthe666.iceandfire.world.MyrmexWorldData;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Implemented by MyrmexHive, which is in a different package depending on the Ice and Fire version.
 * Never reference MyrmexHive itself, that would only link with some of the versions.
 */
public interface IHive {
    BlockPos iafmyrmexfix$getCenter();

    int iafmyrmexfix$getRadius();

    RoomTree iafmyrmexfix$getRoomTree();

    UUID iafmyrmexfix$getUUID();

    boolean iafmyrmexfix$isOwnedBy(EntityPlayer player);

    void iafmyrmexfix$removeMember(Entity myrmex);

    /** Can be called by every member, hives only tick once per game tick */
    void iafmyrmexfix$tick(World world);

    void iafmyrmexfix$onQueenDeath();

    List<BlockPos> iafmyrmexfix$getFoodRooms();

    List<BlockPos> iafmyrmexfix$getNurseries();

    Set<BlockPos> iafmyrmexfix$getEntrances();

    Set<BlockPos> iafmyrmexfix$getEntranceBottoms();

    /** @param spread whether to use a random position further outside, instead of right in front of the entrance */
    BlockPos iafmyrmexfix$getNearestEntrance(Entity entity, boolean spread);

    BlockPos iafmyrmexfix$getNearestEntranceBottom(Entity entity);

    /** Whether the position is closer to the edge of any hive than the given distance */
    static boolean isAnyNear(World world, BlockPos pos, int distance) {
        for (Object hive : MyrmexWorldData.get(world).getHivelist())
            if (((IHive) hive).iafmyrmexfix$isNear(pos, distance)) return true;
        return false;
    }

    /** Using a myrmex staff creates such hives */
    default boolean iafmyrmexfix$isJunk() {
        return this.iafmyrmexfix$getRadius() == 0 && this.iafmyrmexfix$getCenter().equals(BlockPos.ORIGIN);
    }

    default boolean iafmyrmexfix$isNear(BlockPos pos, int distance) {
        double maxDistance = distance + this.iafmyrmexfix$getRadius();
        return this.iafmyrmexfix$getCenter().distanceSq(pos) <= maxDistance * maxDistance;
    }
}
