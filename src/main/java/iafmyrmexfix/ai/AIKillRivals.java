package iafmyrmexfix.ai;

import com.github.alexthe666.iceandfire.entity.EntityMyrmexQueen;
import iafmyrmexfix.hive.IHiveMember;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.util.DamageSource;

import java.util.Comparator;

/** Grown queens break queen eggs and attack baby queens, even those of their own hive */
public class AIKillRivals extends AIMyrmex<EntityMyrmexQueen> {
    private static final double RANGE = 16;
    private static final double REACH = 1.5;
    private static final int ATTACK_INTERVAL = 20;
    private static final int MAX_CHASE_TIME = 300;
    private static final int RETRY_DELAY = 60;

    private EntityLivingBase rival;
    private int nextTry;
    private int nextAttack;
    private int chaseEnd;

    public AIKillRivals(EntityMyrmexQueen myrmex) {
        super(myrmex);
    }

    @Override
    public boolean shouldExecute() {
        if (!this.myrmex.canMove() || this.myrmex.getAttackTarget() != null || this.myrmex.ticksExisted < this.nextTry) return false;
        this.rival = this.myrmex.world.getEntitiesWithinAABB(EntityLivingBase.class, this.myrmex.getEntityBoundingBox().grow(RANGE, 4, RANGE), this::isRival)
                .stream().min(Comparator.comparingDouble(this.myrmex::getDistanceSq)).orElse(null);
        return this.rival != null;
    }

    private boolean isRival(EntityLivingBase entity) {
        return entity.isEntityAlive() && !entity.isRiding() && AIPickupBabies.isBaby(entity) && AIPickupBabies.isQueen(entity);
    }

    @Override
    public void startExecuting() {
        this.chaseEnd = this.myrmex.ticksExisted + MAX_CHASE_TIME;
        if (!this.isInReach()) this.walk(this.myrmex.getNavigator().getPathToEntityLiving(this.rival));
    }

    @Override
    public boolean shouldContinueExecuting() {
        return this.myrmex.canMove() && this.isRival(this.rival)
                && (this.isInReach() || !this.myrmex.getNavigator().noPath() && this.myrmex.ticksExisted < this.chaseEnd);
    }

    private boolean isInReach() {
        return this.myrmex.getEntityBoundingBox().grow(REACH).intersects(this.rival.getEntityBoundingBox());
    }

    @Override
    public void updateTask() {
        this.myrmex.getLookHelper().setLookPositionWithEntity(this.rival, 30, 30);
        if (!this.isInReach() || this.myrmex.ticksExisted < this.nextAttack) return;
        this.nextAttack = this.myrmex.ticksExisted + ATTACK_INTERVAL;
        this.myrmex.getNavigator().clearPath();
        this.myrmex.setAnimation(EntityMyrmexQueen.ANIMATION_BITE);
        this.rival.attackEntityFrom(this.getDamageSource(), (float) this.myrmex.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).getAttributeValue());
    }

    /** Hives fight back against everyone who attacks their members, including their own queen */
    private DamageSource getDamageSource() {
        boolean isSameHive = this.rival instanceof IHiveMember && IHiveMember.getHive(this.rival) == this.getHive();
        return isSameHive ? DamageSource.GENERIC : DamageSource.causeMobDamage(this.myrmex);
    }

    @Override
    public void resetTask() {
        this.nextTry = this.myrmex.ticksExisted + RETRY_DELAY;
    }
}
