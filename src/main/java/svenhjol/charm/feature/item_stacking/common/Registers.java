package svenhjol.charm.feature.item_stacking.common;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.Items;
import svenhjol.charm.feature.item_stacking.ItemStacking;
import svenhjol.charm.charmony.feature.RegisterHolder;

public final class Registers extends RegisterHolder<ItemStacking> {
    public Registers(ItemStacking feature) {
        super(feature);
        feature.registry().modifyItemComponents(event -> {
            if (!isEnabled()) return;
            event.modify(Items.ENCHANTED_BOOK, (builder, context, key) -> builder.set(DataComponents.MAX_STACK_SIZE, feature.enchantedBookStackSize()));
            event.modify(Items.POTION, (builder, context, key) -> builder.set(DataComponents.MAX_STACK_SIZE, feature.potionStackSize()));
            event.modify(Items.SPLASH_POTION, (builder, context, key) -> builder.set(DataComponents.MAX_STACK_SIZE, feature.splashPotionStackSize()));
            event.modify(Items.LINGERING_POTION, (builder, context, key) -> builder.set(DataComponents.MAX_STACK_SIZE, feature.lingeringPotionStackSize()));
            event.modify(Items.BEETROOT_SOUP, (builder, context, key) -> builder.set(DataComponents.MAX_STACK_SIZE, feature.stewStackSize()));
            event.modify(Items.MUSHROOM_STEW, (builder, context, key) -> builder.set(DataComponents.MAX_STACK_SIZE, feature.stewStackSize()));
            event.modify(Items.RABBIT_STEW, (builder, context, key) -> builder.set(DataComponents.MAX_STACK_SIZE, feature.stewStackSize()));
            event.modify(Items.SUSPICIOUS_STEW, (builder, context, key) -> builder.set(DataComponents.MAX_STACK_SIZE, feature.suspiciousStewStackSize()));
        });
    }
}
