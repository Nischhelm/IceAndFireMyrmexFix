package iafmyrmexfix.hive;

import net.minecraft.util.math.BlockPos;

/**
 * Implemented by MyrmexHive, which is in a different package depending on the Ice and Fire version.
 * Never reference MyrmexHive itself, that would only link with some of the versions.
 */
public interface IHive {
    BlockPos iafmyrmexfix$getCenter();

    RoomTree iafmyrmexfix$getRoomTree();
}
