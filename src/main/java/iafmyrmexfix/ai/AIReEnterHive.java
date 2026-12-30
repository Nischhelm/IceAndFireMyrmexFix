package iafmyrmexfix.ai;

import com.github.alexthe666.iceandfire.entity.EntityMyrmexBase;
import iafmyrmexfix.hive.IHive;
import net.minecraft.pathfinding.Path;
import net.minecraft.util.math.BlockPos;

/** Walks to the nearest entrance and then down into the hive */
public class AIReEnterHive extends AIMyrmex<EntityMyrmexBase> {
    private BlockPos target;
    private boolean reachedEntrance;

    public AIReEnterHive(EntityMyrmexBase myrmex) {
        super(myrmex);
    }

    @Override
    public boolean shouldExecute() {
        IHive hive = this.getHive();
        return hive != null && this.myrmex.canMove() && this.myrmex.shouldEnterHive() && (!isInHive(this.myrmex) || this.isInShaft(hive));
    }

    @Override
    public void startExecuting() {
        this.myrmex.isEnteringHive = true;
        this.reachedEntrance = isInHive(this.myrmex);
        if (this.reachedEntrance) this.walkTo(this.getHive().iafmyrmexfix$getNearestEntranceBottom(this.myrmex));
        else this.walkTo(getGround(this.myrmex.world, this.getHive().iafmyrmexfix$getNearestEntrance(this.myrmex, false)));
    }

    @Override
    public boolean shouldContinueExecuting() {
        return this.getHive() != null && !this.myrmex.getNavigator().noPath() && this.myrmex.shouldEnterHive()
                && !(this.reachedEntrance && this.myrmex.getDistanceSq(this.target) < 15);
    }

    @Override
    public void updateTask() {
        if (this.reachedEntrance || this.myrmex.getDistanceSq(this.target) >= 9) return;
        this.reachedEntrance = true;
        this.walkTo(this.getHive().iafmyrmexfix$getNearestEntranceBottom(this.myrmex));
    }

    @Override
    public void resetTask() {
        this.myrmex.isEnteringHive = false;
    }

    private void walkTo(BlockPos pos) {
        this.target = pos;
        Path path = this.getPath(pos);
        if (path != null) this.walk(path);
        else this.moveSomewhereElse();
    }
}
