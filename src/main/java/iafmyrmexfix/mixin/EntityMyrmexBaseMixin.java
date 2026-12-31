package iafmyrmexfix.mixin;

import com.github.alexthe666.iceandfire.block.BlockMyrmexBiolight;
import com.github.alexthe666.iceandfire.block.BlockMyrmexCocoon;
import com.github.alexthe666.iceandfire.block.BlockMyrmexConnectedResin;
import com.github.alexthe666.iceandfire.block.BlockMyrmexResin;
import com.github.alexthe666.iceandfire.entity.EntityMyrmexBase;
import com.github.alexthe666.iceandfire.entity.EntityMyrmexQueen;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import iafmyrmexfix.MyrmexStats;
import iafmyrmexfix.ai.PathNavigateHive;
import iafmyrmexfix.hive.IHive;
import iafmyrmexfix.hive.IHiveMember;
import net.minecraft.block.Block;
import net.minecraft.block.BlockLeaves;
import net.minecraft.block.BlockMelon;
import net.minecraft.block.BlockPumpkin;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.pathfinding.PathNavigate;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityMyrmexBase.class)
public abstract class EntityMyrmexBaseMixin extends EntityAnimal implements IHiveMember {
    @Shadow(remap = false) protected int growthTicks;

    @Unique private IHive iafmyrmexfix$hive;

    private EntityMyrmexBaseMixin(World world) {
        super(world);
    }

    @Inject(method = "<init>", at = @At("RETURN"), remap = false)
    private void iafmyrmexfix_applyMultipliers(CallbackInfo ci) {
        MyrmexStats.applyMultipliers((EntityMyrmexBase) (Object) this);
    }

    @Override
    public IHive iafmyrmexfix$getHive() {
        return this.iafmyrmexfix$hive;
    }

    @Override
    public int iafmyrmexfix$getGrowthTicks() {
        return this.growthTicks;
    }

    @Inject(method = "onUpdate", at = @At("RETURN"))
    private void iafmyrmexfix_tickHive(CallbackInfo ci) {
        if (!this.world.isRemote && this.iafmyrmexfix$hive != null) this.iafmyrmexfix$hive.iafmyrmexfix$tick(this.world);
    }

    @Inject(method = "onDeath", at = @At("RETURN"))
    private void iafmyrmexfix_startSuccession(CallbackInfo ci) {
        if (!this.world.isRemote && this.dead && this.iafmyrmexfix$hive != null && (Object) this instanceof EntityMyrmexQueen)
            this.iafmyrmexfix$hive.iafmyrmexfix$onQueenDeath();
    }

    /** The queen can be dead or in unloaded chunks */
    @WrapOperation(method = "onStaffInteract", at = @At(value = "INVOKE", target = "Lcom/github/alexthe666/iceandfire/entity/EntityMyrmexQueen;hasCustomName()Z"))
    private boolean iafmyrmexfix_allowMissingQueen(EntityMyrmexQueen queen, Operation<Boolean> original) {
        return queen != null && original.call(queen);
    }

    // The type of the hive field and getHive() depends on the Ice and Fire version, so the hive is captured here instead
    @Inject(method = "setHive", at = @At("HEAD"), remap = false)
    private void iafmyrmexfix_captureHive(@Coerce Object hive, CallbackInfo ci) {
        if (this.iafmyrmexfix$hive != null && this.iafmyrmexfix$hive != hive) this.iafmyrmexfix$hive.iafmyrmexfix$removeMember(this);
        this.iafmyrmexfix$hive = (IHive) hive;
    }

    /** Queens only lay eggs while the hive doesn't have too many members */
    @Override
    public void setDead() {
        super.setDead();
        if (!this.world.isRemote && this.iafmyrmexfix$hive != null) this.iafmyrmexfix$hive.iafmyrmexfix$removeMember(this);
    }

    // Ice and Fire's own navigator ignores the size of the myrmex, so larger ones get stuck on corners
    @ModifyReturnValue(method = "createNavigator", at = @At("RETURN"))
    private PathNavigate iafmyrmexfix_useHiveNavigator(PathNavigate original, World world) {
        return new PathNavigateHive(this, world);
    }

    @ModifyReturnValue(method = "getBlockPathWeight", at = @At("RETURN"))
    private float iafmyrmexfix_preferConnectedResin(float original, BlockPos pos) {
        return this.world.getBlockState(pos.down()).getBlock() instanceof BlockMyrmexConnectedResin ? 10.0F : original;
    }

    @ModifyReturnValue(method = "isOnResin", at = @At("RETURN"), remap = false)
    private boolean iafmyrmexfix_isOnHiveBlock(boolean original) {
        if (original) return true;
        BlockPos pos = new BlockPos(this);
        while (pos.getY() > 0 && !this.world.getBlockState(pos).isFullBlock()) pos = pos.down();
        Block block = this.world.getBlockState(pos).getBlock();
        return block instanceof BlockMyrmexResin || block instanceof BlockMyrmexConnectedResin
                || block instanceof BlockMyrmexCocoon || block instanceof BlockMyrmexBiolight
                || block instanceof BlockPumpkin || block instanceof BlockMelon || block instanceof BlockLeaves;
    }
}
