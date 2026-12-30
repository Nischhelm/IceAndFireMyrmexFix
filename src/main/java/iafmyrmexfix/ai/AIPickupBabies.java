package iafmyrmexfix.ai;

import com.github.alexthe666.iceandfire.entity.EntityMyrmexBase;
import com.github.alexthe666.iceandfire.entity.EntityMyrmexEgg;
import com.github.alexthe666.iceandfire.entity.EntityMyrmexWorker;
import iafmyrmexfix.hive.IHive;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.math.BlockPos;

import java.util.Comparator;
import java.util.List;

/** Picks up eggs and babies that aren't in a nursery */
public class AIPickupBabies extends AIMyrmex<EntityMyrmexWorker> {
    private EntityLivingBase baby;

    public AIPickupBabies(EntityMyrmexWorker myrmex) {
        super(myrmex);
    }

    @Override
    public boolean shouldExecute() {
        IHive hive = this.getHive();
        if (hive == null || !this.isIdle() || !this.myrmex.shouldLeaveHive() || !this.myrmex.keepSearching) return false;
        List<BlockPos> nurseries = hive.iafmyrmexfix$getNurseries();
        if (nurseries.isEmpty()) return false;

        double range = this.myrmex.getNavigator().getPathSearchRange();
        this.baby = this.myrmex.world.getEntitiesWithinAABB(EntityLivingBase.class, this.myrmex.getEntityBoundingBox().grow(range, 4, range),
                        entity -> isBaby(entity) && !entity.isRiding() && nurseries.stream().noneMatch(nursery -> isInNursery(entity, nursery)))
                .stream().min(Comparator.comparingDouble(this.myrmex::getDistanceSq)).orElse(null);
        return this.baby != null;
    }

    private static boolean isBaby(Entity entity) {
        return entity instanceof EntityMyrmexEgg || entity instanceof EntityMyrmexBase && ((EntityMyrmexBase) entity).getGrowthStage() < 2;
    }

    static boolean isInNursery(Entity entity, BlockPos nursery) {
        return entity.getDistanceSqToCenter(nursery) < 64;
    }

    @Override
    public void startExecuting() {
        this.myrmex.getNavigator().tryMoveToEntityLiving(this.baby, 1.0D);
    }

    @Override
    public boolean shouldContinueExecuting() {
        return this.baby.isEntityAlive() && !this.baby.isRiding() && this.myrmex.shouldLeaveHive() && !this.myrmex.getNavigator().noPath();
    }

    @Override
    public void updateTask() {
        if (this.myrmex.getDistanceSq(this.baby) >= 4) return;
        this.myrmex.getNavigator().clearPath();
        this.baby.startRiding(this.myrmex);
    }
}
