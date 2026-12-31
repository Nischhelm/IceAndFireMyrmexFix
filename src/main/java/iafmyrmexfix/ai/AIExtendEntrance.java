package iafmyrmexfix.ai;

import com.github.alexthe666.iceandfire.block.BlockMyrmexResin;
import com.github.alexthe666.iceandfire.entity.EntityMyrmexWorker;
import iafmyrmexfix.MyrmexConfig;
import iafmyrmexfix.hive.IHive;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.event.ForgeEventFactory;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;

/** Carries resin blocks of the entrance to its outer edge, so it slowly grows */
public class AIExtendEntrance extends AIMyrmex<EntityMyrmexWorker> {
    private static final int START_DISTANCE = 12;
    private static final int DIG_RADIUS = 9;
    private static final int HEIGHT = 3;
    private static final int REACH_SQ = 5;
    private static final int MAX_WALK_TIME = 200;
    private static final int CHOICES = 6;

    private boolean wasAtEntrance;
    private boolean wantsToBuild;
    private BlockPos entrance;
    private BlockPos target;
    private IBlockState resin;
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
        List<BlockPos> resinBlocks = this.findBlocks(DIG_RADIUS, this::canDig);
        if (resinBlocks.isEmpty()) return false;
        this.target = resinBlocks.get(this.myrmex.getRNG().nextInt(resinBlocks.size()));
        return this.findSpot() != null;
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
        return world.getBlockState(pos).getBlock() instanceof BlockMyrmexResin
                && world.isAirBlock(pos.up()) && world.canBlockSeeSky(pos.up())
                && !isFree(world, pos.down()) && isWalkable(world, pos) && !GriefEvent.isCanceled(this.myrmex, pos);
    }

    /** Only on top of the ground right next to the resin */
    private boolean canPlace(BlockPos pos) {
        World world = this.myrmex.world;
        IBlockState ground = world.getBlockState(pos.down());
        return world.isAirBlock(pos) && world.canBlockSeeSky(pos)
                && ground.isFullCube() && !(ground.getBlock() instanceof BlockMyrmexResin)
                && isNextToResin(world, pos) && isWalkable(world, pos.up())
                && world.checkNoEntityCollision(new AxisAlignedBB(pos)) && !GriefEvent.isCanceled(this.myrmex, pos);
    }

    private static boolean isNextToResin(World world, BlockPos pos) {
        for (EnumFacing side : EnumFacing.HORIZONTALS)
            for (int y = -1; y <= 0; y++)
                if (world.getBlockState(pos.offset(side).up(y)).getBlock() instanceof BlockMyrmexResin) return true;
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

    /** A place further outside than the target, close ones first so the resin grows evenly to all sides */
    private BlockPos findSpot() {
        double distance = this.getDistanceToEntrance(this.target);
        List<BlockPos> spots = this.findBlocks(MyrmexConfig.hiveGrowth.maxEntranceRadius, pos -> this.getDistanceToEntrance(pos) > distance && this.canPlace(pos));
        if (spots.isEmpty()) return null;
        spots.sort(Comparator.comparingDouble(this::getDistanceToEntrance));
        return spots.get(this.myrmex.getRNG().nextInt(Math.min(CHOICES, spots.size())));
    }

    @Override
    public void startExecuting() {
        this.resin = null;
        this.walkToTarget();
    }

    private void walkToTarget() {
        this.walkEnd = this.myrmex.ticksExisted + MAX_WALK_TIME;
        this.walk(this.getPath(this.target));
    }

    @Override
    public boolean shouldContinueExecuting() {
        return this.target != null && this.canWork() && this.myrmex.ticksExisted < this.walkEnd
                && (this.resin == null) == this.myrmex.getHeldItemMainhand().isEmpty()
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
        if (this.resin == null) this.dig();
        else this.place();
    }

    private void dig() {
        World world = this.myrmex.world;
        BlockPos pos = this.target;
        this.target = this.canDig(pos) ? this.findSpot() : null;
        if (this.target == null) return;

        this.resin = world.getBlockState(pos);
        Block block = this.resin.getBlock();
        this.myrmex.setAnimation(EntityMyrmexWorker.ANIMATION_BITE);
        if (this.myrmex.getRNG().nextDouble() < MyrmexConfig.hiveGrowth.entranceDuplicationChance) world.playEvent(2001, pos, Block.getStateId(this.resin));
        else world.destroyBlock(pos, false);
        this.myrmex.setHeldItem(EnumHand.MAIN_HAND, new ItemStack(block, 1, block.damageDropped(this.resin)));
        this.walkToTarget();
    }

    private void place() {
        World world = this.myrmex.world;
        BlockPos pos = this.target;
        this.target = null;
        if (!this.canPlace(pos)) return;

        world.setBlockState(pos, this.resin);
        SoundType sound = this.resin.getBlock().getSoundType(this.resin, world, pos, this.myrmex);
        world.playSound(null, pos, sound.getPlaceSound(), SoundCategory.BLOCKS, (sound.getVolume() + 1) / 2, sound.getPitch() * 0.8F);
        this.myrmex.setHeldItem(EnumHand.MAIN_HAND, ItemStack.EMPTY);
    }
}
