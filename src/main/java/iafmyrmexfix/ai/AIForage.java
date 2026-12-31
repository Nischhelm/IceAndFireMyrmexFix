package iafmyrmexfix.ai;

import com.github.alexthe666.iceandfire.entity.EntityMyrmexBase;
import com.github.alexthe666.iceandfire.entity.EntityMyrmexWorker;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.ai.RandomPositionGenerator;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Collects plants outside of the hive, wanders further and further away while there are none */
public class AIForage extends AIMyrmex<EntityMyrmexWorker> {
    private static final int RADIUS = 8;
    private static final int MAX_WANDER_RADIUS = 64;

    private final Set<BlockPos> unreachable = new HashSet<>();
    private BlockPos plant;
    private Vec3d wanderTarget;
    private int wanderRadius = RADIUS * 2;

    public AIForage(EntityMyrmexWorker myrmex) {
        super(myrmex);
    }

    @Override
    public boolean shouldExecute() {
        if (!this.isIdle() || !this.myrmex.shouldLeaveHive() || !this.myrmex.keepSearching || isInHive(this.myrmex)) return false;
        this.plant = this.findPlant();
        if (this.plant != null) return true;

        this.unreachable.clear();
        this.wanderRadius = Math.min(this.wanderRadius + RADIUS, MAX_WANDER_RADIUS);
        this.wanderTarget = RandomPositionGenerator.findRandomTarget(this.myrmex, this.wanderRadius, 7);
        return this.wanderTarget != null;
    }

    private BlockPos findPlant() {
        BlockPos center = this.myrmex.getPosition();
        List<BlockPos> plants = new ArrayList<>();
        for (BlockPos pos : BlockPos.getAllInBox(center.add(-RADIUS, -1, -RADIUS), center.add(RADIUS, 1, RADIUS)))
            if (canHarvest(this.myrmex.world.getBlockState(pos)) && !this.unreachable.contains(pos)) plants.add(pos);
        plants.sort(Comparator.comparingDouble(this::getEyeDistanceSq));
        for (BlockPos pos : plants)
            if (!GriefEvent.isCanceled(this.myrmex, pos)) return pos;
        return null;
    }

    private static boolean canHarvest(IBlockState state) {
        boolean isGourd = state.getMaterial() == Material.GOURD && state.getBlock() != Blocks.LIT_PUMPKIN;
        return isGourd || EntityMyrmexBase.isEdibleBlock(state);
    }

    private double getEyeDistanceSq(BlockPos pos) {
        return pos.distanceSqToCenter(this.myrmex.posX, this.myrmex.posY + this.myrmex.getEyeHeight(), this.myrmex.posZ);
    }

    @Override
    public void startExecuting() {
        if (this.plant == null) {
            this.myrmex.getNavigator().tryMoveToXYZ(this.wanderTarget.x, this.wanderTarget.y, this.wanderTarget.z, 1.0D);
        } else {
            this.myrmex.keepSearching = false;
            this.walk(this.getPath(this.plant));
        }
    }

    @Override
    public boolean shouldContinueExecuting() {
        return !this.myrmex.getNavigator().noPath() && this.myrmex.shouldLeaveHive();
    }

    @Override
    public void updateTask() {
        if (this.plant != null && this.getEyeDistanceSq(this.plant) <= 5) this.harvest();
    }

    @Override
    public void resetTask() {
        this.myrmex.keepSearching = true;
        if (this.plant == null) return;
        if (this.getEyeDistanceSq(this.plant) <= 5) this.harvest();
        else this.unreachable.add(this.plant);
    }

    private void harvest() {
        IBlockState state = this.myrmex.world.getBlockState(this.plant);
        if (canHarvest(state)) {
            // The variant filling a NonNullList ignores blocks that only override this one
            List<ItemStack> drops = state.getBlock().getDrops(this.myrmex.world, this.plant, state, 0);
            this.myrmex.world.destroyBlock(this.plant, false);
            for (ItemStack drop : drops) {
                if (this.myrmex.getHeldItemMainhand().isEmpty()) this.myrmex.setHeldItem(EnumHand.MAIN_HAND, drop.splitStack(1));
                if (!drop.isEmpty()) this.myrmex.entityDropItem(drop, 0);
            }
            this.wanderRadius = RADIUS * 2;
        }
        this.plant = null;
        this.myrmex.getNavigator().clearPath();
    }
}
