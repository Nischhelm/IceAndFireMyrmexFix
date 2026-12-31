package iafmyrmexfix.mixin;

import com.github.alexthe666.iceandfire.entity.EntityMyrmexEgg;
import com.github.alexthe666.iceandfire.entity.EntityMyrmexWorker;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.sugar.Local;
import iafmyrmexfix.MyrmexConfig;
import iafmyrmexfix.SlimyResin;
import iafmyrmexfix.hive.IHive;
import iafmyrmexfix.hive.IHiveMember;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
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

    /** Clients also deal suffocation damage when a worker gets moved through the edge of a block, but only the server knows if it's still carrying something */
    @WrapWithCondition(
            method = "attackEntityFrom",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;dismountRidingEntity()V")
    )
    private boolean iafmyrmexfix_keepCarryingOnClient(Entity passenger) {
        return !passenger.world.isRemote;
    }

    @WrapMethod(method = "onPickupItem", remap = false)
    private void iafmyrmexfix_noRewardForSlimyItems(EntityItem item, Operation<Void> original) {
        if (!MyrmexConfig.fixXPDupe || !SlimyResin.isSlimy(item.getItem())) original.call(item);
    }

    @Inject(
            method = "onPickupItem",
            at = @At(value = "INVOKE", target = "modifyPlayerReputation(Ljava/util/UUID;I)I", remap = false),
            remap = false
    )
    private void iafmyrmexfix_makeItemSlimy(EntityItem item, CallbackInfo ci) {
        if (MyrmexConfig.fixXPDupe) SlimyResin.makeSlimy(item.getItem());
    }

    /** The RotN edition reads it from the config of Ice and Fire instead */
    @ModifyExpressionValue(method = "onPickupItem", at = @At(value = "CONSTANT", args = "intValue=5"), remap = false, require = 0)
    private int iafmyrmexfix_setResinGain(int original) {
        return MyrmexConfig.reputation.resin;
    }
}
