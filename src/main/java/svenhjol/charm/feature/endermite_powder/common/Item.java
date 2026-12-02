package svenhjol.charm.feature.endermite_powder.common;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import svenhjol.charm.feature.endermite_powder.EndermitePowder;
import svenhjol.charm.charmony.common.item.CharmItem;

public class Item extends CharmItem<EndermitePowder> {
    public Item(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        return feature().handlers.useItem(this, level, player, hand)
            .asItemUseResult();
    }

    @Override
    public Class<EndermitePowder> typeForFeature() {
        return EndermitePowder.class;
    }
}
