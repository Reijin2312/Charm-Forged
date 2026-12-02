package svenhjol.charmony.helper;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class TotemHelper {
   public static boolean destroy(Player player, ItemStack totem) {
      if (player.getAbilities().instabuild) {
         return false;
      } else {
         totem.shrink(1);
         if (!player.level().isClientSide) {
            player.level().playSound(null, player.blockPosition(), SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 0.8F, 1.0F);
         }

         return true;
      }
   }
}
