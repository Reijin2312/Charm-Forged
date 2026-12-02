package svenhjol.charmony_api.event;

import net.minecraft.world.entity.player.Player;

public class PlayerTickEvent extends CharmEvent<PlayerTickEvent.Handler> {
   public static final PlayerTickEvent INSTANCE = new PlayerTickEvent();

   private PlayerTickEvent() {
   }

   public void invoke(Player player) {
      for (PlayerTickEvent.Handler handler : this.getHandlers()) {
         handler.run(player);
      }
   }

   @FunctionalInterface
   public interface Handler {
      void run(Player var1);
   }
}
