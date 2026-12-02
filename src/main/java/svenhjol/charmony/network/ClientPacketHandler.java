package svenhjol.charmony.network;

import net.minecraft.client.Minecraft;
import svenhjol.charmony.iface.IPacketHandler;
import svenhjol.charmony.iface.IPacketRequest;

import java.util.function.Supplier;

final class ClientPacketHandler {
    private ClientPacketHandler() {
    }

    static <T extends IPacketRequest> void handle(Supplier<? extends IPacketHandler<T>> handler, T packet) {
        var player = Minecraft.getInstance().player;
        if (player != null) {
            handler.get().handle(packet, player);
        }
    }
}
