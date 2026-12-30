package iafmyrmexfix.ai;

import com.github.alexthe666.iceandfire.entity.EntityMyrmexBase;

/** Stands still in the hive for a while, looking in a random direction */
public class AISitIdle extends AIMyrmex<EntityMyrmexBase> {
    private double lookX;
    private double lookZ;
    private int idleTime;

    public AISitIdle(EntityMyrmexBase myrmex) {
        super(myrmex);
    }

    @Override
    public boolean shouldExecute() {
        return this.isIdle() && this.myrmex.getRNG().nextBoolean() && !this.myrmex.shouldLeaveHive() && isInHive(this.myrmex);
    }

    @Override
    public void startExecuting() {
        double angle = 2 * Math.PI * this.myrmex.getRNG().nextDouble();
        this.lookX = Math.cos(angle);
        this.lookZ = Math.sin(angle);
        this.idleTime = 200 + this.myrmex.getRNG().nextInt(200);
    }

    @Override
    public boolean shouldContinueExecuting() {
        return this.idleTime > 0 && this.myrmex.getAttackTarget() == null;
    }

    @Override
    public void updateTask() {
        this.idleTime--;
        this.myrmex.getLookHelper().setLookPosition(this.myrmex.posX + this.lookX, this.myrmex.posY + this.myrmex.getEyeHeight(), this.myrmex.posZ + this.lookZ, this.myrmex.getHorizontalFaceSpeed(), this.myrmex.getVerticalFaceSpeed());
    }
}
