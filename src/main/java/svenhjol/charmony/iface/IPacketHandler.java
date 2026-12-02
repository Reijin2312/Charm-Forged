package svenhjol.charmony.iface;

import net.minecraft.world.entity.player.Player;

@FunctionalInterface
public interface IPacketHandler<T extends IPacketRequest> {
   void handle(T var1, Player var2);
}
