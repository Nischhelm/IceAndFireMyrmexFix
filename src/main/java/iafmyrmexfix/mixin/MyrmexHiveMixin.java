package iafmyrmexfix.mixin;

import iafmyrmexfix.hive.IHive;
import iafmyrmexfix.hive.RoomTree;
import net.minecraft.entity.Entity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

@Pseudo
@Mixin(targets = {
        "com.github.alexthe666.iceandfire.entity.MyrmexHive", // 1.7.1, 1.9.1, RotN
        "com.github.alexthe666.iceandfire.entity.util.MyrmexHive" // RLCraft
})
public abstract class MyrmexHiveMixin implements IHive {
    @Shadow(remap = false) private BlockPos center;
    @Shadow(remap = false) private int villageRadius;
    @Shadow(remap = false) @Final private List<BlockPos> foodRooms;
    @Shadow(remap = false) @Final private List<BlockPos> babyRooms;
    @Shadow(remap = false) @Final private List<BlockPos> miscRooms;
    @Shadow(remap = false) @Final private Map<BlockPos, EnumFacing> entrances;
    @Shadow(remap = false) @Final private Map<BlockPos, EnumFacing> entranceBottoms;

    @Shadow(remap = false) public abstract BlockPos getClosestEntranceToEntity(Entity entity, Random random, boolean randomize);
    @Shadow(remap = false) public abstract BlockPos getClosestEntranceBottomToEntity(Entity entity, Random random);

    @Unique private RoomTree iafmyrmexfix$roomTree;

    @Override
    public BlockPos iafmyrmexfix$getCenter() {
        return this.center;
    }

    @Override
    public int iafmyrmexfix$getRadius() {
        return this.villageRadius;
    }

    @Override
    public List<BlockPos> iafmyrmexfix$getFoodRooms() {
        return this.foodRooms;
    }

    @Override
    public List<BlockPos> iafmyrmexfix$getNurseries() {
        return this.babyRooms;
    }

    @Override
    public Set<BlockPos> iafmyrmexfix$getEntrances() {
        return this.entrances.keySet();
    }

    @Override
    public Set<BlockPos> iafmyrmexfix$getEntranceBottoms() {
        return this.entranceBottoms.keySet();
    }

    @Override
    public BlockPos iafmyrmexfix$getNearestEntrance(Entity entity, boolean spread) {
        return this.getClosestEntranceToEntity(entity, entity.world.rand, spread);
    }

    @Override
    public BlockPos iafmyrmexfix$getNearestEntranceBottom(Entity entity) {
        return this.getClosestEntranceBottomToEntity(entity, entity.world.rand);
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
