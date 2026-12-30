package iafmyrmexfix.ai;

import com.github.alexthe666.iceandfire.entity.EntityMyrmexBase;
import com.github.alexthe666.iceandfire.entity.ai.MyrmexAIMoveThroughHive;
import iafmyrmexfix.Tags;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAITasks;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.ArrayList;
import java.util.function.Function;

@Mod.EventBusSubscriber(modid = Tags.MODID)
public class MyrmexTaskHandler {

    @SubscribeEvent
    public static void onEntityJoinWorld(EntityJoinWorldEvent event) {
        if (event.getWorld().isRemote || !(event.getEntity() instanceof EntityMyrmexBase)) return;
        EntityMyrmexBase myrmex = (EntityMyrmexBase) event.getEntity();
        replace(myrmex, MyrmexAIMoveThroughHive.class, AIMoveThroughHive::new);
    }

    private static void replace(EntityMyrmexBase myrmex, Class<? extends EntityAIBase> original, Function<EntityMyrmexBase, EntityAIBase> replacement) {
        for (EntityAITasks.EntityAITaskEntry entry : new ArrayList<>(myrmex.tasks.taskEntries)) {
            if (entry.action.getClass() != original) continue;
            myrmex.tasks.removeTask(entry.action);
            myrmex.tasks.addTask(entry.priority, replacement.apply(myrmex));
        }
    }
}
