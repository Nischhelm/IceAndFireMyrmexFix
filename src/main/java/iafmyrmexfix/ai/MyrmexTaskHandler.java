package iafmyrmexfix.ai;

import com.github.alexthe666.iceandfire.entity.*;
import com.github.alexthe666.iceandfire.entity.ai.*;
import iafmyrmexfix.Tags;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAITasks;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.ArrayList;
import java.util.function.Function;

/** Replaces the tasks of myrmex when they join the world */
@Mod.EventBusSubscriber(modid = Tags.MODID)
public class MyrmexTaskHandler {

    @SubscribeEvent
    public static void onEntityJoinWorld(EntityJoinWorldEvent event) {
        if (event.getWorld().isRemote || !(event.getEntity() instanceof EntityMyrmexBase)) return;
        EntityMyrmexBase myrmex = (EntityMyrmexBase) event.getEntity();
        // Swarmers are royals too, but follow their summoner
        if (myrmex instanceof EntityMyrmexRoyal && myrmex.getClass() != EntityMyrmexRoyal.class) return;

        replace(myrmex, myrmex.tasks, MyrmexAIMoveThroughHive.class, AIMoveThroughHive::new);
        replace(myrmex, myrmex.tasks, MyrmexAIWanderHiveCenter.class, AISitIdle::new, AIWanderHiveCenter::new);
        replace(myrmex, myrmex.tasks, MyrmexAILeaveHive.class, AILeaveHive::new);
        replace(myrmex, myrmex.tasks, MyrmexAIReEnterHive.class, AIReEnterHive::new);

        if (myrmex instanceof EntityMyrmexWorker) {
            EntityMyrmexWorker worker = (EntityMyrmexWorker) myrmex;
            replace(worker, worker.tasks, MyrmexAIStoreBabies.class, AIStoreBabies::new);
            replace(worker, worker.tasks, MyrmexAIStoreItems.class, AIStoreItems::new);
            replace(worker, worker.tasks, MyrmexAIForage.class, AIForage::new);
            // Before entering the hive, which workers do as soon as they hold something
            worker.tasks.addTask(3, new AIExtendEntrance(worker));
            replace(worker, worker.targetTasks, MyrmexAIForageForItems.class, AIForageForItems::new);
            replace(worker, worker.targetTasks, MyrmexAIPickupBabies.class, AIPickupBabies::new);
        } else if (myrmex instanceof EntityMyrmexSoldier) {
            EntityMyrmexSoldier soldier = (EntityMyrmexSoldier) myrmex;
            replace(soldier, soldier.tasks, MyrmexAIEscortEntity.class, AIEscortEntity::new);
            replace(soldier, soldier.targetTasks, MyrmexAIFindGaurdingEntity.class, AIFindGuardingEntity::new);
        } else if (myrmex instanceof EntityMyrmexSentinel) {
            EntityMyrmexSentinel sentinel = (EntityMyrmexSentinel) myrmex;
            replace(sentinel, sentinel.tasks, MyrmexAIFindHidingSpot.class, AIFindHidingSpot::new);
        } else if (myrmex instanceof EntityMyrmexRoyal) {
            EntityMyrmexRoyal royal = (EntityMyrmexRoyal) myrmex;
            replace(royal, royal.tasks, MyrmexAIMoveToMate.class, AIMoveToMate::new);
            replace(royal, royal.targetTasks, MyrmexAIFindMate.class, AIFindMate::new);
        } else if (myrmex instanceof EntityMyrmexQueen) {
            myrmex.tasks.addTask(2, new AIKillRivals((EntityMyrmexQueen) myrmex));
        }
    }

    @SafeVarargs
    private static <T extends EntityMyrmexBase> void replace(T myrmex, EntityAITasks tasks, Class<? extends EntityAIBase> original, Function<T, EntityAIBase>... replacements) {
        for (EntityAITasks.EntityAITaskEntry entry : new ArrayList<>(tasks.taskEntries)) {
            if (entry.action.getClass() != original) continue;
            tasks.removeTask(entry.action);
            for (Function<T, EntityAIBase> replacement : replacements) tasks.addTask(entry.priority, replacement.apply(myrmex));
        }
    }
}
