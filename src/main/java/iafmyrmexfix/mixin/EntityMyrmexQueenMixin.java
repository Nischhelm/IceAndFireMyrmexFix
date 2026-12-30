package iafmyrmexfix.mixin;

import com.github.alexthe666.iceandfire.entity.EntityMyrmexQueen;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import iafmyrmexfix.MyrmexConfig;
import iafmyrmexfix.hive.HiveDecoration;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Slice;

import java.util.Random;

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

    @WrapOperation(
            method = "onLivingUpdate",
            at = @At(value = "INVOKE", target = "getRandomCaste(Lnet/minecraft/world/World;Ljava/util/Random;Z)I", remap = false)
    )
    private int iafmyrmexfix_useEggWeights(World world, Random rand, boolean royal, Operation<Integer> original) {
        MyrmexConfig.EggWeights weights = MyrmexConfig.hiveGrowth.eggWeights;
        int caste = HiveDecoration.getWeightedIndex(rand, weights.worker, weights.soldier, royal ? weights.royal : 0, weights.sentinel);
        return caste == -1 ? original.call(world, rand, royal) : caste;
    }
}
