package iafmyrmexfix.ai;

import com.github.alexthe666.iceandfire.entity.EntityMyrmexBase;
import com.github.alexthe666.iceandfire.entity.EntityMyrmexSoldier;

import java.util.Comparator;
import java.util.List;

/** Chooses a myrmex to escort */
public class AIFindGuardingEntity extends AIMyrmex<EntityMyrmexSoldier> {
    public AIFindGuardingEntity(EntityMyrmexSoldier myrmex) {
        super(myrmex);
    }

    @Override
    public boolean shouldExecute() {
        if (!this.myrmex.canMove() || this.myrmex.getAttackTarget() != null) return false;
        if (this.myrmex.guardingEntity != null && this.myrmex.guardingEntity.needsGaurding()) return false;
        this.myrmex.guardingEntity = null;

        double range = this.myrmex.getNavigator().getPathSearchRange();
        List<EntityMyrmexBase> candidates = this.myrmex.world.getEntitiesWithinAABB(EntityMyrmexBase.class, this.myrmex.getEntityBoundingBox().grow(range, 4, range),
                other -> !(other instanceof EntityMyrmexSoldier) && other.getGrowthStage() > 1 && other.needsGaurding() && EntityMyrmexBase.haveSameHive(this.myrmex, other));
        candidates.sort(Comparator.comparingDouble(this.myrmex::getDistanceSq));
        for (EntityMyrmexBase other : candidates) {
            if (this.isGuarded(other)) continue;
            this.myrmex.guardingEntity = other;
            return true;
        }
        return false;
    }

    // isBeingGuarded stays true after the guard died, so it can't be used
    private boolean isGuarded(EntityMyrmexBase other) {
        return !this.myrmex.world.getEntities(EntityMyrmexSoldier.class, soldier -> soldier.isEntityAlive() && soldier.guardingEntity == other).isEmpty();
    }

    @Override
    public boolean shouldContinueExecuting() {
        return false;
    }
}
