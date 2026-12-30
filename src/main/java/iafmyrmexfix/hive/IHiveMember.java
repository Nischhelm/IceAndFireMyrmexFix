package iafmyrmexfix.hive;

import net.minecraft.entity.Entity;

import javax.annotation.Nullable;

/** Implemented by EntityMyrmexBase */
public interface IHiveMember {
    @Nullable IHive iafmyrmexfix$getHive();

    @Nullable
    static IHive getHive(Entity myrmex) {
        return ((IHiveMember) myrmex).iafmyrmexfix$getHive();
    }
}
