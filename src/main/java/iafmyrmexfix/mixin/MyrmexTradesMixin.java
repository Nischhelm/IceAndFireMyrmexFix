package iafmyrmexfix.mixin;

import com.github.alexthe666.iceandfire.entity.EntityMyrmexBase;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import iafmyrmexfix.MyrmexTrades;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.passive.EntityVillager.ITradeList;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumHand;
import net.minecraft.village.MerchantRecipeList;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.registry.VillagerRegistry.VillagerCareer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(EntityMyrmexBase.class)
public abstract class MyrmexTradesMixin extends EntityAnimal {
    @Shadow(remap = false) private MerchantRecipeList buyingList;
    @Shadow(remap = false) private int careerId;
    @Shadow(remap = false) private int careerLevel;

    /** Of the trades the current offers were made from */
    @Unique private int iafmyrmexfix$tradesVersion;

    private MyrmexTradesMixin(World world) {
        super(world);
    }

    @Shadow(remap = false) public abstract boolean isTrading();

    @Inject(method = "populateBuyingList", at = @At("HEAD"), remap = false)
    private void iafmyrmexfix_setTradesVersion(CallbackInfo ci) {
        if (this.buyingList == null) this.iafmyrmexfix$tradesVersion = MyrmexTrades.getVersion((EntityMyrmexBase) (Object) this);
    }

    @WrapOperation(method = "populateBuyingList", at = @At(value = "INVOKE", target = "Lnet/minecraftforge/fml/common/registry/VillagerRegistry$VillagerCareer;getTrades(I)Ljava/util/List;"), remap = false)
    private List<ITradeList> iafmyrmexfix_useConfiguredTrades(VillagerCareer career, int level, Operation<List<ITradeList>> original) {
        return MyrmexTrades.getTrades((EntityMyrmexBase) (Object) this, career, level, original.call(career, level));
    }

    @Inject(method = "processInteract", at = @At("HEAD"))
    private void iafmyrmexfix_updateOffers(EntityPlayer player, EnumHand hand, CallbackInfoReturnable<Boolean> cir) {
        if (this.world.isRemote || this.buyingList == null || this.careerId == 0 || this.isTrading()) return;
        EntityMyrmexBase myrmex = (EntityMyrmexBase) (Object) this;
        int version = MyrmexTrades.getVersion(myrmex);
        if (this.iafmyrmexfix$tradesVersion == version) return;
        VillagerCareer career = myrmex.getProfessionForge().getCareer(this.careerId - 1);
        this.buyingList = MyrmexTrades.updateOffers(myrmex, career, this.careerLevel, this.buyingList);
        this.iafmyrmexfix$tradesVersion = version;
    }

    /** Only exists in the RLCraft edition. Resets the offers if they contain resin of the other variant, which can be configured on purpose */
    @WrapMethod(method = "refreshIncorrectTrades", remap = false, require = 0)
    private void iafmyrmexfix_keepConfiguredTrades(Operation<Void> original) {}

    @Inject(method = "writeEntityToNBT", at = @At("RETURN"))
    private void iafmyrmexfix_writeTradesVersion(NBTTagCompound tag, CallbackInfo ci) {
        tag.setInteger("IafMyrmexFixTrades", this.iafmyrmexfix$tradesVersion);
    }

    @Inject(method = "readEntityFromNBT", at = @At("RETURN"))
    private void iafmyrmexfix_readTradesVersion(NBTTagCompound tag, CallbackInfo ci) {
        this.iafmyrmexfix$tradesVersion = tag.getInteger("IafMyrmexFixTrades");
    }
}
