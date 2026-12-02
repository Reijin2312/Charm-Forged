package svenhjol.charm.charmony.common;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.ICancellableEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.level.BlockEvent;
import svenhjol.charm.charmony.event.BlockBreakEvent;

final class BlockBreakEvents {
    private static final String MODERN_EVENT = "net.neoforged.neoforge.event.level.block.BreakBlockEvent";
    private static final String LEGACY_EVENT = "net.neoforged.neoforge.event.level.BlockEvent$BreakEvent";

    private BlockBreakEvents() {}

    static void register(IEventBus bus) {
        try {
            var eventType = findEventType().asSubclass(BlockEvent.class);
            var playerGetter = MethodHandles.publicLookup()
                .findVirtual(eventType, "getPlayer", MethodType.methodType(Player.class))
                .asType(MethodType.methodType(Player.class, BlockEvent.class));
            bus.addListener(EventPriority.LOWEST, eventType, event -> onBreak(event, playerGetter));
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Could not register the NeoForge block break event", e);
        }
    }

    private static Class<?> findEventType() throws ClassNotFoundException {
        var loader = BlockEvent.class.getClassLoader();
        try {
            return Class.forName(MODERN_EVENT, false, loader);
        } catch (ClassNotFoundException e) {
            // Earlier 26.1 builds expose the same event as a nested class.
            return Class.forName(LEGACY_EVENT, false, loader);
        }
    }

    private static void onBreak(BlockEvent event, MethodHandle playerGetter) {
        Player player;
        try {
            player = (Player) playerGetter.invokeExact(event);
        } catch (Throwable e) {
            throw new IllegalStateException("Could not read the player from the NeoForge block break event", e);
        }
        if (!BlockBreakEvent.INSTANCE.invoke(player.level(), event.getPos(), event.getState(), player)) {
            ((ICancellableEvent) event).setCanceled(true);
        }
    }
}
