package svenhjol.charm.feature.raid_horns.common;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.level.Level;
import svenhjol.charm.charmony.common.item.CharmItem;
import svenhjol.charm.feature.raid_horns.RaidHorns;

public class RaidHornItem extends CharmItem<RaidHorns> {
    private final static int DURABILITY = 4;

    public RaidHornItem(Properties properties) {
        super(properties.durability(DURABILITY));
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        return feature().handlers.useHorn(this, level, player, hand)
            .asItemUseResult();
    }

    @Override
    public ItemUseAnimation getUseAnimation(ItemStack stack) {
        return ItemUseAnimation.TOOT_HORN;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity livingEntity) {
        return Handlers.DURATION;
    }

    @Override
    public Class<RaidHorns> typeForFeature() {
        return RaidHorns.class;
    }
}
