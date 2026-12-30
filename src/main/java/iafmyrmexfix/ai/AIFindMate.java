package iafmyrmexfix.ai;

import com.github.alexthe666.iceandfire.entity.EntityMyrmexRoyal;
import iafmyrmexfix.MyrmexConfig;
import iafmyrmexfix.hive.IHive;

import java.util.Comparator;

/** Chooses a swarming royal of another hive as mate, far away from any hive */
public class AIFindMate extends AIMyrmex<EntityMyrmexRoyal> {
    private static final int MIN_RELEASE_TICKS = 400;

    public AIFindMate(EntityMyrmexRoyal myrmex) {
        super(myrmex);
    }

    @Override
    public boolean shouldExecute() {
        if (!this.myrmex.canMove() || this.myrmex.getAttackTarget() != null || this.myrmex.mate != null) return false;
        if (this.myrmex.releaseTicks < MIN_RELEASE_TICKS || IHive.isAnyNear(this.myrmex.world, this.myrmex.getPosition(), MyrmexConfig.hiveGrowth.minDistance)) return false;

        double range = this.myrmex.getNavigator().getPathSearchRange();
        this.myrmex.mate = this.myrmex.world.getEntitiesWithinAABB(EntityMyrmexRoyal.class, this.myrmex.getEntityBoundingBox().grow(range, 32, range),
                        other -> other.isEntityAlive() && other.getGrowthStage() >= 2 && this.myrmex.canMateWith(other))
                .stream().min(Comparator.comparingDouble(this.myrmex::getDistanceSq)).orElse(null);
        if (this.myrmex.mate == null) return false;
        this.myrmex.world.setEntityState(this.myrmex, (byte) 76); // heart particles
        return true;
    }

    @Override
    public boolean shouldContinueExecuting() {
        return false;
    }
}
