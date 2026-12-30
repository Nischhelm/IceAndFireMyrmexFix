package iafmyrmexfix;

import fermiumbooter.FermiumRegistryAPI;
import fermiumbooter.annotations.MixinConfig;
import net.minecraftforge.common.config.Config;
import net.minecraftforge.common.config.ConfigManager;
import net.minecraftforge.fml.client.event.ConfigChangedEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Config(modid = Tags.MODID)
@MixinConfig(name = Tags.MODID, classloadEarly = true)
public class MyrmexConfig {
    static {
        FermiumRegistryAPI.enqueueMixin("mixins.iafmyrmexfix.json");
    }

    @Config.Comment("Eggs dropped as items and picked up by a myrmex worker belong to the hive of the worker")
    @Config.Name("Queen Eggs Belong To Hive")
    public static boolean queenEggsBelongToHive = false;

    @Config.Comment("Eggs placed by a player near a hive they own belong to that hive")
    @Config.Name("Player Eggs Belong To Owned Hive")
    public static boolean playerEggsBelongToHive = false;

    @Config.Comment("Resin given to myrmex workers only gives XP and reputation once, instead of again after taking it back out of a cocoon")
    @Config.Name("Fix XP Dupe")
    public static boolean fixXPDupe = true;

    @Config.Comment("Size, rooms and inhabitants of newly generated hives")
    @Config.Name("Hive Generation")
    public static final HiveGeneration hiveGeneration = new HiveGeneration();

    public static class HiveGeneration {
        @Config.Comment("Hives stop growing at this number of rooms, not counting the room of the queen")
        @Config.Name("Max Rooms")
        @Config.RangeInt(min = 2, max = 200)
        public int maxRooms = 50;

        @Config.Comment("Maximum number of entrances. Each hive has at least one")
        @Config.Name("Max Entrances")
        @Config.RangeInt(min = 1, max = 20)
        public int maxEntrances = 3;

        @Config.Comment({
                "Every room has a 1 in X chance per direction to try starting a tunnel to another room",
                "Lower values make larger hives"
        })
        @Config.Name("Tunnel Rarity")
        @Config.RangeInt(min = 1)
        public int tunnelRarity = 3;

        @Config.Comment({
                "The four tunnels of the queen's room always lead somewhere",
                "For each room further away from the queen, the chance that a tunnel gets built is multiplied by this",
                "Higher values make larger hives"
        })
        @Config.Name("Tunnel Chance Multiplier")
        @Config.RangeDouble(min = 0, max = 1)
        public double tunnelChanceMultiplier = 0.5;

        @Config.Comment("How often each room type is chosen compared to the others. The first two rooms are always a food room and a nursery")
        @Config.Name("Room Weights")
        public final RoomWeights roomWeights = new RoomWeights();

        @Config.Comment("Decoration of the rooms. Rarities are a 1 in X chance per floor block, 0 turns the decoration off")
        @Config.Name("Decoration")
        public final Decoration decoration = new Decoration();

        @Config.Comment("Myrmex a hive starts with, besides the queen")
        @Config.Name("Inhabitants")
        public final Inhabitants inhabitants = new Inhabitants();
    }

    public static class RoomWeights {
        @Config.Name("Food Room")
        @Config.RangeInt(min = 0, max = 1000)
        public int food = 1;

        @Config.Name("Nursery")
        @Config.RangeInt(min = 0, max = 1000)
        public int nursery = 1;

        @Config.Name("Empty Room")
        @Config.RangeInt(min = 0, max = 1000)
        public int empty = 1;

        @Config.Name("Gold Room")
        @Config.RangeInt(min = 0, max = 1000)
        public int gold = 1;

        @Config.Name("Trash Room")
        @Config.RangeInt(min = 0, max = 1000)
        public int trash = 1;
    }

    public static class Decoration {
        @Config.Name("Food Room Cocoon Rarity")
        @Config.RangeInt(min = 0)
        public int foodCocoonRarity = 12;

