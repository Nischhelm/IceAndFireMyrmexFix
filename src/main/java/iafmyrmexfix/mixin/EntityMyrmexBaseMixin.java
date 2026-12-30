package iafmyrmexfix.mixin;

import com.github.alexthe666.iceandfire.entity.EntityMyrmexBase;
import iafmyrmexfix.hive.IHive;
import iafmyrmexfix.hive.IHiveMember;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityMyrmexBase.class)
public abstract class EntityMyrmexBaseMixin implements IHiveMember {
    @Unique private IHive iafmyrmexfix$hive;

    @Override
    public IHive iafmyrmexfix$getHive() {
        return this.iafmyrmexfix$hive;
    }

    // The type of the hive field and getHive() depends on the Ice and Fire version, so the hive is captured here instead
    @Inject(method = "setHive", at = @At("HEAD"), remap = false)
    private void iafmyrmexfix_captureHive(@Coerce Object hive, CallbackInfo ci) {
        this.iafmyrmexfix$hive = (IHive) hive;
    }
}
