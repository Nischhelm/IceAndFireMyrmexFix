package iafmyrmexfix.mixin;

import com.github.alexthe666.iceandfire.entity.EntityMyrmexBase;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import iafmyrmexfix.MyrmexConfig;
import iafmyrmexfix.hive.HiveDecoration;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.common.BiomeDictionary;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Random;

/** Some methods have an additional MyrmexHive parameter in RLCraft Edition, so their descriptors are left out */
@Pseudo
@Mixin(targets = {
        "com.github.alexthe666.iceandfire.world.gen.WorldGenMyrmexHive", // 1.9.1, RotN
        "com.github.alexthe666.iceandfire.structures.WorldGenMyrmexHive" // 1.7.1, RLCraft
})
public abstract class WorldGenMyrmexHiveMixin {
    @Shadow(remap = false) private int entrances;
    @Shadow(remap = false) private boolean small;
    @Shadow(remap = false) @Final private boolean jungle;
    @Shadow(remap = false) @Final private static IBlockState DESERT_RESIN;
    @Shadow(remap = false) @Final private static IBlockState JUNGLE_RESIN;

    @Shadow(remap = false) public abstract void generateSphere(World world, Random rand, BlockPos position, int size, int height, IBlockState fill);

    @Unique private static final int iafmyrmexfix$MAX_RAMP_EXTENSION = 8;
    @Unique private static final int iafmyrmexfix$ROOM_RAMP_LENGTH = 6;

    @Unique private int iafmyrmexfix$workers;
    @Unique private int iafmyrmexfix$soldiers;
    @Unique private int iafmyrmexfix$sentinels;
    @Unique private int iafmyrmexfix$rooms;
    @Unique private int iafmyrmexfix$nextRoomChance;

    // The lowest height of a chunk is Integer.MAX_VALUE if it isn't calculated yet
    @ModifyVariable(method = {"generate", "func_180709_b"}, at = @At("HEAD"), argsOnly = true, remap = false)
    private BlockPos iafmyrmexfix_limitHeight(BlockPos pos) {
        return pos.getY() < 256 ? pos : new BlockPos(pos.getX(), 15, pos.getZ());
    }

    @Inject(method = {"generate", "func_180709_b"}, at = @At("HEAD"), remap = false)
    private void iafmyrmexfix_prepare(World world, Random rand, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        MyrmexConfig.Inhabitants config = MyrmexConfig.hiveGeneration.inhabitants;
        this.iafmyrmexfix$workers = HiveDecoration.getRandomCount(rand, config.minWorkers, config.maxWorkers);
        this.iafmyrmexfix$soldiers = HiveDecoration.getRandomCount(rand, config.minSoldiers, config.maxSoldiers);
        this.iafmyrmexfix$sentinels = HiveDecoration.getRandomCount(rand, config.minSentinels, config.maxSentinels);
        this.iafmyrmexfix$rooms = 0;
    }

    // ---- Tunnels start further inside of the queen's room and one block lower, so there is no step myrmex get stuck on

    @ModifyExpressionValue(method = {"generateHive", "generateMainRoom"}, at = @At(value = "CONSTANT", args = "intValue=9"), remap = false)
    private int iafmyrmexfix_startTunnelsFurtherInside(int distance) {
        return distance - 1;
    }

    @ModifyExpressionValue(method = {"generateHive", "generateMainRoom"}, at = @At(value = "CONSTANT", args = "intValue=15"), remap = false)
    private int iafmyrmexfix_keepEndOfTunnels(int length) {
        return length + 1;
    }

    @ModifyArg(method = {"generateHive", "generateMainRoom"}, at = @At(value = "INVOKE", target = "generatePath", remap = false), remap = false)
    private BlockPos iafmyrmexfix_lowerTunnels(BlockPos pos) {
        return pos.down();
    }

    /** Rooms can be more than one block lower than their tunnels, which is too high for myrmex */
    @Inject(method = "generatePath", at = @At("RETURN"), remap = false)
    private void iafmyrmexfix_addTunnelRamps(CallbackInfo ci, @Local(argsOnly = true) World world, @Local(argsOnly = true) BlockPos start, @Local(argsOnly = true, ordinal = 0) int length, @Local(argsOnly = true) EnumFacing direction) {
        for (int side = -1; side <= 1; side++) this.iafmyrmexfix$removeSteps(world, start.offset(direction.rotateY(), side), length, direction);
    }

