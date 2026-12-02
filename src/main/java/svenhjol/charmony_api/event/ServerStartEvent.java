package svenhjol.charmony_api.event;

import net.minecraft.server.MinecraftServer;

public class ServerStartEvent extends CharmEvent<ServerStartEvent.Handler> {
   public static final ServerStartEvent INSTANCE = new ServerStartEvent();

   public void invoke(MinecraftServer server) {
      for (ServerStartEvent.Handler handler : INSTANCE.getHandlers()) {
         handler.run(server);
      }
   }

   @FunctionalInterface
   public interface Handler {
      void run(MinecraftServer var1);
   }
}
