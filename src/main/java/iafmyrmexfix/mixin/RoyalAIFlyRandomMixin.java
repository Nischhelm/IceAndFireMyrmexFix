package iafmyrmexfix.mixin;

import com.github.alexthe666.iceandfire.entity.EntityMyrmexRoyal;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import iafmyrmexfix.MyrmexConfig;
import iafmyrmexfix.hive.IHive;
import iafmyrmexfix.hive.IHiveMember;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Random;

@Mixin(targets = "com.github.alexthe666.iceandfire.entity.EntityMyrmexRoyal$AIFlyRandom")
public abstract class RoyalAIFlyRandomMixin {

    /** Choosing the further one of two random directions makes royals drift away from their hive until they can mate */
    @WrapOperation(
            method = {"shouldExecute", "updateTask"},
            at = @At(value = "INVOKE", target = "Lcom/github/alexthe666/iceandfire/entity/EntityMyrmexRoyal;getPositionRelativetoGround(Lnet/minecraft/entity/Entity;Lnet/minecraft/world/World;DDLjava/util/Random;)Lnet/minecraft/util/math/BlockPos;", remap = false)
    )
    private BlockPos iafmyrmexfix_flyAwayFromHive(Entity royal, World world, double x, double z, Random rand, Operation<BlockPos> original) {
        BlockPos pos = original.call(royal, world, x, z, rand);
        IHive hive = royal.getClass() == EntityMyrmexRoyal.class ? IHiveMember.getHive(royal) : null;
        if (hive == null || !hive.iafmyrmexfix$isNear(royal.getPosition(), MyrmexConfig.hiveGrowth.minDistance)) return pos;

        double distance = Math.hypot(x - royal.posX, z - royal.posZ);
        double angle = 2 * Math.PI * rand.nextDouble();
        BlockPos other = original.call(royal, world, royal.posX + distance * Math.cos(angle), royal.posZ + distance * Math.sin(angle), rand);
        BlockPos center = hive.iafmyrmexfix$getCenter();
        return center.distanceSq(other) > center.distanceSq(pos) ? other : pos;
    }
}
