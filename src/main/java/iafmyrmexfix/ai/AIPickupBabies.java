package iafmyrmexfix.ai;

import com.github.alexthe666.iceandfire.entity.EntityMyrmexBase;
import com.github.alexthe666.iceandfire.entity.EntityMyrmexEgg;
import com.github.alexthe666.iceandfire.entity.EntityMyrmexQueen;
import com.github.alexthe666.iceandfire.entity.EntityMyrmexWorker;
import iafmyrmexfix.hive.IHive;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.math.BlockPos;

import java.util.Collections;
import java.util.List;

/** Picks up eggs and babies that aren't in a nursery, or in the queen's room if they are queens */
public class AIPickupBabies extends AIPickup<EntityLivingBase> {
    private static final int QUEEN_CASTE = 4;

    public AIPickupBabies(EntityMyrmexWorker myrmex) {
        super(myrmex, EntityLivingBase.class, myrmex.getNavigator().getPathSearchRange());
    }

    @Override
    protected boolean canPickup(EntityLivingBase entity) {
        IHive hive = this.getHive();
        if (hive == null || entity.isRiding() || !isBaby(entity)) return false;
        List<BlockPos> rooms = getRooms(entity, hive);
        return !rooms.isEmpty() && rooms.stream().noneMatch(room -> isInRoom(entity, room));
    }

    /** The rooms the baby belongs in */
    static List<BlockPos> getRooms(Entity baby, IHive hive) {
        return isQueen(baby) ? Collections.singletonList(hive.iafmyrmexfix$getCenter()) : hive.iafmyrmexfix$getNurseries();
    }

    public static boolean isQueen(Entity entity) {
        return entity instanceof EntityMyrmexQueen || entity instanceof EntityMyrmexEgg && ((EntityMyrmexEgg) entity).getMyrmexCaste() == QUEEN_CASTE;
    }

    static boolean isBaby(Entity entity) {
        return entity instanceof EntityMyrmexEgg || entity instanceof EntityMyrmexBase && ((EntityMyrmexBase) entity).getGrowthStage() < 2;
    }

    static boolean isInRoom(Entity entity, BlockPos room) {
        return entity.getDistanceSqToCenter(room) < 64;
    }

    @Override
    protected void pickup(EntityLivingBase baby) {
        baby.startRiding(this.myrmex);
    }
}
