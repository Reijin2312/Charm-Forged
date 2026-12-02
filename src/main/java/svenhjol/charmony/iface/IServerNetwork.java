package svenhjol.charmony.iface;

import net.minecraft.world.entity.player.Player;

public interface IServerNetwork {
   void send(IPacketRequest var1, Player var2);
}
