package svenhjol.charmony_api.event;

import net.minecraft.client.gui.GuiGraphics;

public class HudRenderEvent extends CharmEvent<HudRenderEvent.Handler> {
   public static final HudRenderEvent INSTANCE = new HudRenderEvent();

   private HudRenderEvent() {
   }

   @FunctionalInterface
   public interface Handler {
      void run(GuiGraphics var1, float var2);
   }
}
