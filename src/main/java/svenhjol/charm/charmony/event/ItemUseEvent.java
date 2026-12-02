package svenhjol.charm.charmony.event;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class ItemUseEvent extends CharmEvent<ItemUseEvent.Handler> {
    public static final ItemUseEvent INSTANCE = new ItemUseEvent();

    private ItemUseEvent() {}

    public InteractionResult invoke(Player player, Level level, InteractionHand hand) {
        for (var handler : getHandlers()) {
            var result = handler.run(player, level, hand);
            if (result != InteractionResult.PASS) {
                return result;
            }
        }

        return InteractionResult.PASS;
    }

    @FunctionalInterface
    public interface Handler {
        InteractionResult run(Player player, Level level, InteractionHand hand);
    }
}
