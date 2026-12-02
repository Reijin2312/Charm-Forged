package svenhjol.charmony_api.event;

import net.minecraft.world.InteractionResult;

public class MouseScrollEvent {
   public static final MouseScrollEvent.OnScreenEvent ON_SCREEN = new MouseScrollEvent.OnScreenEvent();
   public static final MouseScrollEvent.OffScreenEvent OFF_SCREEN = new MouseScrollEvent.OffScreenEvent();

   @FunctionalInterface
   public interface Handler {
      InteractionResult run(double var1);
   }

   public static class OffScreenEvent extends CharmEvent<MouseScrollEvent.Handler> {
      private OffScreenEvent() {
      }

      public InteractionResult invoke(double direction) {
         for (MouseScrollEvent.Handler handler : this.getHandlers()) {
            InteractionResult result = handler.run(direction);
            if (result != InteractionResult.PASS) {
               return result;
            }
         }

         return InteractionResult.PASS;
      }
   }

   public static class OnScreenEvent extends CharmEvent<MouseScrollEvent.Handler> {
      private OnScreenEvent() {
      }

      public InteractionResult invoke(double direction) {
         for (MouseScrollEvent.Handler handler : this.getHandlers()) {
            InteractionResult result = handler.run(direction);
            if (result != InteractionResult.PASS) {
               return result;
            }
         }

         return InteractionResult.PASS;
      }
   }
}
