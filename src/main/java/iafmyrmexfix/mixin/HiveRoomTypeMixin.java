package iafmyrmexfix.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import iafmyrmexfix.MyrmexConfig;
import iafmyrmexfix.hive.HiveDecoration;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;
import java.util.Random;

@Pseudo
@Mixin(targets = {
        "com.github.alexthe666.iceandfire.world.gen.WorldGenMyrmexHive$RoomType", // 1.9.1, RotN
        "com.github.alexthe666.iceandfire.structures.WorldGenMyrmexHive$RoomType" // 1.7.1, RLCraft
})
public abstract class HiveRoomTypeMixin {

    @ModifyExpressionValue(method = "random", at = @At(value = "INVOKE", target = "Ljava/util/List;get(I)Ljava/lang/Object;"), remap = false)
    private static Object iafmyrmexfix_useWeights(Object original, @Local(argsOnly = true) Random rand, @Local List<?> types) {
        int index = HiveDecoration.getWeightedIndex(rand, types.stream().mapToInt(type -> iafmyrmexfix$getWeight(((Enum<?>) type).name())).toArray());
        return index == -1 ? original : types.get(index);
    }

    @Unique
    private static int iafmyrmexfix$getWeight(String type) {
        MyrmexConfig.RoomWeights weights = MyrmexConfig.hiveGeneration.roomWeights;
        switch (type) {
            case "FOOD": return weights.food;
            case "NURSERY": return weights.nursery;
            case "EMPTY": return weights.empty;
            case "SHINY": return weights.gold;
            case "TRASH": return weights.trash;
            default: return 1;
        }
    }
}
