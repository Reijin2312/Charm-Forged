package svenhjol.charmony_api.event;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

public class TooltipItemHoverEvent extends CharmEvent<TooltipItemHoverEvent.Handler> {
   public static TooltipItemHoverEvent INSTANCE = new TooltipItemHoverEvent();

   private TooltipItemHoverEvent() {
   }

   public void invoke(ItemStack stack, List<Component> lines, TooltipFlag tooltipFlag) {
      for (TooltipItemHoverEvent.Handler handler : this.getHandlers()) {
         handler.run(stack, lines, tooltipFlag);
      }
   }

   @FunctionalInterface
   public interface Handler {
      void run(ItemStack var1, List<Component> var2, TooltipFlag var3);
   }
}
