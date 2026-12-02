package svenhjol.charmony_api.event;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;

public class EntityKilledDropEvent extends CharmEvent<EntityKilledDropEvent.Handler> {
   public static final EntityKilledDropEvent INSTANCE = new EntityKilledDropEvent();

   private EntityKilledDropEvent() {
   }

   public InteractionResult invoke(LivingEntity entity, DamageSource source, int lootingLevel) {
      for (EntityKilledDropEvent.Handler handler : this.getHandlers()) {
         InteractionResult result = handler.run(entity, source, lootingLevel);
         if (result != InteractionResult.PASS) {
            return result;
         }
      }

      return InteractionResult.PASS;
   }

   @FunctionalInterface
   public interface Handler {
      InteractionResult run(LivingEntity var1, DamageSource var2, int var3);
   }
}
