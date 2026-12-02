package svenhjol.charmony.server;

import javax.annotation.Nullable;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.PacketDistributor;
import svenhjol.charmony.network.ForgePackets;
import net.minecraft.world.entity.player.Player;
import svenhjol.charmony.iface.ICommonMod;
import svenhjol.charmony.iface.IPacketRequest;
import svenhjol.charmony.iface.IServerNetwork;

public class ServerNetwork implements IServerNetwork {
   public ServerNetwork(ICommonMod mod) {
   }

   @Override
   public void send(IPacketRequest packet, @Nullable Player player) {
      if (player instanceof ServerPlayer serverPlayer) {
         ForgePackets.channel(packet).send(PacketDistributor.PLAYER.with(() -> serverPlayer), packet);
      }
   }
}
