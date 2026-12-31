package iafmyrmexfix.ai;

import com.github.alexthe666.iceandfire.block.BlockMyrmexResin;
import com.github.alexthe666.iceandfire.entity.EntityMyrmexWorker;
import iafmyrmexfix.MyrmexConfig;
import iafmyrmexfix.hive.IHive;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.event.ForgeEventFactory;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

/** Clears the soil off the resin around the entrance and lays resin at its edge, so the entrance slowly grows */
public class AIExtendEntrance extends AIMyrmex<EntityMyrmexWorker> {
    private static final int START_DISTANCE = 12;
    private static final int DIG_RADIUS = 9;
    private static final int HEIGHT = 3;
    private static final int REACH_SQ = 5;
    private static final int MAX_WALK_TIME = 200;
    private static final int CHOICES = 6;
    private static final int MAX_SOIL_DEPTH = 4;
    private static final int MAX_DEPTH = 10;
    /** How many blocks further away soil on top of resin can be to still get dug first */
    private static final int SOIL_PREFERENCE = 6;

    private boolean wasAtEntrance;
    private boolean wantsToBuild;
    private BlockPos entrance;
    private BlockPos target;
    private Set<BlockPos> connectedResin = Collections.emptySet();
    private IBlockState carried;
    private int walkEnd;

    public AIExtendEntrance(EntityMyrmexWorker myrmex) {
        super(myrmex);
    }

    @Override
    public boolean shouldExecute() {
        this.entrance = this.findEntrance();
        boolean isAtEntrance = this.entrance != null;
        if (isAtEntrance && !this.wasAtEntrance) this.wantsToBuild = this.myrmex.getRNG().nextDouble() < MyrmexConfig.hiveGrowth.entranceBuildingChance;
        this.wasAtEntrance = isAtEntrance;
        if (!isAtEntrance || !this.wantsToBuild || !this.canWork() || !this.myrmex.shouldLeaveHive()) return false;

        this.wantsToBuild = false;
        if (!ForgeEventFactory.getMobGriefingEvent(this.myrmex.world, this.myrmex)) return false;
        this.connectedResin = this.findConnectedResin();
        boolean canDuplicate = this.shouldDuplicate();
        List<BlockPos> blocks = this.findBlocks(DIG_RADIUS, pos -> this.canDig(pos) && (canDuplicate || !this.isNeeded(pos)));
        blocks.sort(Comparator.comparingDouble(pos -> Math.sqrt(this.myrmex.getDistanceSqToCenter(pos)) + this.getDigPenalty(pos)));
        this.target = this.getRandom(blocks);
        return this.target != null && this.findSpot(isResin(this.myrmex.world, this.target)) != null;
    }

    private boolean shouldDuplicate() {
        return this.myrmex.getRNG().nextDouble() < MyrmexConfig.hiveGrowth.entranceDuplicationChance;
    }

    private int getDigPenalty(BlockPos pos) {
        if (isSoil(this.myrmex.world, pos)) return 0;
        return this.isNeeded(pos) ? 2 * SOIL_PREFERENCE : SOIL_PREFERENCE;
    }

    /** Without this resin there would be a hole in the entrance, so it only gets duplicated */
    private boolean isNeeded(BlockPos pos) {
        return this.connectedResin.contains(pos) && !isResin(this.myrmex.world, pos.down());
    }

    /** All resin that is connected to the center of the entrance */
    private Set<BlockPos> findConnectedResin() {
        World world = this.myrmex.world;
        Set<BlockPos> connected = new HashSet<>();
        Deque<BlockPos> open = new ArrayDeque<>();
        this.findBlocks(DIG_RADIUS, pos -> isResin(world, pos)).stream().min(Comparator.comparingDouble(this.entrance::distanceSq)).ifPresent(open::add);
        connected.addAll(open);
        while (!open.isEmpty()) {
            BlockPos pos = open.remove();
            for (BlockPos neighbor : BlockPos.getAllInBox(pos.add(-1, -1, -1), pos.add(1, 1, 1)))
                if (Math.abs(neighbor.getY() - this.entrance.getY()) <= MAX_DEPTH && this.getDistanceToEntrance(neighbor) <= MyrmexConfig.hiveGrowth.maxEntranceRadius
                        && isResin(world, neighbor) && connected.add(neighbor)) open.add(neighbor);
        }
        return connected;
    }

