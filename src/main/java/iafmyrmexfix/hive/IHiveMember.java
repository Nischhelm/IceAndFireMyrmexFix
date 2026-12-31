package iafmyrmexfix.hive;

import net.minecraft.entity.Entity;

import javax.annotation.Nullable;

/** Implemented by EntityMyrmexBase */
public interface IHiveMember {
    @Nullable IHive iafmyrmexfix$getHive();

    /** Time since the start of the current growth stage */
    int iafmyrmexfix$getGrowthTicks();

    @Nullable
    static IHive getHive(Entity myrmex) {
        return ((IHiveMember) myrmex).iafmyrmexfix$getHive();
    }
}
