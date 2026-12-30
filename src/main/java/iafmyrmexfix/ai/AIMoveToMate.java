package iafmyrmexfix.ai;

import com.github.alexthe666.iceandfire.entity.EntityMyrmexRoyal;

public class AIMoveToMate extends AIMyrmex<EntityMyrmexRoyal> {
    public AIMoveToMate(EntityMyrmexRoyal myrmex) {
        super(myrmex);
    }

    @Override
    public boolean shouldExecute() {
        return this.canMoveToMate() && this.myrmex.canSeeSky();
    }

    @Override
    public boolean shouldContinueExecuting() {
        return this.canMoveToMate();
    }

    private boolean canMoveToMate() {
        return this.myrmex.canMove() && this.myrmex.getAttackTarget() == null && this.myrmex.mate != null && this.myrmex.mate.isEntityAlive();
    }

    @Override
    public void updateTask() {
        this.myrmex.getMoveHelper().setMoveTo(this.myrmex.mate.posX, this.myrmex.mate.posY, this.myrmex.mate.posZ, 1.0D);
    }
}
