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

    @Mod.EventBusSubscriber(modid = Tags.MODID)
    private static class EventHandler {
        @SubscribeEvent
        public static void onConfigChanged(ConfigChangedEvent.OnConfigChangedEvent event) {
            if (event.getModID().equals(Tags.MODID)) ConfigManager.sync(Tags.MODID, Config.Type.INSTANCE);
        }
    }
}
