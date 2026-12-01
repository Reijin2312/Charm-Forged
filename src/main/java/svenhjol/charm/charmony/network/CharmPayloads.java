package svenhjol.charm.charmony.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Supplier;

public final class CharmPayloads {
    private static final List<Consumer<PayloadRegistrar>> PAYLOADS = new ArrayList<>();
    private static final Map<CustomPacketPayload.Type<?>, Supplier<? extends BiConsumer<Player, ?>>> CLIENT_HANDLERS = new HashMap<>();
    private static final Map<CustomPacketPayload.Type<?>, Supplier<? extends BiConsumer<Player, ?>>> SERVER_HANDLERS = new HashMap<>();

    private CharmPayloads() {
    }

    public static <T extends CustomPacketPayload> void toServer(
        CustomPacketPayload.Type<T> type, StreamCodec<? super RegistryFriendlyByteBuf, T> codec
    ) {
        PAYLOADS.add(registrar -> registrar.playToServer(type, codec,
            (payload, context) -> receive(SERVER_HANDLERS, type, context.player(), payload)));
    }

    public static <T extends CustomPacketPayload> void toClient(
        CustomPacketPayload.Type<T> type, StreamCodec<? super RegistryFriendlyByteBuf, T> codec
    ) {
        PAYLOADS.add(registrar -> registrar.playToClient(type, codec,
            (payload, context) -> receive(CLIENT_HANDLERS, type, context.player(), payload)));
    }

    public static <T extends CustomPacketPayload> void serverHandler(
        CustomPacketPayload.Type<T> type, Supplier<BiConsumer<Player, T>> handler
    ) {
        putHandler(SERVER_HANDLERS, type, handler);
    }

    public static <T extends CustomPacketPayload> void clientHandler(
        CustomPacketPayload.Type<T> type, Supplier<BiConsumer<Player, T>> handler
    ) {
        putHandler(CLIENT_HANDLERS, type, handler);
    }

    private static <T extends CustomPacketPayload> void putHandler(
        Map<CustomPacketPayload.Type<?>, Supplier<? extends BiConsumer<Player, ?>>> handlers,
        CustomPacketPayload.Type<T> type, Supplier<BiConsumer<Player, T>> handler
    ) {
        if (handlers.putIfAbsent(type, handler) != null) {
            throw new IllegalStateException("Duplicate Charm payload handler " + type.id());
        }
    }

    @SuppressWarnings("unchecked")
    private static <T extends CustomPacketPayload> void receive(
        Map<CustomPacketPayload.Type<?>, Supplier<? extends BiConsumer<Player, ?>>> handlers,
        CustomPacketPayload.Type<T> type, Player player, T payload
    ) {
        var handler = handlers.get(type);
        if (handler == null) {
            throw new IllegalStateException("Missing Charm payload handler " + type.id());
        }
        // Each supplier is stored using the same typed payload key used for registration.
        ((BiConsumer<Player, T>) handler.get()).accept(player, payload);
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("1");
        PAYLOADS.forEach(registration -> registration.accept(registrar));
    }
}
