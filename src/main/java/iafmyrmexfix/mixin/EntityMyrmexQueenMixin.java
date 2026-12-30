package iafmyrmexfix.mixin;

import com.github.alexthe666.iceandfire.entity.EntityMyrmexQueen;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import iafmyrmexfix.MyrmexConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Slice;

@Mixin(EntityMyrmexQueen.class)
public abstract class EntityMyrmexQueenMixin {

    @ModifyExpressionValue(
            method = "onLivingUpdate",
            slice = @Slice(from = @At(value = "INVOKE", target = "setMadeHome(Z)V", remap = false)),
            at = @At(value = "CONSTANT", args = "intValue=3", ordinal = 0)
    )
    private int iafmyrmexfix_setWorkerCount(int original) {
        return MyrmexConfig.hiveGeneration.inhabitants.workersOfNewQueens;
    }
}
