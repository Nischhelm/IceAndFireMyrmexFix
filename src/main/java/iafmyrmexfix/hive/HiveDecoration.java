package iafmyrmexfix.hive;

import net.minecraft.block.Block;
import net.minecraft.block.BlockHorizontal;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.apache.logging.log4j.LogManager;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

/** Blocks and weights from the config used for generating hives */
public class HiveDecoration {
    private static final Map<String, IBlockState> STATES = new HashMap<>();

    /** One of the configured blocks, null if there are none */
    @Nullable
    public static IBlockState getRandomState(String[] names, Random rand) {
        if (names.length == 0) return null;
        IBlockState state = STATES.computeIfAbsent(names[rand.nextInt(names.length)], HiveDecoration::parse);
        if (state.getBlock() == Blocks.AIR) return null;
        return state.getPropertyKeys().contains(BlockHorizontal.FACING)
                ? state.withProperty(BlockHorizontal.FACING, EnumFacing.byHorizontalIndex(rand.nextInt(4))) : state;
    }

    private static IBlockState parse(String name) {
        String[] parts = name.trim().split(":");
        try {
            Block block = parts.length < 2 ? null : Block.getBlockFromName(parts[0] + ":" + parts[1]);
            if (block != null) return block.getStateFromMeta(parts.length > 2 ? Integer.parseInt(parts[2]) : 0);
        } catch (RuntimeException ignored) {}
        LogManager.getLogger("I&F Myrmex Fix").warn("Unknown block in the hive generation config: {}", name);
        return Blocks.AIR.getDefaultState();
    }

    public static void placeOnFloor(World world, BlockPos pos, @Nullable IBlockState state) {
        if (state != null && world.getBlockState(pos.down()).isSideSolid(world, pos.down(), EnumFacing.UP)) world.setBlockState(pos, state, 2);
    }

    /** The upper bound for a random number that has to be 0 */
    public static int getBound(int rarity) {
        return rarity == 0 ? Integer.MAX_VALUE : rarity;
    }

    public static int getRandomCount(Random rand, int min, int max) {
        return min + rand.nextInt(Math.max(max - min, 0) + 1);
    }

    /** -1 if all weights are 0 */
    public static int getWeightedIndex(Random rand, int... weights) {
        int total = 0;
        for (int weight : weights) total += weight;
        if (total == 0) return -1;
        int value = rand.nextInt(total);
        int index = 0;
        while (value >= weights[index]) value -= weights[index++];
        return index;
    }
}
