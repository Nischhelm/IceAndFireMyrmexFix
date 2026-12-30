package iafmyrmexfix.mixin;

import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import iafmyrmexfix.MyrmexConfig;
import iafmyrmexfix.hive.HiveDecoration;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Random;

@Pseudo
@Mixin(targets = {
        "com.github.alexthe666.iceandfire.world.gen.WorldGenMyrmexDecoration", // 1.9.1, RotN
        "com.github.alexthe666.iceandfire.structures.WorldGenMyrmexDecoration" // 1.7.1, RLCraft
})
public abstract class WorldGenMyrmexDecorationMixin {

    @Inject(method = "generateLeaves", at = @At("HEAD"), remap = false)
    private static void iafmyrmexfix_chooseLeaves(World world, BlockPos pos, BlockPos origin, int radius, Random rand, CallbackInfo ci, @Share("leaves") LocalRef<IBlockState> leaves) {
        leaves.set(HiveDecoration.getRandomState(MyrmexConfig.hiveGeneration.decoration.leaves, rand));
    }

    @ModifyArg(
            method = "generateLeaves",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;setBlockState(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/state/IBlockState;I)Z", remap = true),
            remap = false
    )
    private static IBlockState iafmyrmexfix_useLeaves(IBlockState original, @Share("leaves") LocalRef<IBlockState> leaves) {
        return leaves.get() != null ? leaves.get() : original;
    }
}
