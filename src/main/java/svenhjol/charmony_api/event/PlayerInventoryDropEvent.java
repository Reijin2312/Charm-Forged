package svenhjol.charmony_api.event;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;

public class PlayerInventoryDropEvent extends CharmEvent<PlayerInventoryDropEvent.Handler> {
   public static final PlayerInventoryDropEvent INSTANCE = new PlayerInventoryDropEvent();

   private PlayerInventoryDropEvent() {
   }

   public InteractionResult invoke(Player player, Inventory inventory) {
      for (PlayerInventoryDropEvent.Handler handler : this.getHandlers()) {
         InteractionResult result = handler.run(player, inventory);
         if (result == InteractionResult.SUCCESS) {
            return result;
         }
      }

      return InteractionResult.PASS;
   }

   @FunctionalInterface
   public interface Handler {
      InteractionResult run(Player var1, Inventory var2);
   }
}