    /** Raises the floor of the tunnel and the rooms at its ends until there are no steps higher than one block. Does nothing if there is no tunnel. */
    @Unique
    private void iafmyrmexfix$removeSteps(World world, BlockPos start, int length, EnumFacing direction) {
        for (int i = 0; i < length; i++) if (!iafmyrmexfix$isFree(world, start.offset(direction, i))) return;
        int first = 0;
        while (first > -iafmyrmexfix$ROOM_RAMP_LENGTH && iafmyrmexfix$isFree(world, start.offset(direction, first - 1))) first--;
        int last = length - 1;
        while (last < length + iafmyrmexfix$ROOM_RAMP_LENGTH && iafmyrmexfix$isFree(world, start.offset(direction, last + 1))) last++;

        int[] heights = new int[last - first + 1];
        int[] floors = new int[heights.length];
        for (int i = 0; i < floors.length; i++) {
            BlockPos pos = start.offset(direction, first + i);
            while (pos.getY() > 1 && iafmyrmexfix$isFree(world, pos.down())) pos = pos.down();
            heights[i] = floors[i] = pos.getY();
        }
        for (int i = 1; i < heights.length; i++) heights[i] = Math.max(heights[i], heights[i - 1] - 1);
        for (int i = heights.length - 2; i >= 0; i--) heights[i] = Math.max(heights[i], heights[i + 1] - 1);

        for (int i = 0; i < heights.length; i++) {
            BlockPos pos = start.offset(direction, first + i);
            for (int y = floors[i]; y < heights[i]; y++)
                world.setBlockState(new BlockPos(pos.getX(), y, pos.getZ()), this.jungle ? JUNGLE_RESIN : DESERT_RESIN, 2);
        }
    }

    @Unique
    private static boolean iafmyrmexfix$isFree(World world, BlockPos pos) {
        return !world.getBlockState(pos).getMaterial().blocksMovement();
    }

    // ---- At least one of the four tunnels of the queen's room leads to an entrance

    @Inject(method = "generatePath", at = @At("HEAD"), cancellable = true, remap = false)
    private void iafmyrmexfix_prepareTunnel(CallbackInfo ci, @Local(argsOnly = true) Random rand, @Local(argsOnly = true) EnumFacing direction, @Local(argsOnly = true, ordinal = 1) int roomChance, @Share("isEntrance") LocalBooleanRef isEntrance) {
        // Tunnels are generated in the order north, south, west, east, which have the indices 2 to 5
        isEntrance.set(!this.small && roomChance == 100 && this.entrances == 0 && rand.nextInt(6 - direction.getIndex()) == 0);

        this.iafmyrmexfix$nextRoomChance = (int) (roomChance * MyrmexConfig.hiveGeneration.tunnelChanceMultiplier);
        if (!this.small && !isEntrance.get() && this.iafmyrmexfix$rooms >= MyrmexConfig.hiveGeneration.maxRooms) ci.cancel();
    }

    @ModifyExpressionValue(
            method = "generatePath",
            at = {
                    @At(value = "FIELD", target = "hasFoodRoom:Z", opcode = Opcodes.GETFIELD, remap = false),
                    @At(value = "FIELD", target = "hasNursery:Z", opcode = Opcodes.GETFIELD, remap = false)
            },
            remap = false
    )
    private boolean iafmyrmexfix_ignoreMissingRooms(boolean original, @Share("isEntrance") LocalBooleanRef isEntrance) {
        return original || isEntrance.get();
    }

    @ModifyExpressionValue(
            method = "generatePath",
            slice = @Slice(from = @At(value = "FIELD", target = "hasNursery:Z", opcode = Opcodes.GETFIELD, remap = false)),
            at = @At(value = "FIELD", target = "totalRooms:I", opcode = Opcodes.GETFIELD, ordinal = 0, remap = false),
            remap = false
    )
    private int iafmyrmexfix_ignoreRoomCount(int original, @Share("isEntrance") LocalBooleanRef isEntrance) {
        return isEntrance.get() ? Integer.MAX_VALUE : original;
    }

    // ---- Number of rooms and entrances

    @ModifyExpressionValue(
            method = "generatePath",
            slice = @Slice(from = @At(value = "FIELD", target = "entrances:I", opcode = Opcodes.GETFIELD, ordinal = 1, remap = false)),
            at = @At(value = "CONSTANT", args = "intValue=3", ordinal = 0),
            remap = false
    )
    private int iafmyrmexfix_setMaxEntrances(int original) {
        return MyrmexConfig.hiveGeneration.maxEntrances;
    }

    @ModifyVariable(method = "generateRoom", at = @At("HEAD"), argsOnly = true, ordinal = 2, remap = false)
    private int iafmyrmexfix_setRoomChance(int roomChance) {
        this.iafmyrmexfix$rooms++;
        return this.iafmyrmexfix$nextRoomChance;
    }

    @ModifyExpressionValue(method = "generateRoom", at = @At(value = "CONSTANT", args = "intValue=3"), remap = false)
    private int iafmyrmexfix_setTunnelRarity(int original) {
        return MyrmexConfig.hiveGeneration.tunnelRarity;
    }

