package svenhjol.charmony_api.event;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

public class ClientEntityLeaveEvent extends CharmEvent<ClientEntityLeaveEvent.Handler> {
   public static final ClientEntityLeaveEvent INSTANCE = new ClientEntityLeaveEvent();

   private ClientEntityLeaveEvent() {
   }

   public void invoke(Entity entity, Level level) {
      for (ClientEntityLeaveEvent.Handler handler : this.getHandlers()) {
         handler.run(entity, level);
      }
   }

   @FunctionalInterface
   public interface Handler {
      void run(Entity var1, Level var2);
   }
}