        @Config.Name("Food Room Crop Rarity")
        @Config.RangeInt(min = 0)
        public int cropRarity = 12;

        @Config.Name("Food Room Mushroom Rarity")
        @Config.RangeInt(min = 0)
        public int mushroomRarity = 6;

        @Config.Name("Food Room Leaves Rarity")
        @Config.RangeInt(min = 0)
        public int leavesRarity = 13;

        @Config.Name("Food Room Skeleton Rarity")
        @Config.RangeInt(min = 0)
        public int skeletonRarity = 45;

        @Config.Name("Gold Room Gold Pile Rarity")
        @Config.RangeInt(min = 0)
        public int goldRarity = 12;

        @Config.Name("Trash Room Trash Heap Rarity")
        @Config.RangeInt(min = 0)
        public int trashHeapRarity = 24;

        @Config.Name("Trash Room Cocoon Rarity")
        @Config.RangeInt(min = 0)
        public int trashCocoonRarity = 12;

        @Config.Comment("One of these is chosen for every crop. Pattern: modid:block or modid:block:metadata")
        @Config.Name("Food Room Crops")
        public String[] crops = {"minecraft:pumpkin"};

        @Config.Comment("Same, but in jungle biomes")
        @Config.Name("Food Room Crops In Jungles")
        public String[] jungleCrops = {"minecraft:melon_block"};

        @Config.Comment("One of these is chosen for every mushroom")
        @Config.Name("Food Room Mushrooms")
        public String[] mushrooms = {"minecraft:brown_mushroom", "minecraft:red_mushroom"};

        @Config.Comment("One of these is chosen for every heap of leaves. Leave empty to use leaves that fit the biome")
        @Config.Name("Food Room Leaves")
        public String[] leaves = {};
    }

    public static class Inhabitants {
        @Config.Name("Min Workers")
        @Config.RangeInt(min = 0, max = 100)
        public int minWorkers = 4;

        @Config.Name("Max Workers")
        @Config.RangeInt(min = 0, max = 100)
        public int maxWorkers = 6;

        @Config.Name("Min Soldiers")
        @Config.RangeInt(min = 0, max = 100)
        public int minSoldiers = 2;

        @Config.Name("Max Soldiers")
        @Config.RangeInt(min = 0, max = 100)
        public int maxSoldiers = 3;

        @Config.Name("Min Sentinels")
        @Config.RangeInt(min = 0, max = 100)
        public int minSentinels = 0;

        @Config.Name("Max Sentinels")
        @Config.RangeInt(min = 0, max = 100)
        public int maxSentinels = 1;

        @Config.Comment("Number of workers that spawn together with the hive a new queen digs")
        @Config.Name("Workers Of New Queens")
        @Config.RangeInt(min = 0, max = 100)
        public int workersOfNewQueens = 3;

        @Config.Comment("Nurseries have a 1 in X chance per floor block to start with a baby, 0 for none")
        @Config.Name("Baby Rarity")
        @Config.RangeInt(min = 0)
        public int babyRarity = 4;

        @Config.Comment("How often babies in nurseries are of this type compared to the others")
        @Config.Name("Baby Worker Weight")
        @Config.RangeInt(min = 0, max = 1000)
        public int babyWorkerWeight = 1;

        @Config.Name("Baby Soldier Weight")
        @Config.RangeInt(min = 0, max = 1000)
        public int babySoldierWeight = 1;

        @Config.Name("Baby Sentinel Weight")
        @Config.RangeInt(min = 0, max = 1000)
        public int babySentinelWeight = 1;

        @Config.Name("Baby Royal Weight")
        @Config.RangeInt(min = 0, max = 1000)
        public int babyRoyalWeight = 1;
    }

    @Mod.EventBusSubscriber(modid = Tags.MODID)
    private static class EventHandler {
        @SubscribeEvent
        public static void onConfigChanged(ConfigChangedEvent.OnConfigChangedEvent event) {
            if (event.getModID().equals(Tags.MODID)) ConfigManager.sync(Tags.MODID, Config.Type.INSTANCE);
        }
    }
}
