package svenhjol.charm.charmony.event;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;

import java.util.Optional;

@SuppressWarnings("unused")
public class LootTableModifyEvent extends CharmEvent<LootTableModifyEvent.Handler> {
    public static final LootTableModifyEvent INSTANCE = new LootTableModifyEvent();

    private LootTableModifyEvent() {}

    public void invoke(ResourceKey<LootTable> tableId, LootTable table) {
        for (var handler : getHandlers()) {
            handler.run(tableId).ifPresent(pool -> table.addPool(pool.build()));
        }
    }

    @FunctionalInterface
    public interface Handler {
        Optional<LootPool.Builder> run(ResourceKey<LootTable> tableId);
    }
}
