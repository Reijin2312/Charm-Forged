package svenhjol.charmony.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;
import svenhjol.charmony.enums.PacketDirection;
import svenhjol.charmony.iface.IPacketHandler;
import svenhjol.charmony.iface.IPacketRequest;

import java.lang.reflect.Constructor;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;

public final class ForgePackets {
    private static final String VERSION = "1";
    private static final Map<ResourceLocation, SimpleChannel> CHANNELS = new HashMap<>();

    private ForgePackets() {
    }

    public static <T extends IPacketRequest> void register(T prototype, Supplier<? extends IPacketHandler<T>> handler) {
        var id = prototype.id();
        if (CHANNELS.containsKey(id)) {
            throw new IllegalStateException("Duplicate Charmony packet " + id);
        }

        @SuppressWarnings("unchecked")
        Class<T> messageType = (Class<T>) prototype.getClass();
        Constructor<T> constructor;
        try {
            constructor = messageType.getDeclaredConstructor();
            constructor.setAccessible(true);
        } catch (ReflectiveOperationException exception) {
            throw new IllegalArgumentException("Packet requires a no-argument constructor: " + id, exception);
        }

        var channel = NetworkRegistry.newSimpleChannel(id, () -> VERSION, VERSION::equals, VERSION::equals);
        var direction = prototype.direction() == PacketDirection.CLIENT_TO_SERVER
            ? NetworkDirection.PLAY_TO_SERVER : NetworkDirection.PLAY_TO_CLIENT;
        channel.registerMessage(0, messageType, IPacketRequest::encode, buffer -> decode(constructor, buffer), (packet, contextSupplier) -> {
            var context = contextSupplier.get();
            context.enqueueWork(() -> {
                if (direction == NetworkDirection.PLAY_TO_SERVER) {
                    var player = context.getSender();
                    if (player != null) {
                        handler.get().handle(packet, player);
                    }
                } else {
                    DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientPacketHandler.handle(handler, packet));
                }
            });
            context.setPacketHandled(true);
        }, Optional.of(direction));
        CHANNELS.put(id, channel);
    }

    private static <T extends IPacketRequest> T decode(Constructor<T> constructor, FriendlyByteBuf buffer) {
        try {
            var packet = constructor.newInstance();
            packet.decode(buffer);
            return packet;
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Could not construct packet " + constructor.getDeclaringClass().getName(), exception);
        }
    }

    public static SimpleChannel channel(IPacketRequest packet) {
        var channel = CHANNELS.get(packet.id());
        if (channel == null) {
            throw new IllegalStateException("Unregistered Charmony packet " + packet.id());
        }
        return channel;
    }
}
