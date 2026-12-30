package iafmyrmexfix.ai;

import com.github.alexthe666.iceandfire.entity.EntityMyrmexBase;
import iafmyrmexfix.hive.IHive;
import net.minecraft.pathfinding.Path;
import net.minecraft.util.math.BlockPos;

import java.util.Random;

/** Walks to the queen's room and around in it */
public class AIWanderHiveCenter extends AIMyrmex<EntityMyrmexBase> {
    private Path path;

    public AIWanderHiveCenter(EntityMyrmexBase myrmex) {
        super(myrmex);
    }

    @Override
    public boolean shouldExecute() {
        IHive hive = this.getHive();
        if (hive == null || !this.isIdle() || !this.myrmex.shouldEnterHive() || !isInHive(this.myrmex)) return false;

        BlockPos pos = hive.iafmyrmexfix$getRoomTree().getNearestRoom(this.myrmex.getPosition()).getRoomTowardsQueen().getPos();
        Random rand = this.myrmex.getRNG();
        this.path = this.getPath(getGround(this.myrmex.world, pos.add(rand.nextInt(9) - 4, 0, rand.nextInt(9) - 4)));
        return this.path != null;
    }

    @Override
    public void startExecuting() {
        this.walk(this.path);
    }

    @Override
    public boolean shouldContinueExecuting() {
        return !this.myrmex.getNavigator().noPath() && this.myrmex.shouldEnterHive();
    }
}
