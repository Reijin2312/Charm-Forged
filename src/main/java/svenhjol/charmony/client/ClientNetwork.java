package svenhjol.charmony.client;

import svenhjol.charmony.iface.IClientMod;
import svenhjol.charmony.iface.IClientNetwork;
import svenhjol.charmony.iface.IPacketRequest;
import svenhjol.charmony.network.ForgePackets;

public class ClientNetwork implements IClientNetwork {
   public ClientNetwork(IClientMod mod) {
   }

   @Override
   public void send(IPacketRequest packet) {
      ForgePackets.channel(packet).sendToServer(packet);
   }
}
