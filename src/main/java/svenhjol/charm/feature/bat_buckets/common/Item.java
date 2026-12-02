package svenhjol.charm.feature.bat_buckets.common;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import svenhjol.charm.charmony.common.item.CharmItem;
import svenhjol.charm.feature.bat_buckets.BatBuckets;

public class Item extends CharmItem<BatBuckets> {
    public Item(Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        return feature().handlers
            .useItemInHand(level, player, hand)
            .asItemUseResult();
    }

    @Override
    public Class<BatBuckets> typeForFeature() {
        return BatBuckets.class;
    }
}
