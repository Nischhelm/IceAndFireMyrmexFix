package iafmyrmexfix;

import fermiumbooter.FermiumRegistryAPI;
import fermiumbooter.annotations.MixinConfig;
import meldexun.betterconfig.api.BetterConfig;
import meldexun.betterconfig.api.BetterConfigManager;
import net.minecraftforge.common.config.Config;
import net.minecraftforge.fml.client.event.ConfigChangedEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@BetterConfig(
        modid = Tags.MODID,
        bigCategoryComments = false,
        lowerCaseCategories = false
)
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
    public static HiveGeneration hiveGeneration = new HiveGeneration();

    @Config.Comment("Eggs, number of myrmex and spreading of all hives")
    @Config.Name("Hive Growth")
    public static HiveGrowth hiveGrowth = new HiveGrowth();

    @Config.Comment("Reputation of players at a hive. It starts at 0 and goes up to 100")
    @Config.Name("Reputation")
    public static Reputation reputation = new Reputation();

    @Config.Comment("Stats and attacks of each myrmex type. Stats only change for newly spawned myrmex")
    @Config.Name("Fighting")
    public static Fighting fighting = new Fighting();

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
        public RoomWeights roomWeights = new RoomWeights();

        @Config.Comment("Decoration of the rooms. Rarities are a 1 in X chance per floor block, 0 turns the decoration off")
        @Config.Name("Decoration")
        public Decoration decoration = new Decoration();

        @Config.Comment("Myrmex a hive starts with, besides the queen")
        @Config.Name("Inhabitants")
        public Inhabitants inhabitants = new Inhabitants();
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

    public static class HiveGrowth {
        @Config.Comment("Queens stop laying eggs at this number of myrmex per room, or when the hive reaches the colony size in the config of Ice and Fire")
        @Config.Name("Myrmex Per Room")
        @Config.RangeInt(min = 0, max = 1000)
        public int myrmexPerRoom = 9;

        @Config.Comment("Royals only mate at this distance in blocks to the edge of any hive, the new queen then digs a hive there")
        @Config.Name("Min Distance Of New Hives")
        @Config.RangeInt(min = 0, max = 1000)
        public int minDistance = 100;

        @Config.Comment("When a queen dies, a royal inside the hive becomes the new queen. If there is none, the youngest egg or larva does")
        @Config.Name("Replace Dead Queens")
        public boolean replaceDeadQueens = true;

        @Config.Comment("Chance for workers coming out of the hive to extend the resin of the entrance or to carry away sand and dirt lying on it. 0 to never do it")
        @Config.Name("Entrance Building Chance")
        @Config.RangeDouble(min = 0, max = 1)
        public double entranceBuildingChance = 0.2;

        @Config.Comment("Chance that the original resin block stays in place, so the entrance gets larger")
        @Config.Name("Entrance Duplication Chance")
        @Config.RangeDouble(min = 0, max = 1)
        public double entranceDuplicationChance = 0.15;

        @Config.Comment("Workers don't place resin further away from the center of the entrance than this")
        @Config.Name("Max Entrance Radius")
        @Config.RangeInt(min = 0, max = 32)
        public int maxEntranceRadius = 16;

        @Config.Comment("How often queens lay eggs of each type compared to the others. Hives that aren't allowed to reproduce never get royals")
        @Config.Name("Egg Weights")
        public EggWeights eggWeights = new EggWeights();
    }

    public static class EggWeights {
        @Config.Name("Worker")
        @Config.RangeInt(min = 0, max = 1000)
        public int worker = 50;

        @Config.Name("Soldier")
        @Config.RangeInt(min = 0, max = 1000)
        public int soldier = 25;

        @Config.Name("Sentinel")
        @Config.RangeInt(min = 0, max = 1000)
        public int sentinel = 15;

        @Config.Name("Royal")
        @Config.RangeInt(min = 0, max = 1000)
        public int royal = 10;
    }

    public static class Reputation {
        @Config.Comment("Myrmex attack players with less reputation, 0 to never attack because of reputation")
        @Config.Name("Needed For Peace")
        @Config.RangeInt(min = 0, max = 101)
        public int peace = 25;

        @Config.Comment("0 to always allow trading, 101 to never allow it")
        @Config.Name("Needed For Trading")
        @Config.RangeInt(min = 0, max = 101)
        public int trading = 50;

        @Config.Comment("Needed to use a myrmex staff on the hive. 0 to always allow it, 101 to never allow it")
        @Config.Name("Needed For Commanding")
        @Config.RangeInt(min = 0, max = 101)
        public int commanding = 75;

        @Config.Name("Gain Per Trade")
        @Config.RangeInt(min = 0, max = 100)
        public int trade = 2;

        @Config.Comment("Additional gain when a trade unlocks new ones")
        @Config.Name("Gain Per Unlocked Trades")
        @Config.RangeInt(min = 0, max = 100)
        public int unlockedTrades = 1;

        @Config.Comment("For throwing resin to a worker. Does nothing in the RotN edition, which has its own config for it")
        @Config.Name("Gain Per Resin")
        @Config.RangeInt(min = 0, max = 100)
        public int resin = 5;

        @Config.Comment("For attacking a myrmex. Multiplied by 0 for workers, 1 for soldiers, 2 for sentinels and royals, 3 for queens")
        @Config.Name("Loss Per Attack")
        @Config.RangeInt(min = 0, max = 100)
        public int attack = 5;

        @Config.Name("Loss Per Kill")
        @Config.RangeInt(min = 0, max = 100)
        public int kill = 15;
    }

    public static class Fighting {
        @Config.Comment("20 health, 4 armor, 3 damage")
        @Config.Name("Worker")
        public Caste worker = new Caste(2, 60, 2);

        @Config.Comment("40 health, 6 armor, 6 damage")
        @Config.Name("Soldier")
        public Caste soldier = new Caste(2, 200, 3);

        @Config.Comment("60 health, 12 armor, 9 damage. Stings twice per attack, its other attacks deal a half or less of the damage")
        @Config.Name("Sentinel")
        public Caste sentinel = new Caste(1, 100, 4);

        @Config.Comment("50 health, 9 armor, 6 damage")
        @Config.Name("Royal")
        public Caste royal = new Caste(2, 70, 2);

        @Config.Comment("120 health, 15 armor, 10 damage")
        @Config.Name("Queen")
        public Caste queen = new Caste(2, 200, 3);
    }

    public static class Caste {
        @Config.Name("Health Multiplier")
        @Config.RangeDouble(min = 0.05, max = 100)
        public double healthMultiplier = 1;

        @Config.Name("Armor Multiplier")
        @Config.RangeDouble(min = 0, max = 100)
        public double armorMultiplier = 1;

        @Config.Comment("Applies to all attacks, on top of the base attack strength in the config of Ice and Fire if it has one")
        @Config.Name("Damage Multiplier")
        @Config.RangeDouble(min = 0, max = 100)
        public double damageMultiplier = 1;

        @Config.Comment("Damage of the sting compared to a normal attack")
        @Config.Name("Sting Damage Multiplier")
        @Config.RangeDouble(min = 0, max = 100)
        public double stingMultiplier;

        @Config.Comment("Duration of the poison from the sting in ticks, 0 for no poison")
        @Config.Name("Sting Poison Duration")
        @Config.RangeInt(min = 0)
        public int poisonDuration;

        @Config.Name("Sting Poison Level")
        @Config.RangeInt(min = 1, max = 128)
        public int poisonLevel;

        /** For BetterConfig */
        public Caste() {}

        private Caste(double stingMultiplier, int poisonDuration, int poisonLevel) {
            this.stingMultiplier = stingMultiplier;
            this.poisonDuration = poisonDuration;
            this.poisonLevel = poisonLevel;
        }    }

    @Mod.EventBusSubscriber(modid = Tags.MODID)
    private static class EventHandler {
        @SubscribeEvent
        public static void onConfigChanged(ConfigChangedEvent.OnConfigChangedEvent event) {
            if (event.getModID().equals(Tags.MODID)) BetterConfigManager.sync(Tags.MODID);
        }
    }
}
