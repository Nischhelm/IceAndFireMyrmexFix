package iafmyrmexfix.ai;

import com.github.alexthe666.iceandfire.entity.EntityMyrmexBase;
import com.github.alexthe666.iceandfire.entity.EntityMyrmexEgg;
import com.github.alexthe666.iceandfire.entity.EntityMyrmexWorker;
import iafmyrmexfix.hive.IHive;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.math.BlockPos;

/** Picks up eggs and babies that aren't in a nursery */
public class AIPickupBabies extends AIPickup<EntityLivingBase> {

    public AIPickupBabies(EntityMyrmexWorker myrmex) {
        super(myrmex, EntityLivingBase.class, myrmex.getNavigator().getPathSearchRange());
    }

    @Override
    public boolean shouldExecute() {
        IHive hive = this.getHive();
        return hive != null && !hive.iafmyrmexfix$getNurseries().isEmpty() && super.shouldExecute();
    }

    @Override
    protected boolean canPickup(EntityLivingBase entity) {
        IHive hive = this.getHive();
        return hive != null && !entity.isRiding() && isBaby(entity)
                && hive.iafmyrmexfix$getNurseries().stream().noneMatch(nursery -> isInNursery(entity, nursery));
    }

    private static boolean isBaby(Entity entity) {
        return entity instanceof EntityMyrmexEgg || entity instanceof EntityMyrmexBase && ((EntityMyrmexBase) entity).getGrowthStage() < 2;
    }

    static boolean isInNursery(Entity entity, BlockPos nursery) {
        return entity.getDistanceSqToCenter(nursery) < 64;
    }

    @Override
    protected void pickup(EntityLivingBase baby) {
        baby.startRiding(this.myrmex);
    }
}
