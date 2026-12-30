package iafmyrmexfix.ai;

import com.github.alexthe666.iceandfire.block.BlockMyrmexBiolight;
import com.github.alexthe666.iceandfire.block.BlockMyrmexCocoon;
import com.github.alexthe666.iceandfire.block.BlockMyrmexConnectedResin;
import com.github.alexthe666.iceandfire.block.BlockMyrmexResin;
import com.github.alexthe666.iceandfire.entity.EntityMyrmexBase;
import com.github.alexthe666.iceandfire.entity.EntityMyrmexWorker;
import iafmyrmexfix.hive.IHive;
import iafmyrmexfix.hive.IHiveMember;
import net.minecraft.block.Block;
import net.minecraft.block.BlockLeaves;
import net.minecraft.block.BlockMelon;
import net.minecraft.block.BlockPumpkin;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.pathfinding.Path;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import javax.annotation.Nullable;

/** Base of all tasks that move a myrmex around */
public abstract class AIMyrmex<T extends EntityMyrmexBase> extends EntityAIBase {
    protected final T myrmex;

    protected AIMyrmex(T myrmex) {
        this.myrmex = myrmex;
        this.setMutexBits(1);
    }

    @Nullable
    protected IHive getHive() {
        return IHiveMember.getHive(this.myrmex);
    }

    protected boolean isIdle() {
        return this.myrmex.canMove() && this.myrmex.getAttackTarget() == null && this.myrmex.getNavigator().noPath();
    }

    protected boolean isCarrying() {
        return this.myrmex instanceof EntityMyrmexWorker
                && (((EntityMyrmexWorker) this.myrmex).holdingBaby() || !this.myrmex.getHeldItemMainhand().isEmpty());
    }

    @Nullable
    protected Path getPath(BlockPos pos) {
        return this.myrmex.getNavigator().getPathToPos(pos);
    }

    protected void walk(@Nullable Path path) {
        // Passengers overwrite the path of the entity they ride with their own every tick
        for (Entity passenger : this.myrmex.getPassengers())
            if (passenger instanceof EntityLiving) ((EntityLiving) passenger).getNavigator().setPath(path, 1.0D);
        this.myrmex.getNavigator().setPath(path, 1.0D);
    }

    /** The standing position below the given one */
    protected static BlockPos getGround(World world, BlockPos pos) {
        while (pos.getY() > 0 && world.isAirBlock(pos.down())) pos = pos.down();
        return pos;
    }

    protected static boolean isInHive(EntityMyrmexBase myrmex) {
        if (myrmex.canSeeSky()) return false;
        if (isOnHiveBlock(myrmex)) return true;
        IHive hive = IHiveMember.getHive(myrmex);
        BlockPos pos = new BlockPos(myrmex);
        return hive != null && hive.iafmyrmexfix$getRoomTree().getNearestRoom(pos).getPos().distanceSq(pos) < 64;
    }

    protected static boolean isOnHiveBlock(EntityMyrmexBase myrmex) {
        BlockPos pos = new BlockPos(myrmex);
        while (pos.getY() > 0 && !myrmex.world.getBlockState(pos).isFullBlock()) pos = pos.down();
        Block block = myrmex.world.getBlockState(pos).getBlock();
        return block instanceof BlockMyrmexResin || block instanceof BlockMyrmexConnectedResin
                || block instanceof BlockMyrmexCocoon || block instanceof BlockMyrmexBiolight
                || block instanceof BlockPumpkin || block instanceof BlockMelon || block instanceof BlockLeaves;
    }
}
