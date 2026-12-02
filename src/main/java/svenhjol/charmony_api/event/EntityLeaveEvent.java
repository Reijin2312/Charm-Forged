package svenhjol.charmony_api.event;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

public class EntityLeaveEvent extends CharmEvent<EntityLeaveEvent.Handler> {
   public static final EntityLeaveEvent INSTANCE = new EntityLeaveEvent();

   private EntityLeaveEvent() {
   }

   public void invoke(Entity entity, Level level) {
      for (EntityLeaveEvent.Handler handler : this.getHandlers()) {
         handler.run(entity, level);
      }
   }

   @FunctionalInterface
   public interface Handler {
      void run(Entity var1, Level var2);
   }
}
