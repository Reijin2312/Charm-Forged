package svenhjol.charmony.helper;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;

public class ClientEffectHelper {
   public static void destroyTotem(BlockPos pos) {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.level != null && minecraft.player != null) {
         double spread = 1.5;

         for (int i = 0; i < 10; i++) {
            double px = pos.getX() + 0.5 + (Math.random() - 0.5) * spread;
            double py = pos.getY() + 0.5 + (Math.random() - 0.5) * spread;
            double pz = pos.getZ() + 0.5 + (Math.random() - 0.5) * spread;
            minecraft.level.addParticle(ParticleTypes.LARGE_SMOKE, px, py, pz, 0.0, 0.1, 0.0);
         }
      }
   }
}
