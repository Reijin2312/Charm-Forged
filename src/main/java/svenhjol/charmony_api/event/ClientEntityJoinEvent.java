package svenhjol.charmony_api.event;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

public class ClientEntityJoinEvent extends CharmEvent<ClientEntityJoinEvent.Handler> {
   public static final ClientEntityJoinEvent INSTANCE = new ClientEntityJoinEvent();

   private ClientEntityJoinEvent() {
   }

   public void invoke(Entity entity, Level level) {
      for (ClientEntityJoinEvent.Handler handler : this.getHandlers()) {
         handler.run(entity, level);
      }
   }

   @FunctionalInterface
   public interface Handler {
      void run(Entity var1, Level var2);
   }
}
