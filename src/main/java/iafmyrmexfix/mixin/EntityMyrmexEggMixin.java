package iafmyrmexfix.mixin;

import com.github.alexthe666.iceandfire.entity.EntityMyrmexEgg;
import com.github.alexthe666.iceandfire.world.MyrmexWorldData;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import iafmyrmexfix.MyrmexConfig;
import iafmyrmexfix.hive.IHive;
import net.minecraft.entity.player.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.UUID;

@Mixin(EntityMyrmexEgg.class)
public abstract class EntityMyrmexEggMixin {
    @Shadow(remap = false) public UUID hiveUUID;

    // The hive is saved as HiveUUID
    @ModifyExpressionValue(method = "readEntityFromNBT", at = @At(value = "CONSTANT", args = "stringValue=hiveUUID"))
    private String iafmyrmexfix_fixKey(String original) {
        return "HiveUUID";
    }

    @Inject(method = "onPlayerPlace", at = @At("RETURN"), remap = false)
    private void iafmyrmexfix_setOwnedHive(EntityPlayer player, CallbackInfo ci) {
        if (!MyrmexConfig.playerEggsBelongToHive) return;
        for (Object entry : MyrmexWorldData.get(player.world).getHivelist()) {
            IHive hive = (IHive) entry;
            if (hive.iafmyrmexfix$isOwnedBy(player) && hive.iafmyrmexfix$isNear(player.getPosition(), 100)) this.hiveUUID = hive.iafmyrmexfix$getUUID();
        }
    }
}
