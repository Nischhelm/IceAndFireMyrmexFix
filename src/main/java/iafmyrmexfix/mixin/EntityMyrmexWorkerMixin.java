package iafmyrmexfix.mixin;

import com.github.alexthe666.iceandfire.entity.EntityMyrmexEgg;
import com.github.alexthe666.iceandfire.entity.EntityMyrmexWorker;
import com.llamalad7.mixinextras.sugar.Local;
import iafmyrmexfix.MyrmexConfig;
import iafmyrmexfix.hive.IHive;
import iafmyrmexfix.hive.IHiveMember;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityMyrmexWorker.class)
public abstract class   EntityMyrmexWorkerMixin {

    @Inject(
            method = "onLivingUpdate",
            at = @At(value = "INVOKE", target = "Lcom/github/alexthe666/iceandfire/entity/EntityMyrmexEgg;setMyrmexCaste(I)V", remap = false)
    )
    private void iafmyrmexfix_setHiveOfEgg(CallbackInfo ci, @Local EntityMyrmexEgg egg) {
        IHive hive = IHiveMember.getHive((Entity) (Object) this);
        if (MyrmexConfig.queenEggsBelongToHive && hive != null) egg.hiveUUID = hive.iafmyrmexfix$getUUID();
    }
}
