package iafmyrmexfix.mixin;

import com.github.alexthe666.iceandfire.entity.*;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import iafmyrmexfix.MyrmexConfig;
import iafmyrmexfix.MyrmexStats;
import net.ilexiconn.llibrary.server.animation.Animation;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({EntityMyrmexWorker.class, EntityMyrmexSoldier.class, EntityMyrmexSentinel.class, EntityMyrmexRoyal.class, EntityMyrmexQueen.class})
public abstract class MyrmexAttackMixin {
    @Shadow(remap = false) @Final public static Animation ANIMATION_STING;

    @WrapOperation(method = "onLivingUpdate", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/EntityLivingBase;attackEntityFrom(Lnet/minecraft/util/DamageSource;F)Z"))
    private boolean iafmyrmexfix_changeStingDamage(EntityLivingBase target, DamageSource source, float damage, Operation<Boolean> original) {
        EntityMyrmexBase myrmex = (EntityMyrmexBase) (Object) this;
        MyrmexConfig.Caste config = MyrmexStats.getConfig(myrmex);
        if (config != null && myrmex.getAnimation() == ANIMATION_STING) damage = config.getStingDamage(damage);
        return original.call(target, source, damage);
    }

    @WrapOperation(method = "onLivingUpdate", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/EntityLivingBase;addPotionEffect(Lnet/minecraft/potion/PotionEffect;)V"))
    private void iafmyrmexfix_changePoison(EntityLivingBase target, PotionEffect effect, Operation<Void> original) {
        MyrmexConfig.Caste config = MyrmexStats.getConfig((EntityMyrmexBase) (Object) this);
        if (config != null) effect = new PotionEffect(effect.getPotion(), config.poisonDuration, config.poisonLevel - 1);
        if (effect.getDuration() > 0) original.call(target, effect);
    }
}
