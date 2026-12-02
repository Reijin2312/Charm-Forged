package svenhjol.charmony.base;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;

public class CharmonyParticle extends TextureSheetParticle {
   private final SpriteSet spriteProvider;

   public CharmonyParticle(ClientLevel level, double x, double y, double z, double vx, double vy, double vz, SpriteSet spriteProvider) {
      super(level, x, y, z, vx, vy, vz);
      this.friction = 0.6F;
      this.speedUpWhenYMotionIsBlocked = false;
      this.spriteProvider = spriteProvider;
      this.quadSize *= 0.78F;
      this.hasPhysics = false;
      this.setSpriteFromAge(spriteProvider);
   }

   public ParticleRenderType getRenderType() {
      return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
   }

   public int getLightColor(float tint) {
      int i = super.getLightColor(tint);
      float f = (float)this.age / this.lifetime;
      f *= f;
      f *= f;
      int j = i & 0xFF;
      int k = i >> 16 & 0xFF;
      k += (int)(f * 15.0F * 16.0F);
      if (k > 240) {
         k = 240;
      }

      return j | k << 16;
   }

   public void tick() {
      super.tick();
      this.setSpriteFromAge(this.spriteProvider);
   }
}
