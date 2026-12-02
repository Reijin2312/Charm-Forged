package svenhjol.charmony.item;

import net.minecraft.world.entity.vehicle.Boat.Type;
import net.minecraft.world.item.BoatItem;
import net.minecraft.world.item.Item.Properties;

public class CharmonyBoatItem extends BoatItem {
   public CharmonyBoatItem(boolean isChestBoat, Type type) {
      super(isChestBoat, type, new Properties().stacksTo(1));
   }
}
