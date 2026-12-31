package iafmyrmexfix.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import iafmyrmexfix.MyrmexConfig;
import iafmyrmexfix.hive.IHive;
import iafmyrmexfix.hive.IHiveMember;
import iafmyrmexfix.hive.QueenSuccession;
import iafmyrmexfix.hive.RoomTree;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;

@Pseudo
@Mixin(targets = {
        "com.github.alexthe666.iceandfire.entity.MyrmexHive", // 1.7.1, 1.9.1, RotN
        "com.github.alexthe666.iceandfire.entity.util.MyrmexHive" // RLCraft
})
public abstract class MyrmexHiveMixin implements IHive {
    @Shadow(remap = false) private World world;
    @Shadow(remap = false) private BlockPos center;
    @Shadow(remap = false) private int villageRadius;
    @Shadow(remap = false) @Final private List<BlockPos> foodRooms;
    @Shadow(remap = false) @Final private List<BlockPos> babyRooms;
    @Shadow(remap = false) @Final private List<BlockPos> miscRooms;
    @Shadow(remap = false) @Final private List<UUID> myrmexList;
    @Shadow(remap = false) @Final private Map<BlockPos, EnumFacing> entrances;
    @Shadow(remap = false) @Final private Map<BlockPos, EnumFacing> entranceBottoms;
    @Shadow(remap = false) public UUID hiveUUID;
    @Shadow(remap = false) public boolean hasOwner;
    @Shadow(remap = false) public UUID ownerUUID;

    @Shadow(remap = false) public abstract void tick(int tickCounter, World world);
    @Shadow(remap = false) public abstract BlockPos getClosestEntranceToEntity(Entity entity, Random random, boolean randomize);
    @Shadow(remap = false) public abstract BlockPos getClosestEntranceBottomToEntity(Entity entity, Random random);

    @Unique private static final String iafmyrmexfix$ONLY_LIVING_MEMBERS = "iafmyrmexfix:OnlyLivingMembers";

    @Unique private static final String iafmyrmexfix$NEEDS_QUEEN = "iafmyrmexfix:NeedsQueen";
    @Unique private static final int iafmyrmexfix$SUCCESSION_INTERVAL = 20;

    @Unique private RoomTree iafmyrmexfix$roomTree;
    @Unique private long iafmyrmexfix$lastTick = -1;
    @Unique private boolean iafmyrmexfix$needsQueen;

    @Override
    public BlockPos iafmyrmexfix$getCenter() {
        return this.center;
    }

    @Override
    public int iafmyrmexfix$getRadius() {
        return this.villageRadius;
    }

    @Override
    public UUID iafmyrmexfix$getUUID() {
        return this.hiveUUID;
    }

    @Override
    public boolean iafmyrmexfix$isOwnedBy(EntityPlayer player) {
        return this.hasOwner && player.getUniqueID().equals(this.ownerUUID);
    }

    @Override
    public void iafmyrmexfix$removeMember(Entity myrmex) {
        this.myrmexList.remove(myrmex.getUniqueID());
    }

    @Override
    public void iafmyrmexfix$onQueenDeath() {
        this.iafmyrmexfix$needsQueen = true;
    }

    @Override
    public void iafmyrmexfix$tick(World world) {
        this.tick(0, world);
    }

    /** Queens tick their hive as well */
    @WrapMethod(method = "tick", remap = false)
    private void iafmyrmexfix_tickOnce(int tickCounter, World world, Operation<Void> original) {
        long time = world.getTotalWorldTime();
        if (time == this.iafmyrmexfix$lastTick) return;
        this.iafmyrmexfix$lastTick = time;
        original.call(tickCounter, world);
        if (this.iafmyrmexfix$needsQueen && MyrmexConfig.hiveGrowth.replaceDeadQueens && this.world != null && time % iafmyrmexfix$SUCCESSION_INTERVAL == 0)
            this.iafmyrmexfix$needsQueen = !QueenSuccession.findQueen(this, this.world);
    }

    /** The staff asks for the queen, not all loaded queens have a hive */
    @ModifyExpressionValue(method = "getQueen", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;getEntities(Ljava/lang/Class;Lcom/google/common/base/Predicate;)Ljava/util/List;"))
    private List<Entity> iafmyrmexfix_ignoreQueensWithoutHive(List<Entity> queens) {
        queens.removeIf(queen -> IHiveMember.getHive(queen) == null);
        return queens;
    }

    /** Myrmex set the world of their hive to the one they are in, which can be a different dimension */
    @WrapMethod(method = "setWorld", remap = false)
    private void iafmyrmexfix_stayInWorld(World world, Operation<Void> original) {
        if (this.world == null) original.call(world);
    }

    /**
     * Without this mod the saved members also contain dead myrmex, so they are ignored. Living ones add themselves when they get loaded.
     * Hives that already have members get read again when a player changes them, the player's data about members and queen can be outdated.
     */
    @WrapMethod(method = "readVillageDataFromNBT", remap = false)
    private void iafmyrmexfix_keepLivingMembers(NBTTagCompound compound, Operation<Void> original) {
        List<UUID> members = new ArrayList<>(this.myrmexList);
        original.call(compound);
        if (members.isEmpty()) this.iafmyrmexfix$needsQueen = compound.getBoolean(iafmyrmexfix$NEEDS_QUEEN);
        if (members.isEmpty() && compound.getBoolean(iafmyrmexfix$ONLY_LIVING_MEMBERS)) return;
        this.myrmexList.clear();
        this.myrmexList.addAll(members);
    }

    @Inject(method = "writeVillageDataToNBT", at = @At("RETURN"), remap = false)
    private void iafmyrmexfix_markLivingMembers(NBTTagCompound compound, CallbackInfo ci) {
        compound.setBoolean(iafmyrmexfix$ONLY_LIVING_MEMBERS, true);
        compound.setBoolean(iafmyrmexfix$NEEDS_QUEEN, this.iafmyrmexfix$needsQueen);
    }

    @ModifyExpressionValue(method = "repopulate", at = @At(value = "CONSTANT", args = "intValue=9"), remap = false)
    private int iafmyrmexfix_setMyrmexPerRoom(int original) {
        return MyrmexConfig.hiveGrowth.myrmexPerRoom;
    }

    // modifyPlayerReputation tells the player when a limit is crossed

    @ModifyExpressionValue(method = {"modifyPlayerReputation", "isPlayerReputationTooLowToFight"}, at = @At(value = "CONSTANT", args = "intValue=25"), remap = false)
    private int iafmyrmexfix_setPeaceLimit(int original) {
        return MyrmexConfig.reputation.peace;
    }

    @ModifyExpressionValue(method = {"modifyPlayerReputation", "isPlayerReputationTooLowToTrade"}, at = @At(value = "CONSTANT", args = "intValue=50"), remap = false)
    private int iafmyrmexfix_setTradingLimit(int original) {
        return MyrmexConfig.reputation.trading;
    }

    @ModifyExpressionValue(method = {"modifyPlayerReputation", "canPlayerCommandHive"}, at = @At(value = "CONSTANT", args = "intValue=75"), remap = false)
    private int iafmyrmexfix_setCommandingLimit(int original) {
        return MyrmexConfig.reputation.commanding;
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
