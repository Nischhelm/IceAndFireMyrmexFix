package iafmyrmexfix;

import com.github.alexthe666.iceandfire.entity.*;
import net.minecraft.entity.IMerchant;
import net.minecraft.entity.passive.EntityVillager.ITradeList;
import net.minecraft.entity.passive.EntityVillager.PriceInfo;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.MathHelper;
import net.minecraft.village.MerchantRecipe;
import net.minecraft.village.MerchantRecipeList;
import net.minecraftforge.fml.common.registry.VillagerRegistry.VillagerCareer;

import javax.annotation.Nullable;
import java.util.*;

/** Trades from the config */
public class MyrmexTrades {
    private static final Map<String, ItemStack> ITEMS = new HashMap<>();

    private static List<TradeConfig.Trade> getConfig(EntityMyrmexBase myrmex) {
        if (myrmex instanceof EntityMyrmexWorker) return TradeConfig.worker;
        if (myrmex instanceof EntityMyrmexSoldier) return TradeConfig.soldier;
        if (myrmex instanceof EntityMyrmexSentinel) return TradeConfig.sentinel;
        if (myrmex instanceof EntityMyrmexRoyal) return TradeConfig.royal;
        if (myrmex instanceof EntityMyrmexQueen) return TradeConfig.queen;
        return Collections.emptyList();
    }

    /** Changes when the configured trades of this myrmex change */
    public static int getVersion(EntityMyrmexBase myrmex) {
        int version = myrmex.isJungle() ? 1 : 2;
        for (TradeConfig.Trade trade : getConfig(myrmex)) {
            if (trade.isFor(myrmex.isJungle())) version = 31 * version + trade.toString().hashCode();
        }
        return version;
    }

    /**
     * Replaces the trades of Ice and Fire with the ones from the config, trades added by other mods stay
     * @param level starting at 0
     */
    public static List<ITradeList> getTrades(EntityMyrmexBase myrmex, VillagerCareer career, int level, @Nullable List<ITradeList> original) {
        // Careers added by other mods
        if (career != myrmex.getProfessionForge().getCareer(0)) return original;
        List<ITradeList> trades = new ArrayList<>();
        for (TradeConfig.Trade trade : getConfig(myrmex)) {
            if (Math.max(trade.level, 1) != level + 1 || !trade.isFor(myrmex.isJungle())) continue;
            ItemStack buys = getItem(trade.buys, myrmex.isJungle());
            ItemStack sells = getItem(trade.sells, myrmex.isJungle());
            if (!buys.isEmpty() && !sells.isEmpty()) trades.add(new ConfiguredTrade(trade, buys, sells));
        }
        if (original != null) {
            for (ITradeList trade : original) if (!(trade instanceof EntityMyrmexBase.BasicTrade)) trades.add(trade);
        }
        return trades;
    }

    /** Offers for all levels the myrmex reached. Current offers stay the same if they still fit to a configured trade */
    public static MerchantRecipeList updateOffers(EntityMyrmexBase myrmex, VillagerCareer career, int careerLevel, MerchantRecipeList current) {
        List<MerchantRecipe> old = new ArrayList<>(current);
        MerchantRecipeList offers = new MerchantRecipeList();
        for (int level = 0; level < careerLevel; level++) {
            List<ITradeList> trades = getTrades(myrmex, career, level, career.getTrades(level));
            if (trades == null) continue;
            for (ITradeList trade : trades) {
                MerchantRecipe offer = trade instanceof ConfiguredTrade ? ((ConfiguredTrade) trade).find(old) : null;
                if (offer == null) {
                    trade.addMerchantRecipe(myrmex, offers, myrmex.getRNG());
                } else {
                    old.remove(offer);
                    offers.add(offer);
                }
            }
        }
        return offers;
    }

    private static ItemStack getItem(String name, boolean jungle) {
        String variant = jungle ? "jungle" : "desert";
        name = name.trim();
        if (name.equals("resin")) name = "iceandfire:myrmex_" + variant + "_resin";
        else if (name.startsWith("egg:")) name = "iceandfire:myrmex_" + variant + "_" + name;
        return ITEMS.computeIfAbsent(name, MyrmexTrades::parse);
    }

    private static ItemStack parse(String name) {
        String[] parts = name.split(":");
        try {
            Item item = parts.length < 2 ? null : Item.getByNameOrId(parts[0] + ":" + parts[1]);
            if (item != null) return new ItemStack(item, 1, parts.length > 2 ? Integer.parseInt(parts[2]) : 0);
        } catch (NumberFormatException ignored) {}
        Tags.LOGGER.warn("Unknown item in the trade config: {}", name);
        return ItemStack.EMPTY;
    }

    private static class ConfiguredTrade implements ITradeList {
        private final ItemStack buys;
        private final ItemStack sells;
        private final PriceInfo buysCount;
        private final PriceInfo sellsCount;

        private ConfiguredTrade(TradeConfig.Trade trade, ItemStack buys, ItemStack sells) {
            this.buys = buys;
            this.sells = sells;
            this.buysCount = getCount(buys, trade.buysMin, trade.buysMax);
            this.sellsCount = getCount(sells, trade.sellsMin, trade.sellsMax);
        }

        private static PriceInfo getCount(ItemStack stack, int min, int max) {
            min = MathHelper.clamp(min, 1, stack.getMaxStackSize());
            return new PriceInfo(min, MathHelper.clamp(max, min, stack.getMaxStackSize()));
        }

        @Override
        public void addMerchantRecipe(IMerchant merchant, MerchantRecipeList offers, Random rand) {
            offers.add(new MerchantRecipe(withCount(this.buys, this.buysCount.getPrice(rand)), withCount(this.sells, this.sellsCount.getPrice(rand))));
        }

        private static ItemStack withCount(ItemStack stack, int count) {
            stack = stack.copy();
            stack.setCount(count);
            return stack;
        }

        @Nullable
        private MerchantRecipe find(List<MerchantRecipe> offers) {
            for (MerchantRecipe offer : offers) {
                if (!offer.hasSecondItemToBuy() && fits(offer.getItemToBuy(), this.buys, this.buysCount)
                        && fits(offer.getItemToSell(), this.sells, this.sellsCount)) return offer;
            }
            return null;
        }

        private static boolean fits(ItemStack stack, ItemStack expected, PriceInfo count) {
            return ItemStack.areItemsEqual(stack, expected) && ItemStack.areItemStackTagsEqual(stack, expected)
                    && stack.getCount() >= count.getFirst() && stack.getCount() <= count.getSecond();
        }
    }
}
