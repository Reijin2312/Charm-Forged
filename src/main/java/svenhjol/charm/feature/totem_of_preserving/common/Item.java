package svenhjol.charm.feature.totem_of_preserving.common;

import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import svenhjol.charm.charmony.Resolve;
import svenhjol.charm.charmony.common.item.CharmItem;
import svenhjol.charm.charmony.enums.EventResult;
import svenhjol.charm.feature.glint_coloring.GlintColoring;
import svenhjol.charm.feature.totem_of_preserving.TotemOfPreserving;
import svenhjol.charm.feature.totem_of_preserving.client.Tooltip;

import java.util.function.Consumer;
import java.util.Optional;

public class Item extends CharmItem<TotemOfPreserving> {
    public Item(Properties properties) {
        super(configure(properties));
    }

    private static Properties configure(Properties properties) {
        var feature = Resolve.feature(TotemOfPreserving.class);
        properties.stacksTo(1).durability(feature.durability()).rarity(Rarity.UNCOMMON);
        if (feature.durability() > 1 && !feature.graveMode()) {
            properties.repairable(Items.ECHO_SHARD);
        }
        return properties;
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return GlintColoring.has(stack);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        var result = feature().handlers.useTotemInHand(level, player, hand);

        if (result.result() == EventResult.PASS) {
            return result.asItemUseResult();
        }

        return super.use(level, player, hand);
    }

    @Override
    public void appendHoverText(ItemStack totem, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        var data = TotemData.get(totem);

        if (!data.message().isEmpty()) {
            tooltip.accept(Component.literal(data.message()));
        }

        if (!data.items().isEmpty()) {
            var size = data.items().size();
            var str = size == 1 ? "totem_of_preserving.charm.item" : "totem_of_preserving.charm.items";
            tooltip.accept(Component.translatable(str, size));
        }

        super.appendHoverText(totem, context, display, tooltip, flag);
    }

    @Override
    public Optional<TooltipComponent> getTooltipImage(ItemStack totem) {
        var data = TotemData.get(totem);
        if (data.items().isEmpty()) {
            return Optional.empty();
        }
        NonNullList<ItemStack> items = NonNullList.create();
        items.addAll(data.items());
        return Optional.of(new Tooltip(items));
    }

    public static void setGlint(ItemStack totem) {
        GlintColoring.apply(totem, DyeColor.CYAN);
    }

    @Override
    public Class<TotemOfPreserving> typeForFeature() {
        return TotemOfPreserving.class;
    }
}
