package iafmyrmexfix.ai;

import com.github.alexthe666.iceandfire.entity.EntityMyrmexSoldier;

public class AIEscortEntity extends AIMyrmex<EntityMyrmexSoldier> {
    public AIEscortEntity(EntityMyrmexSoldier myrmex) {
        super(myrmex);
    }

    @Override
    public boolean shouldExecute() {
        return this.canEscort() && !this.myrmex.isEnteringHive;
    }

    @Override
    public boolean shouldContinueExecuting() {
        return this.canEscort() && (this.myrmex.getDistance(this.myrmex.guardingEntity) < 15 || !this.myrmex.getNavigator().noPath());
    }

    private boolean canEscort() {
        return this.myrmex.canMove() && this.myrmex.getAttackTarget() == null
                && this.myrmex.guardingEntity != null && this.myrmex.guardingEntity.isEntityAlive() && this.myrmex.guardingEntity.needsGaurding()
                && (isInHive(this.myrmex) || !isInHive(this.myrmex.guardingEntity));
    }

    @Override
    public void updateTask() {
        if (this.myrmex.getNavigator().noPath() || this.myrmex.getDistance(this.myrmex.guardingEntity) > 30)
            this.myrmex.getNavigator().tryMoveToEntityLiving(this.myrmex.guardingEntity, 1.0D);
    }
}