    /** One of the first few blocks, null if there is none */
    private BlockPos getRandom(List<BlockPos> blocks) {
        return blocks.isEmpty() ? null : blocks.get(this.myrmex.getRNG().nextInt(Math.min(CHOICES, blocks.size())));
    }

    /** Null if the myrmex isn't outside near an entrance of its hive */
    private BlockPos findEntrance() {
        IHive hive = this.getHive();
        if (hive == null || !this.myrmex.canSeeSky()) return null;
        return hive.iafmyrmexfix$getEntrances().stream()
                .filter(pos -> this.myrmex.getDistanceSq(pos) < START_DISTANCE * START_DISTANCE)
                .min(Comparator.comparingDouble(this.myrmex::getDistanceSq)).orElse(null);
    }

    private boolean canWork() {
        return this.myrmex.canMove() && this.myrmex.getAttackTarget() == null;
    }

    private List<BlockPos> findBlocks(int radius, Predicate<BlockPos> filter) {
        List<BlockPos> blocks = new ArrayList<>();
        for (BlockPos pos : BlockPos.getAllInBox(this.entrance.add(-radius, -HEIGHT, -radius), this.entrance.add(radius, HEIGHT, radius)))
            if (this.getDistanceToEntrance(pos) <= radius && filter.test(pos)) blocks.add(pos);
        return blocks;
    }

    private double getDistanceToEntrance(BlockPos pos) {
        return Math.hypot(pos.getX() - this.entrance.getX(), pos.getZ() - this.entrance.getZ());
    }

    private boolean canDig(BlockPos pos) {
        World world = this.myrmex.world;
        if (!isOutside(world, pos.up()) || GriefEvent.isCanceled(this.myrmex, pos)) return false;
        if (this.isNeeded(pos)) return true;
        return (isResin(world, pos) || isSoil(world, pos) && this.isOnResin(pos)) && !isFree(world, pos.down()) && isWalkable(world, pos);
    }

    /** Resin replaces the soil next to the other resin */
    private boolean canPlaceResin(BlockPos pos) {
        World world = this.myrmex.world;
        return isSoil(world, pos) && isOutside(world, pos.up()) && this.isNextToConnectedResin(pos) && !GriefEvent.isCanceled(this.myrmex, pos);
    }

    /** Soil goes on top of the ground around the resin */
    private boolean canPlaceSoil(BlockPos pos) {
        World world = this.myrmex.world;
        return isOutside(world, pos) && pos.getY() > this.entrance.getY()
                && world.getBlockState(pos.down()).isFullCube() && !isResin(world, pos.down()) && !this.isOnResin(pos)
                && !this.isNextToConnectedResin(pos.down()) && isWalkable(world, pos.up())
                && world.checkNoEntityCollision(new AxisAlignedBB(pos)) && !GriefEvent.isCanceled(this.myrmex, pos);
    }

    private static boolean isOutside(World world, BlockPos pos) {
        return world.isAirBlock(pos) && world.canBlockSeeSky(pos);
    }

    private static boolean isSoil(World world, BlockPos pos) {
        IBlockState state = world.getBlockState(pos);
        Material material = state.getMaterial();
        return state.isFullCube() && (material == Material.SAND || material == Material.GROUND || material == Material.GRASS);
    }

    /** Whether there is resin below, with only a bit of soil in between */
    private boolean isOnResin(BlockPos pos) {
        World world = this.myrmex.world;
        for (int depth = 1; depth <= MAX_SOIL_DEPTH; depth++) {
            if (isResin(world, pos.down(depth))) return true;
            if (!isSoil(world, pos.down(depth))) return false;
        }
        return false;
    }

    private static boolean isResin(World world, BlockPos pos) {
        return world.getBlockState(pos).getBlock() instanceof BlockMyrmexResin;
    }

    private boolean isNextToConnectedResin(BlockPos pos) {
        for (EnumFacing side : EnumFacing.HORIZONTALS)
            for (int y = -1; y <= 1; y++)
                if (this.connectedResin.contains(pos.offset(side).up(y))) return true;
        return false;
    }

