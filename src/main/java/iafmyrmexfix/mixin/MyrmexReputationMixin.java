package iafmyrmexfix.mixin;

import com.github.alexthe666.iceandfire.entity.EntityMyrmexBase;
import iafmyrmexfix.MyrmexConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(EntityMyrmexBase.class)
public abstract class MyrmexReputationMixin {
    /** Ice and Fire multiplies this with the importance of the attacked myrmex */
    @Unique private static final int iafmyrmexfix$ATTACK_LOSS = 5;

    @ModifyArg(method = "useRecipe", at = @At(value = "INVOKE", target = "modifyPlayerReputation(Ljava/util/UUID;I)I", remap = false), index = 1)
    private int iafmyrmexfix_setTradeGain(int original) {
        return MyrmexConfig.reputation.trade;
    }

    @ModifyArg(method = "updateAITasks", at = @At(value = "INVOKE", target = "modifyPlayerReputation(Ljava/util/UUID;I)I", remap = false), index = 1)
    private int iafmyrmexfix_setUnlockedTradesGain(int original) {
        return MyrmexConfig.reputation.unlockedTrades;
    }

    @ModifyArg(method = "setRevengeTarget", at = @At(value = "INVOKE", target = "modifyPlayerReputation(Ljava/util/UUID;I)I", remap = false), index = 1)
    private int iafmyrmexfix_setAttackLoss(int original) {
        return original / iafmyrmexfix$ATTACK_LOSS * MyrmexConfig.reputation.attack;
    }

    @ModifyArg(method = "onDeath", at = @At(value = "INVOKE", target = "modifyPlayerReputation(Ljava/util/UUID;I)I", remap = false), index = 1)
    private int iafmyrmexfix_setKillLoss(int original) {
        return -MyrmexConfig.reputation.kill;
    }
}
