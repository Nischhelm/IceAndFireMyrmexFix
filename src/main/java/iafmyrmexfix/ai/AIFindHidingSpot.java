package iafmyrmexfix.ai;

import com.github.alexthe666.iceandfire.entity.EntityMyrmexSentinel;
import iafmyrmexfix.hive.IHive;
import net.minecraft.util.math.BlockPos;

import java.util.Random;

/** Looks for a spot outside of the hive with no other hidden sentinel around */
public class AIFindHidingSpot extends AIMyrmex<EntityMyrmexSentinel> {
    private static final int RADIUS = 32;
    private static final int MIN_ENTRANCE_DISTANCE = 10;
    private static final int MAX_ENTRANCE_DISTANCE = 80;

    private BlockPos target;

    public AIFindHidingSpot(EntityMyrmexSentinel myrmex) {
        super(myrmex);
    }

    @Override
    public boolean shouldExecute() {
        if (!this.isIdle() || this.myrmex.isOnResin() || isInHive(this.myrmex)) return false;
        this.target = this.getRandomTarget();
        return true;
    }

    private BlockPos getRandomTarget() {
        Random rand = this.myrmex.getRNG();
        BlockPos pos = this.myrmex.getPosition().add(rand.nextInt(RADIUS * 2) - RADIUS, 5, rand.nextInt(RADIUS * 2) - RADIUS);
        pos = getGround(this.myrmex.world, pos);
        IHive hive = this.getHive();
        if (hive == null) return pos;
        BlockPos entrance = hive.iafmyrmexfix$getNearestEntrance(this.myrmex, false);
        return entrance.distanceSq(pos) > MAX_ENTRANCE_DISTANCE * MAX_ENTRANCE_DISTANCE ? entrance : pos;
    }

    @Override
    public void startExecuting() {
        this.walk(this.getPath(this.target));
    }

    @Override
    public boolean shouldContinueExecuting() {
        return !this.myrmex.getNavigator().noPath() && this.myrmex.getAttackTarget() == null;
    }

    @Override
    public void resetTask() {
        if (this.myrmex.getAttackTarget() != null || this.myrmex.getDistanceSqToCenter(this.target) >= 4) return;
        if (!this.myrmex.isOnResin() && !this.isBlockingEntrance() && !this.isHiddenSentinelNear()) this.myrmex.setHiding(true);
    }

    private boolean isBlockingEntrance() {
        IHive hive = this.getHive();
        return hive != null && this.myrmex.getDistanceSqToCenter(hive.iafmyrmexfix$getNearestEntrance(this.myrmex, false)) < MIN_ENTRANCE_DISTANCE * MIN_ENTRANCE_DISTANCE;
    }

    private boolean isHiddenSentinelNear() {
        return !this.myrmex.world.getEntitiesWithinAABB(EntityMyrmexSentinel.class, this.myrmex.getEntityBoundingBox().grow(RADIUS, 14, RADIUS),
                other -> other != this.myrmex && other.isHiding()).isEmpty();
    }
}
