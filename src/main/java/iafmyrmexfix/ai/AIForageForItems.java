package iafmyrmexfix.ai;

import com.github.alexthe666.iceandfire.entity.EntityMyrmexWorker;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.util.EnumHand;

/** Picks up dropped items */
public class AIForageForItems extends AIPickup<EntityItem> {

    public AIForageForItems(EntityMyrmexWorker myrmex) {
        super(myrmex, EntityItem.class, 25);
    }

    @Override
    protected boolean canPickup(EntityItem item) {
        return !item.getItem().isEmpty() && !item.isInWater();
    }

    @Override
    protected void pickup(EntityItem item) {
        this.myrmex.onPickupItem(item);
        this.myrmex.setHeldItem(EnumHand.MAIN_HAND, item.getItem());
        item.setDead();
    }
}
