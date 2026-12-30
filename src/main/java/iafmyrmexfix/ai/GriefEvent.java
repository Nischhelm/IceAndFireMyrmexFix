package iafmyrmexfix.ai;

import net.minecraft.entity.EntityLiving;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.Event;

import java.lang.reflect.Constructor;

/** Posts Ice and Fire's GenericGriefEvent, which only exists in 1.9.1 and RotN Edition */
class GriefEvent {
    private static final Constructor<?> CONSTRUCTOR = findConstructor();

    private static Constructor<?> findConstructor() {
        try {
            return Class.forName("com.github.alexthe666.iceandfire.api.event.GenericGriefEvent")
                    .getConstructor(EntityLiving.class, double.class, double.class, double.class);
        } catch (ClassNotFoundException e) {
            return null;
        } catch (NoSuchMethodException e) {
            throw new IllegalStateException(e);
        }
    }

    static boolean isCanceled(EntityLiving entity, BlockPos pos) {
        if (CONSTRUCTOR == null) return false;
        try {
            return MinecraftForge.EVENT_BUS.post((Event) CONSTRUCTOR.newInstance(entity, pos.getX(), pos.getY(), pos.getZ()));
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }
}
