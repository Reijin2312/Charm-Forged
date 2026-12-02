package svenhjol.charmony_api.event;

import net.minecraft.world.entity.player.Player;

public class PlayerLoginEvent extends CharmEvent<PlayerLoginEvent.Handler> {
   public static final PlayerLoginEvent INSTANCE = new PlayerLoginEvent();

   private PlayerLoginEvent() {
   }

   public void invoke(Player player) {
      for (PlayerLoginEvent.Handler handler : this.getHandlers()) {
         handler.run(player);
      }
   }

   @FunctionalInterface
   public interface Handler {
      void run(Player var1);
   }
}
