package iafmyrmexfix.mixin;

import com.github.alexthe666.iceandfire.world.MyrmexWorldData;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import iafmyrmexfix.hive.IHive;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(MyrmexWorldData.class)
public abstract class MyrmexWorldDataMixin {
    @Shadow(remap = false) private World world;

    @Shadow(remap = false) public abstract void setWorldsForAll(World world);

    /** Hives don't know their world after loading */
    @ModifyReturnValue(method = "get", at = @At("RETURN"), remap = false)
    private static MyrmexWorldData iafmyrmexfix_setWorldOfLoadedHives(MyrmexWorldData data, World world) {
        MyrmexWorldDataMixin mixin = (MyrmexWorldDataMixin) (Object) data;
        if (mixin.world == null) mixin.setWorldsForAll(world);
        return data;
    }

    @Inject(method = "addHive", at = @At("RETURN"), remap = false)
    private static void iafmyrmexfix_removeNewJunk(CallbackInfo ci, @Local(argsOnly = true) World world) {
        iafmyrmexfix$removeJunk(MyrmexWorldData.get(world));
    }

    @Inject(method = "readFromNBT", at = @At("RETURN"))
    private void iafmyrmexfix_removeSavedJunk(CallbackInfo ci) {
        iafmyrmexfix$removeJunk((MyrmexWorldData) (Object) this);
    }

    // The package of MyrmexHive depends on the Ice and Fire version, a lambda on the typed list would reference it
    @Unique
    private static void iafmyrmexfix$removeJunk(MyrmexWorldData data) {
        ((List<?>) data.getHivelist()).removeIf(hive -> ((IHive) hive).iafmyrmexfix$isJunk());
    }
}
