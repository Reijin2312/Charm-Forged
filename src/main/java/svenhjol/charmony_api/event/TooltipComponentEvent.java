package svenhjol.charmony_api.event;

import java.util.Optional;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;

public class TooltipComponentEvent extends CharmEvent<TooltipComponentEvent.Handler> {
   public static TooltipComponentEvent INSTANCE = new TooltipComponentEvent();

   private TooltipComponentEvent() {
   }

   public Optional<TooltipComponent> invoke(ItemStack itemStack) {
      for (TooltipComponentEvent.Handler handler : this.getHandlers()) {
         Optional<TooltipComponent> result = handler.run(itemStack);
         if (result.isPresent()) {
            return result;
         }
      }

      return Optional.empty();
   }

   @FunctionalInterface
   public interface Handler {
      Optional<TooltipComponent> run(ItemStack var1);
   }
}