    // ---- Myrmex the hive starts with. The random numbers are added to a minimum of 4 workers, 2 soldiers and 0 sentinels

    @ModifyExpressionValue(method = {"generateHive", "generateMainRoom"}, at = @At(value = "INVOKE", target = "Ljava/util/Random;nextInt(I)I", ordinal = 4), remap = false)
    private int iafmyrmexfix_setWorkerCount(int original) {
        return this.iafmyrmexfix$workers - 4;
    }

    @ModifyExpressionValue(method = {"generateHive", "generateMainRoom"}, at = @At(value = "INVOKE", target = "Ljava/util/Random;nextInt(I)I", ordinal = 5), remap = false)
    private int iafmyrmexfix_setSoldierCount(int original) {
        return this.iafmyrmexfix$soldiers - 2;
    }

    @ModifyExpressionValue(method = {"generateHive", "generateMainRoom"}, at = @At(value = "INVOKE", target = "Ljava/util/Random;nextInt(I)I", ordinal = 6), remap = false)
    private int iafmyrmexfix_setSentinelCount(int original) {
        return this.iafmyrmexfix$sentinels;
    }

    @ModifyExpressionValue(method = "decorate", at = @At(value = "CONSTANT", args = "intValue=4", ordinal = 0), remap = false)
    private int iafmyrmexfix_setBabyRarity(int original) {
        return HiveDecoration.getBound(MyrmexConfig.hiveGeneration.inhabitants.babyRarity);
    }

    @ModifyExpressionValue(
            method = "decorate",
            slice = @Slice(from = @At(value = "FIELD", target = "small:Z", opcode = Opcodes.GETFIELD, remap = false)),
            at = @At(value = "INVOKE", target = "Ljava/util/Random;nextInt(I)I", ordinal = 0),
            remap = false
    )
    private int iafmyrmexfix_setBabyType(int original, @Local(argsOnly = true) Random rand) {
        MyrmexConfig.Inhabitants config = MyrmexConfig.hiveGeneration.inhabitants;
        // The index matches the cases of the original switch, workers are the default case
        int type = HiveDecoration.getWeightedIndex(rand, config.babyWorkerWeight, config.babySoldierWeight, config.babySentinelWeight, config.babyRoyalWeight);
        return type == -1 ? original : type;
    }

    // ---- Decoration of rooms

    @ModifyExpressionValue(method = "decorate", at = @At(value = "CONSTANT", args = "intValue=45"), remap = false)
    private int iafmyrmexfix_setSkeletonRarity(int original) {
        return HiveDecoration.getBound(MyrmexConfig.hiveGeneration.decoration.skeletonRarity);
    }

    @ModifyExpressionValue(method = "decorate", at = @At(value = "CONSTANT", args = "intValue=13"), remap = false)
    private int iafmyrmexfix_setLeavesRarity(int original) {
        return HiveDecoration.getBound(MyrmexConfig.hiveGeneration.decoration.leavesRarity);
    }

    @ModifyExpressionValue(method = "decorate", at = @At(value = "CONSTANT", args = "intValue=6"), remap = false)
    private int iafmyrmexfix_setMushroomRarity(int original) {
        return HiveDecoration.getBound(MyrmexConfig.hiveGeneration.decoration.mushroomRarity);
    }

    @ModifyExpressionValue(method = "decorate", at = @At(value = "CONSTANT", args = "intValue=24"), remap = false)
    private int iafmyrmexfix_setTrashHeapRarity(int original) {
        return HiveDecoration.getBound(MyrmexConfig.hiveGeneration.decoration.trashHeapRarity);
    }

    @ModifyExpressionValue(method = "decorate", at = @At(value = "CONSTANT", args = "intValue=12", ordinal = 0), remap = false)
    private int iafmyrmexfix_setCropRarity(int original) {
        return HiveDecoration.getBound(MyrmexConfig.hiveGeneration.decoration.cropRarity);
    }

    @ModifyExpressionValue(method = "decorate", at = @At(value = "CONSTANT", args = "intValue=12", ordinal = 1), remap = false)
    private int iafmyrmexfix_setFoodCocoonRarity(int original) {
        return HiveDecoration.getBound(MyrmexConfig.hiveGeneration.decoration.foodCocoonRarity);
    }

    @ModifyExpressionValue(method = "decorate", at = @At(value = "CONSTANT", args = "intValue=12", ordinal = 2), remap = false)
    private int iafmyrmexfix_setGoldRarity(int original) {
        return HiveDecoration.getBound(MyrmexConfig.hiveGeneration.decoration.goldRarity);
    }

