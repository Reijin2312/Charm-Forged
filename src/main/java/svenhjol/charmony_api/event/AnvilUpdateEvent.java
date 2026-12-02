package svenhjol.charmony_api.event;

import java.util.Optional;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class AnvilUpdateEvent extends CharmEvent<AnvilUpdateEvent.Handler> {
   public static final AnvilUpdateEvent INSTANCE = new AnvilUpdateEvent();

   private AnvilUpdateEvent() {
   }

   public Optional<AnvilUpdateEvent.AnvilRecipe> invoke(Player player, ItemStack input, ItemStack material, int cost) {
      for (AnvilUpdateEvent.Handler handler : this.getHandlers()) {
         Optional<AnvilUpdateEvent.AnvilRecipe> result = handler.run(player, input, material, cost);
         if (result.isPresent()) {
            return result;
         }
      }

      return Optional.empty();
   }

   public static class AnvilRecipe {
      public ItemStack output;
      public int experienceCost;
      public int materialCost;
   }

   @FunctionalInterface
   public interface Handler {
      Optional<AnvilUpdateEvent.AnvilRecipe> run(Player var1, ItemStack var2, ItemStack var3, int var4);
   }
}
