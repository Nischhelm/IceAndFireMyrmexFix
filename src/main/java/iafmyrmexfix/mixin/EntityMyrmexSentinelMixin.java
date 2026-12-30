package iafmyrmexfix.mixin;

import com.github.alexthe666.iceandfire.entity.EntityMyrmexSentinel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(EntityMyrmexSentinel.class)
public abstract class EntityMyrmexSentinelMixin {

    // Entities wider than one block have trouble finding a path through the tunnels of a hive
    @ModifyArg(
            method = "<init>",
            at = @At(value = "INVOKE", target = "Lcom/github/alexthe666/iceandfire/entity/EntityMyrmexSentinel;setSize(FF)V"),
            index = 0
    )
    private float iafmyrmexfix_reduceWidth(float width) {
        return 0.99F;
    }
}
