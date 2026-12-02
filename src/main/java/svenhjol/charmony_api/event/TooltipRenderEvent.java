package svenhjol.charmony_api.event;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.world.item.ItemStack;

public class TooltipRenderEvent extends CharmEvent<TooltipRenderEvent.Handler> {
   public static final TooltipRenderEvent INSTANCE = new TooltipRenderEvent();

   private TooltipRenderEvent() {
   }

   public void invoke(GuiGraphics guiGraphics, List<ClientTooltipComponent> lines, int x, int y, @Nullable ItemStack stack) {
      for (TooltipRenderEvent.Handler handler : this.getHandlers()) {
         handler.run(guiGraphics, lines, x, y, stack);
      }
   }

   @FunctionalInterface
   public interface Handler {
      void run(GuiGraphics var1, List<ClientTooltipComponent> var2, int var3, int var4, @Nullable ItemStack var5);
   }
}