    @ModifyExpressionValue(method = "decorate", at = @At(value = "CONSTANT", args = "intValue=12", ordinal = 3), remap = false)
    private int iafmyrmexfix_setTrashCocoonRarity(int original) {
        return HiveDecoration.getBound(MyrmexConfig.hiveGeneration.decoration.trashCocoonRarity);
    }

    @WrapOperation(
            method = "decorate",
            at = @At(value = "INVOKE", target = "generatePumpkins(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/math/BlockPos;ILjava/util/Random;)V", remap = false),
            remap = false
    )
    private void iafmyrmexfix_useCrops(World world, BlockPos pos, BlockPos center, int size, Random rand, Operation<Void> original) {
        MyrmexConfig.Decoration config = MyrmexConfig.hiveGeneration.decoration;
        boolean isJungle = BiomeDictionary.hasType(world.getBiome(pos), BiomeDictionary.Type.JUNGLE);
        HiveDecoration.placeOnFloor(world, pos, HiveDecoration.getRandomState(isJungle ? config.jungleCrops : config.crops, rand));
    }

    @WrapOperation(
            method = "decorate",
            at = @At(value = "INVOKE", target = "generateMushrooms(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/math/BlockPos;ILjava/util/Random;)V", remap = false),
            remap = false
    )
    private void iafmyrmexfix_useMushrooms(World world, BlockPos pos, BlockPos center, int size, Random rand, Operation<Void> original) {
        HiveDecoration.placeOnFloor(world, pos, HiveDecoration.getRandomState(MyrmexConfig.hiveGeneration.decoration.mushrooms, rand));
    }

    // ---- Larger opening at the surface, so entrances don't end up blocked

    @ModifyArg(
            method = "generateEntrance",
            at = @At(value = "INVOKE", target = "generateSphereRespectAir(Lnet/minecraft/world/World;Ljava/util/Random;Lnet/minecraft/util/math/BlockPos;IILnet/minecraft/block/state/IBlockState;Lnet/minecraft/block/state/IBlockState;)V", remap = false),
            remap = false
    )
    private BlockPos iafmyrmexfix_lowerEntranceWalls(BlockPos pos, @Share("top") LocalRef<BlockPos> top) {
        top.set(pos);
        return pos.down();
    }

    @Inject(
            method = "generateEntrance",
            at = @At(value = "INVOKE", target = "generateSphere(Lnet/minecraft/world/World;Ljava/util/Random;Lnet/minecraft/util/math/BlockPos;IILnet/minecraft/block/state/IBlockState;)V", remap = false),
            remap = false
    )
    private void iafmyrmexfix_widenEntrance(CallbackInfo ci, @Local(argsOnly = true) World world, @Local(argsOnly = true) Random rand, @Local(argsOnly = true, ordinal = 0) int size, @Local(argsOnly = true, ordinal = 1) int height, @Share("top") LocalRef<BlockPos> top) {
        this.generateSphere(world, rand, top.get(), size + 1, height - 1, Blocks.AIR.getDefaultState());
        this.generateSphere(world, rand, top.get().up(), size + 4, height - 2, Blocks.AIR.getDefaultState());
    }

    /** The carved floor of the shaft can have steps that are too high for myrmex, so a ramp is added from the bottom up to the surface */
    @Inject(method = "generateEntrance", at = @At("RETURN"), remap = false)
    private void iafmyrmexfix_addRamp(CallbackInfo ci, @Local(argsOnly = true) World world, @Local(argsOnly = true) BlockPos position, @Local(argsOnly = true) EnumFacing direction, @Share("top") LocalRef<BlockPos> top) {
        BlockPos pos = position.down(2);
        int length = top.get().getY() - position.up().getY();
        for (int i = 0; i <= length + iafmyrmexfix$MAX_RAMP_EXTENSION; i++) {
            if (i > length && pos.getY() >= world.getHeight(pos).getY()) return;
            for (int side = -1; side <= 1; side++) {
                BlockPos floor = pos.offset(direction.rotateY(), side).down();
                world.setBlockState(floor, this.jungle ? JUNGLE_RESIN : DESERT_RESIN, 2);
                for (int height = 1; height <= 3; height++) world.setBlockState(floor.up(height), Blocks.AIR.getDefaultState(), 2);
            }
            pos = pos.up().offset(direction);
        }
    }

    // ----

    /** Babies inside of walls don't get spawned, but were already added to the hive */
    @WrapOperation(
            method = "decorate",
            at = @At(value = "INVOKE", target = "Lcom/github/alexthe666/iceandfire/entity/EntityMyrmexBase;isEntityInsideOpaqueBlock()Z", remap = true),
            remap = false
    )
    private boolean iafmyrmexfix_removeUnspawnedBabies(EntityMyrmexBase baby, Operation<Boolean> original) {
        boolean isInWall = original.call(baby);
        if (isInWall) baby.setDead();
        return isInWall;
    }
}
