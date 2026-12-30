package iafmyrmexfix;

import com.github.alexthe666.iceandfire.entity.*;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.IAttribute;

import javax.annotation.Nullable;

public class MyrmexStats {

    /** Null for swarmers, which are royals too, but have their own stats in the config of Ice and Fire */
    @Nullable
    public static MyrmexConfig.Caste getConfig(EntityMyrmexBase myrmex) {
        if (myrmex instanceof EntityMyrmexWorker) return MyrmexConfig.fighting.worker;
        if (myrmex instanceof EntityMyrmexSoldier) return MyrmexConfig.fighting.soldier;
        if (myrmex instanceof EntityMyrmexSentinel) return MyrmexConfig.fighting.sentinel;
        if (myrmex instanceof EntityMyrmexQueen) return MyrmexConfig.fighting.queen;
        return myrmex.getClass() == EntityMyrmexRoyal.class ? MyrmexConfig.fighting.royal : null;
    }

    public static void applyMultipliers(EntityMyrmexBase myrmex) {
        MyrmexConfig.Caste config = getConfig(myrmex);
        if (config == null) return;
        multiply(myrmex, SharedMonsterAttributes.ARMOR, config.armorMultiplier);
        multiply(myrmex, SharedMonsterAttributes.ATTACK_DAMAGE, config.damageMultiplier);
        if (config.healthMultiplier == 1) return;
        multiply(myrmex, SharedMonsterAttributes.MAX_HEALTH, config.healthMultiplier);
        myrmex.setHealth(myrmex.getMaxHealth());
    }

    /** @param damage of the sting with the multiplier of Ice and Fire */
    public static float getStingDamage(EntityMyrmexBase myrmex, float damage) {
        MyrmexConfig.Caste config = getConfig(myrmex);
        if (config == null) return damage;
        return (float) (damage * config.stingMultiplier / (myrmex instanceof EntityMyrmexSentinel ? 1 : 2));
    }

    private static void multiply(EntityMyrmexBase myrmex, IAttribute attribute, double multiplier) {
        myrmex.getEntityAttribute(attribute).setBaseValue(myrmex.getEntityAttribute(attribute).getBaseValue() * multiplier);
    }
}
