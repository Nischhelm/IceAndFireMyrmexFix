package iafmyrmexfix;

import net.minecraft.client.resources.I18n;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

/** Marks items that myrmex already gave a reward for */
public class SlimyResin {
    private static final String KEY = "isAllSlimy";

    public static boolean isSlimy(ItemStack stack) {
        return stack.hasTagCompound() && stack.getTagCompound().getBoolean(KEY);
    }

    public static void makeSlimy(ItemStack stack) {
        if (!stack.hasTagCompound()) stack.setTagCompound(new NBTTagCompound());
        stack.getTagCompound().setBoolean(KEY, true);
    }

    @Mod.EventBusSubscriber(modid = Tags.MODID, value = Side.CLIENT)
    private static class TooltipHandler {
        @SubscribeEvent
        public static void onTooltip(ItemTooltipEvent event) {
            if (isSlimy(event.getItemStack())) event.getToolTip().add(I18n.format("iafmyrmexfix.tooltip.slimy"));
        }
    }
}