    /** Whether a myrmex standing at the position could walk to all sides without steps higher than one block */
    private static boolean isWalkable(World world, BlockPos pos) {
        for (EnumFacing side : EnumFacing.HORIZONTALS) {
            BlockPos neighbor = pos.offset(side);
            if (!isFree(world, neighbor.up()) || isFree(world, neighbor) && isFree(world, neighbor.down()) && isFree(world, neighbor.down(2))) return false;
        }
        return true;
    }

    private static boolean isFree(World world, BlockPos pos) {
        return !world.getBlockState(pos).getMaterial().blocksMovement();
    }

    /** Close ones first so the entrance grows evenly to all sides */
    private BlockPos findSpot(boolean forResin) {
        List<BlockPos> spots = this.findBlocks(MyrmexConfig.hiveGrowth.maxEntranceRadius, forResin ? this::canPlaceResin : this::canPlaceSoil);
        spots.sort(Comparator.comparingDouble(this::getDistanceToEntrance));
        return this.getRandom(spots);
    }

    @Override
    public void startExecuting() {
        this.carried = null;
        this.walkToTarget();
    }

    private void walkToTarget() {
        this.walkEnd = this.myrmex.ticksExisted + MAX_WALK_TIME;
        this.walk(this.getPath(this.target));
    }

    @Override
    public boolean shouldContinueExecuting() {
        return this.target != null && this.canWork() && this.myrmex.ticksExisted < this.walkEnd
                && (this.carried == null) == this.myrmex.getHeldItemMainhand().isEmpty()
                && (this.isInReach() || !this.myrmex.getNavigator().noPath());
    }

    private boolean isInReach() {
        return this.target.distanceSqToCenter(this.myrmex.posX, this.myrmex.posY + this.myrmex.getEyeHeight(), this.myrmex.posZ) <= REACH_SQ;
    }

    @Override
    public void updateTask() {
        this.myrmex.getLookHelper().setLookPosition(this.target.getX() + 0.5, this.target.getY() + 0.5, this.target.getZ() + 0.5, 30, 30);
        if (!this.isInReach()) return;
        this.myrmex.getNavigator().clearPath();
        if (this.carried == null) this.dig();
        else this.place();
    }

    private void dig() {
        World world = this.myrmex.world;
        BlockPos pos = this.target;
        boolean isResin = isResin(world, pos);
        this.target = this.canDig(pos) ? this.findSpot(isResin) : null;
        if (this.target == null) return;

        IBlockState state = world.getBlockState(pos);
        this.myrmex.setAnimation(EntityMyrmexWorker.ANIMATION_BITE);
        if (this.isNeeded(pos) || isResin && this.shouldDuplicate()) world.playEvent(2001, pos, Block.getStateId(state));
        else world.destroyBlock(pos, false);
        this.carry(state);
    }

    private void carry(IBlockState state) {
        Block block = state.getBlock();
        this.carried = state;
        this.myrmex.setHeldItem(EnumHand.MAIN_HAND, new ItemStack(block, 1, block.damageDropped(state)));
        this.walkToTarget();
    }

    private void place() {
        World world = this.myrmex.world;
        BlockPos pos = this.target;
        boolean isResin = this.carried.getBlock() instanceof BlockMyrmexResin;
        this.target = null;
        if (!(isResin ? this.canPlaceResin(pos) : this.canPlaceSoil(pos))) return;

        IBlockState replaced = world.getBlockState(pos);
        world.setBlockState(pos, this.carried);
        SoundType sound = this.carried.getBlock().getSoundType(this.carried, world, pos, this.myrmex);
        world.playSound(null, pos, sound.getPlaceSound(), SoundCategory.BLOCKS, (sound.getVolume() + 1) / 2, sound.getPitch() * 0.8F);
        this.myrmex.setHeldItem(EnumHand.MAIN_HAND, ItemStack.EMPTY);
        if (!isResin) return;

        this.connectedResin.add(pos);
        this.target = this.findSpot(false);
        if (this.target != null) this.carry(replaced);
    }
}
