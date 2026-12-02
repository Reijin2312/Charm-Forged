package svenhjol.charmony_api.event;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;

public class ScreenRenderEvent extends CharmEvent<ScreenRenderEvent.Handler> {
   public static final ScreenRenderEvent INSTANCE = new ScreenRenderEvent();

   private ScreenRenderEvent() {
   }

   @FunctionalInterface
   public interface Handler {
      void run(AbstractContainerScreen<?> var1, GuiGraphics var2, int var3, int var4);
   }
}
