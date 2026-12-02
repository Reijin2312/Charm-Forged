package svenhjol.charmony_api.event;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.item.ItemStack;

public class AnvilRepairEvent extends CharmEvent<AnvilRepairEvent.Handler> {
   public static final AnvilRepairEvent INSTANCE = new AnvilRepairEvent();

   private AnvilRepairEvent() {
   }

   public boolean invoke(AnvilMenu menu, Player player, ItemStack leftStack, ItemStack rightStack) {
      for (AnvilRepairEvent.Handler handler : this.getHandlers()) {
         boolean result = handler.run(menu, player, leftStack, rightStack);
         if (result) {
            return true;
         }
      }

      return false;
   }

   @FunctionalInterface
   public interface Handler {
      boolean run(AnvilMenu var1, Player var2, ItemStack var3, ItemStack var4);
   }
}
