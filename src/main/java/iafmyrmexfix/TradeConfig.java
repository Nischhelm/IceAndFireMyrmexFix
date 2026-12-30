package iafmyrmexfix;

import meldexun.betterconfig.api.BetterConfig;
import meldexun.betterconfig.api.Order;
import net.minecraftforge.common.config.Config;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@BetterConfig(
        modid = Tags.MODID,
        name = Tags.MODID + "_trades",
        category = "trades",
        bigCategoryComments = false,
        lowerCaseCategories = false,
        addDefaultsToComments = false
)
public class TradeConfig {
    @Config.Comment({
            "Every trade is unlocked together with the other trades of its level",
            "Buys, Sells: modid:item or modid:item:metadata. Use resin for the resin of the own variant",
            "and egg:0 to egg:4 for the worker, soldier, royal, sentinel and queen eggs of the own variant",
            "Min, Max: The amounts are chosen randomly, once for each myrmex",
            "Desert Myrmex, Jungle Myrmex: Whether these have the trade",
            "The same goes for the trades of the other myrmex types"
    })
    @Config.Name("Worker")
    @Order(0)
    public static List<Trade> worker = list(
            new Trade(1, "minecraft:dirt", 32, 64, "resin", 1, 2),
            new Trade(1, "minecraft:sand", 32, 64, "resin", 1, 2).onlyDesert(),
            new Trade(1, "minecraft:melon", 10, 20, "resin", 1, 2).onlyJungle(),
            new Trade(2, "minecraft:deadbush", 5, 10, "resin", 1, 2).onlyDesert(),
            new Trade(2, "minecraft:leaves:3", 48, 64, "resin", 1, 1).onlyJungle(),
            new Trade(3, "minecraft:iron_ore", 10, 15, "resin", 1, 4).onlyDesert(),
            new Trade(3, "minecraft:gold_ore", 7, 10, "resin", 1, 4).onlyJungle(),
            new Trade(4, "resin", 1, 5, "minecraft:bone", 5, 15),
            new Trade(4, "minecraft:sugar", 5, 8, "resin", 1, 2)
    );

    @Config.Name("Soldier")
    @Order(1)
    public static List<Trade> soldier = list(
            new Trade(1, "resin", 1, 5, "minecraft:bone", 1, 15),
            new Trade(1, "resin", 1, 3, "minecraft:feather", 1, 3),
            new Trade(1, "resin", 1, 3, "minecraft:string", 1, 3),
            new Trade(2, "resin", 5, 7, "minecraft:gunpowder", 1, 3),
            new Trade(2, "resin", 3, 6, "minecraft:rabbit", 1, 1),
            new Trade(2, "resin", 1, 3, "minecraft:dye:2", 1, 3).onlyDesert(),
            new Trade(2, "resin", 1, 3, "minecraft:dye:3", 1, 3).onlyJungle(),
            new Trade(3, "resin", 1, 3, "minecraft:iron_nugget", 1, 3),
            new Trade(3, "resin", 3, 6, "minecraft:chicken", 1, 1),
            new Trade(4, "resin", 1, 3, "minecraft:gold_nugget", 1, 3),
            new Trade(4, "resin", 1, 3, "iceandfire:silver_nugget", 1, 3),
            new Trade(5, "iceandfire:troll_tusk", 1, 1, "resin", 5, 15)
    );

    @Config.Name("Sentinel")
    @Order(2)
    public static List<Trade> sentinel = list(
            new Trade(1, "minecraft:spider_eye", 1, 1, "resin", 1, 2),
            new Trade(1, "minecraft:redstone", 3, 4, "resin", 1, 4),
            new Trade(2, "resin", 3, 5, "minecraft:egg", 1, 1),
            new Trade(2, "resin", 3, 7, "minecraft:porkchop", 1, 1),
            new Trade(2, "resin", 3, 7, "minecraft:beef", 1, 1),
            new Trade(2, "resin", 3, 7, "minecraft:mutton", 1, 1),
            new Trade(3, "minecraft:poisonous_potato", 1, 1, "resin", 10, 20),
            new Trade(4, "minecraft:fish:3", 1, 1, "resin", 5, 10),
            new Trade(5, "resin", 20, 50, "minecraft:skull", 1, 1)
    );

    // Soldiers sell up to 3 nuggets per resin, so royals have to give less than 3 resin per ingot
    @Config.Name("Royal")
    @Order(3)
    public static List<Trade> royal = list(
            new Trade(1, "iceandfire:manuscript", 1, 1, "resin", 4, 6),
            new Trade(2, "minecraft:gold_ingot", 2, 4, "resin", 2, 4),
            new Trade(2, "iceandfire:silver_ingot", 2, 4, "resin", 2, 4),
            new Trade(3, "resin", 5, 10, "minecraft:rabbit_foot", 1, 1),
            new Trade(4, "resin", 10, 15, "minecraft:ender_pearl", 1, 1),
            new Trade(4, "resin", 5, 8, "iceandfire:wither_shard", 1, 1),
            new Trade(5, "resin", 6, 15, "minecraft:magma_cream", 1, 1),
            new Trade(5, "resin", 7, 15, "minecraft:quartz", 1, 1),
            new Trade(6, "resin", 15, 20, "minecraft:golden_carrot", 1, 1),
            new Trade(7, "resin", 20, 30, "minecraft:emerald", 1, 1)
    );

    @Config.Name("Queen")
    @Order(4)
    public static List<Trade> queen = list(
            new Trade(1, "resin", 1, 10, "egg:0", 1, 1),
            new Trade(2, "resin", 10, 20, "egg:1", 1, 1),
            new Trade(3, "resin", 20, 30, "egg:2", 1, 1),
            new Trade(4, "resin", 30, 40, "egg:3", 1, 1),
            new Trade(5, "resin", 50, 64, "egg:4", 1, 1)
    );

    private static List<Trade> list(Trade... trades) {
        return new ArrayList<>(Arrays.asList(trades));
    }

    public static class Trade {
        @Config.Name("Level")
        @Order(0)
        public int level = 1;

        @Config.Name("Buys")
        @Order(1)
        public String buys = "resin";

        @Config.Name("Buys Min")
        @Order(2)
        public int buysMin = 1;

        @Config.Name("Buys Max")
        @Order(3)
        public int buysMax = 1;

        @Config.Name("Sells")
        @Order(4)
        public String sells = "resin";

        @Config.Name("Sells Min")
        @Order(5)
        public int sellsMin = 1;

        @Config.Name("Sells Max")
        @Order(6)
        public int sellsMax = 1;

        @Config.Name("Desert Myrmex")
        @Order(7)
        public boolean desert = true;

        @Config.Name("Jungle Myrmex")
        @Order(8)
        public boolean jungle = true;

        /** For BetterConfig */
        public Trade() {}

        private Trade(int level, String buys, int buysMin, int buysMax, String sells, int sellsMin, int sellsMax) {
            this.level = level;
            this.buys = buys;
            this.buysMin = buysMin;
            this.buysMax = buysMax;
            this.sells = sells;
            this.sellsMin = sellsMin;
            this.sellsMax = sellsMax;
        }

        private Trade onlyDesert() {
            this.jungle = false;
            return this;
        }

        private Trade onlyJungle() {
            this.desert = false;
            return this;
        }

        public boolean isFor(boolean jungle) {
            return jungle ? this.jungle : this.desert;
        }

        @Override
        public String toString() {
            return this.level + ";" + this.buys + ";" + this.buysMin + ";" + this.buysMax + ";" + this.sells + ";" + this.sellsMin + ";" + this.sellsMax;
        }
    }
}
