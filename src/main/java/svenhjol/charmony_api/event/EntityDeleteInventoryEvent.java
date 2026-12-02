package svenhjol.charmony_api.event;

import net.minecraft.world.entity.LivingEntity;

public class EntityDeleteInventoryEvent extends CharmEvent<EntityDeleteInventoryEvent.Handler> {
   public static final EntityDeleteInventoryEvent INSTANCE = new EntityDeleteInventoryEvent();

   private EntityDeleteInventoryEvent() {
   }

   public void invoke(LivingEntity entity) {
      for (EntityDeleteInventoryEvent.Handler handler : this.getHandlers()) {
         handler.run(entity);
      }
   }

   @FunctionalInterface
   public interface Handler {
      void run(LivingEntity var1);
   }
}
