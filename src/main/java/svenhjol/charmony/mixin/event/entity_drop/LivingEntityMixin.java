package svenhjol.charmony.mixin.event.entity_drop;

import javax.annotation.Nullable;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import svenhjol.charmony_api.event.EntityKilledDropEvent;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
   @Shadow
   @Nullable
   public abstract LivingEntity getLastHurtByMob();

   @Inject(method = "dropAllDeathLoot", at = @At("TAIL"))
   private void hookDrop(DamageSource source, CallbackInfo ci) {
      int lootingLevel = 0;
      LivingEntity entity = (LivingEntity)(Object)this;
      LivingEntity mob = this.getLastHurtByMob();
      if (mob != null) {
         lootingLevel = EnchantmentHelper.getMobLooting(mob);
      }

      EntityKilledDropEvent.INSTANCE.invoke(entity, source, lootingLevel);
   }
}
