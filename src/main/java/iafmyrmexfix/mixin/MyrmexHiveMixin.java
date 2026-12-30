package iafmyrmexfix.mixin;

import iafmyrmexfix.hive.IHive;
import iafmyrmexfix.hive.RoomTree;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

import java.util.ArrayList;
import java.util.List;

@Pseudo
@Mixin(targets = {
        "com.github.alexthe666.iceandfire.entity.MyrmexHive", // 1.7.1, 1.9.1, RotN
        "com.github.alexthe666.iceandfire.entity.util.MyrmexHive" // RLCraft
})
public abstract class MyrmexHiveMixin implements IHive {
    @Shadow(remap = false) private BlockPos center;
    @Shadow(remap = false) @Final private List<BlockPos> foodRooms;
    @Shadow(remap = false) @Final private List<BlockPos> babyRooms;
    @Shadow(remap = false) @Final private List<BlockPos> miscRooms;

    @Unique private RoomTree iafmyrmexfix$roomTree;

    @Override
    public BlockPos iafmyrmexfix$getCenter() {
        return this.center;
    }

    @Override
    public RoomTree iafmyrmexfix$getRoomTree() {
        List<BlockPos> rooms = new ArrayList<>();
        rooms.add(this.center);
        rooms.addAll(this.foodRooms);
        rooms.addAll(this.babyRooms);
        rooms.addAll(this.miscRooms);
        if (this.iafmyrmexfix$roomTree == null || !this.iafmyrmexfix$roomTree.isBuiltFrom(rooms))
            this.iafmyrmexfix$roomTree = new RoomTree(rooms);
        return this.iafmyrmexfix$roomTree;
    }
}
