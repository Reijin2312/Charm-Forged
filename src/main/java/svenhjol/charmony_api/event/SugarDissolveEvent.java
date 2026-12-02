package svenhjol.charmony_api.event;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import svenhjol.charmony_api.enums.EventResult;

public class SugarDissolveEvent extends CharmEvent<SugarDissolveEvent.Handler> {
   public static final SugarDissolveEvent INSTANCE = new SugarDissolveEvent();

   private SugarDissolveEvent() {
   }

   public EventResult invoke(Level level, BlockPos pos) {
      for (SugarDissolveEvent.Handler handler : this.getHandlers()) {
         EventResult result = handler.run(level, pos);
         if (result == EventResult.CANCEL) {
            return result;
         }
      }

      return EventResult.PASS;
   }

   @FunctionalInterface
   public interface Handler {
      EventResult run(Level var1, BlockPos var2);
   }
}
