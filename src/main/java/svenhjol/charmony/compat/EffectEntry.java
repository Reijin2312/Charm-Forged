package svenhjol.charmony.compat;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;

public record EffectEntry(MobEffect effect, int duration) {
   public MobEffectInstance createEffectInstance() {
      return new MobEffectInstance(this.effect, this.duration);
   }
}
