package iafmyrmexfix.ai;

import com.github.alexthe666.iceandfire.entity.EntityMyrmexWorker;
import iafmyrmexfix.hive.IHive;
import net.minecraft.entity.Entity;
import net.minecraft.pathfinding.Path;
import net.minecraft.pathfinding.PathPoint;

import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Walks to the nearest wanted entity and picks it up, ignores unreachable ones for a while */
public abstract class AIPickup<E extends Entity> extends AIMyrmex<EntityMyrmexWorker> {
    private static final int IGNORE_TIME = 600;
    private static final int PICKUP_DISTANCE_SQ = 4;

    private final Class<E> type;
    private final double range;
    private final Map<UUID, Integer> ignoredUntil = new HashMap<>();
    private E target;
    private Path path;
    private boolean wasInShaft;

    protected AIPickup(EntityMyrmexWorker myrmex, Class<E> type, double range) {
        super(myrmex);
        this.type = type;
        this.range = range;
    }

    protected abstract boolean canPickup(E entity);

    protected abstract void pickup(E entity);

    @Override
    public boolean shouldExecute() {
        if (!this.isIdle() || !this.myrmex.shouldLeaveHive() || !this.myrmex.keepSearching) return false;
        this.ignoredUntil.values().removeIf(tick -> tick < this.myrmex.ticksExisted);
        // Paths out of the steep shaft are hard to find, so everything ignored in there gets another chance
        IHive hive = this.getHive();
        boolean isInShaft = hive != null && this.isInShaft(hive) && this.myrmex.posY < hive.iafmyrmexfix$getNearestEntrance(this.myrmex, false).getY();
        if (this.wasInShaft && !isInShaft) this.ignoredUntil.clear();
        this.wasInShaft = isInShaft;
        this.target = this.myrmex.world.getEntitiesWithinAABB(this.type, this.myrmex.getEntityBoundingBox().grow(this.range, 4, this.range),
                        entity -> entity.isEntityAlive() && !this.ignoredUntil.containsKey(entity.getUniqueID()) && this.canPickup(entity))
                .stream().min(Comparator.comparingDouble(this.myrmex::getDistanceSq)).orElse(null);
        if (this.target == null) return false;

        this.path = this.myrmex.getNavigator().getPathToEntityLiving(this.target);
        PathPoint end = this.path == null ? null : this.path.getFinalPathPoint();
        if (this.isInReach() || end != null && this.target.getDistanceSq(end.x + 0.5, end.y, end.z + 0.5) < PICKUP_DISTANCE_SQ) return true;
        this.ignoreTarget();
        return false;
    }

    private boolean isInReach() {
        return this.myrmex.getDistanceSq(this.target) < PICKUP_DISTANCE_SQ;
    }

    private void ignoreTarget() {
        this.ignoredUntil.put(this.target.getUniqueID(), this.myrmex.ticksExisted + IGNORE_TIME);
    }

    @Override
    public void startExecuting() {
        this.walk(this.path);
    }

    @Override
    public boolean shouldContinueExecuting() {
        return this.target.isEntityAlive() && this.canPickup(this.target) && this.myrmex.shouldLeaveHive()
                && (this.isInReach() || !this.myrmex.getNavigator().noPath());
    }

    @Override
    public void updateTask() {
        if (!this.isInReach()) return;
        this.myrmex.getNavigator().clearPath();
        this.pickup(this.target);
    }

    @Override
    public void resetTask() {
        this.ignoreTarget();
    }
}
