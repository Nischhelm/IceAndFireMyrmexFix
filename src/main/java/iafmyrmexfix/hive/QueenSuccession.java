package iafmyrmexfix.hive;

import com.github.alexthe666.iceandfire.entity.EntityMyrmexBase;
import com.github.alexthe666.iceandfire.entity.EntityMyrmexEgg;
import com.github.alexthe666.iceandfire.entity.EntityMyrmexQueen;
import com.github.alexthe666.iceandfire.entity.EntityMyrmexRoyal;
import iafmyrmexfix.ai.AIMyrmex;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/** Turns a royal or baby of a hive without a queen into the new queen */
public class QueenSuccession {

    /** @return whether the hive has a queen now */
    public static boolean findQueen(IHive hive, World world) {
        List<EntityMyrmexBase> members = world.getEntities(EntityMyrmexBase.class, myrmex -> myrmex.isEntityAlive() && IHiveMember.getHive(myrmex) == hive);
        if (members.stream().anyMatch(EntityMyrmexQueen.class::isInstance)) return true;

        // Swarmers are royals too
        List<EntityMyrmexBase> royals = members.stream()
                .filter(myrmex -> myrmex.getClass() == EntityMyrmexRoyal.class && myrmex.getGrowthStage() >= 2 && AIMyrmex.isInHive(myrmex))
                .sorted(Comparator.comparingDouble(royal -> royal.getDistanceSq(hive.iafmyrmexfix$getCenter())))
                .collect(Collectors.toList());
        for (EntityMyrmexBase royal : royals)
            if (replace(royal, hive, world, royal.isJungle(), royal.getGrowthStage(), 0)) return true;
        // Queens are larger, so royals in narrow spots have to walk somewhere else first
        if (!royals.isEmpty()) return false;

        EntityMyrmexEgg egg = world.getEntities(EntityMyrmexEgg.class, entity -> entity.isEntityAlive()
                        && hive.iafmyrmexfix$getUUID().equals(entity.hiveUUID) && hive.iafmyrmexfix$isNear(entity.getPosition(), 0))
                .stream().min(Comparator.comparingInt(EntityMyrmexEgg::getMyrmexAge)).orElse(null);
        if (egg != null) return replace(egg, hive, world, egg.isJungle(), 0, 0);

        EntityMyrmexBase baby = members.stream()
                .filter(myrmex -> myrmex.getGrowthStage() == 0 && hive.iafmyrmexfix$isNear(myrmex.getPosition(), 0))
                .min(Comparator.comparingInt(QueenSuccession::getGrowthTicks)).orElse(null);
        return baby != null && replace(baby, hive, world, baby.isJungle(), 0, getGrowthTicks(baby));
    }

    private static int getGrowthTicks(EntityMyrmexBase myrmex) {
        return ((IHiveMember) myrmex).iafmyrmexfix$getGrowthTicks();
    }

    private static boolean replace(EntityLivingBase entity, IHive hive, World world, boolean isJungle, int growthStage, int growthTicks) {
        EntityMyrmexQueen queen = new EntityMyrmexQueen(world);
        queen.copyLocationAndAnglesFrom(entity);
        if (growthStage >= 2 && queen.isEntityInsideOpaqueBlock()) return false;

        // The parameter type of setHive depends on the Ice and Fire version, reading the hive from nbt works with all of them
        NBTTagCompound nbt = new NBTTagCompound();
        nbt.setInteger("GrowthStage", growthStage);
        nbt.setInteger("GrowthTicks", growthTicks);
        nbt.setBoolean("Variant", isJungle);
        nbt.setBoolean("MadeHome", true);
        nbt.setUniqueId("HiveUUID", hive.iafmyrmexfix$getUUID());
        queen.readEntityFromNBT(nbt);
        if (entity.hasCustomName()) queen.setCustomNameTag(entity.getCustomNameTag());

        entity.dismountRidingEntity();
        entity.setDead();
        world.spawnEntity(queen);
        return true;
    }
}
