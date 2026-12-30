package iafmyrmexfix.ai;

import com.github.alexthe666.iceandfire.entity.EntityMyrmexWorker;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.util.EnumHand;

import java.util.Comparator;

/** Picks up dropped items */
public class AIForageForItems extends AIMyrmex<EntityMyrmexWorker> {
    private static final int RANGE = 25;

    private EntityItem item;

    public AIForageForItems(EntityMyrmexWorker myrmex) {
        super(myrmex);
    }

    @Override
    public boolean shouldExecute() {
        if (!this.isIdle() || !this.myrmex.shouldLeaveHive() || !this.myrmex.keepSearching) return false;
        this.item = this.myrmex.world.getEntitiesWithinAABB(EntityItem.class, this.myrmex.getEntityBoundingBox().grow(RANGE, 4, RANGE), AIForageForItems::canPickup)
                .stream().min(Comparator.comparingDouble(this.myrmex::getDistanceSq)).orElse(null);
        return this.item != null;
    }

    private static boolean canPickup(EntityItem item) {
        return item.isEntityAlive() && !item.getItem().isEmpty() && !item.isInWater();
    }

    @Override
    public void startExecuting() {
        this.myrmex.getNavigator().tryMoveToEntityLiving(this.item, 1.0D);
    }

    @Override
    public boolean shouldContinueExecuting() {
        return canPickup(this.item) && this.myrmex.shouldLeaveHive() && !this.myrmex.getNavigator().noPath();
    }

    @Override
    public void updateTask() {
        if (this.myrmex.getDistanceSq(this.item) >= 4) return;
        this.myrmex.getNavigator().clearPath();
        this.myrmex.onPickupItem(this.item);
        this.myrmex.setHeldItem(EnumHand.MAIN_HAND, this.item.getItem());
        this.item.setDead();
    }
}
