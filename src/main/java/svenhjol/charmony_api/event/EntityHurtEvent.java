package svenhjol.charmony_api.event;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;

public class EntityHurtEvent extends CharmEvent<EntityHurtEvent.Handler> {
   public static final EntityHurtEvent INSTANCE = new EntityHurtEvent();

   private EntityHurtEvent() {
   }

   public InteractionResult invoke(LivingEntity entity, DamageSource source, float damage) {
      for (EntityHurtEvent.Handler handler : this.getHandlers()) {
         InteractionResult result = handler.run(entity, source, damage);
         if (result != InteractionResult.PASS) {
            return result;
         }
      }

      return InteractionResult.PASS;
   }

   @FunctionalInterface
   public interface Handler {
      InteractionResult run(LivingEntity var1, DamageSource var2, float var3);
   }
}
