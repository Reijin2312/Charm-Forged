package svenhjol.charm.feature.woodcutters.common;

import com.google.common.collect.ImmutableSet;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import svenhjol.charm.feature.woodcutters.Woodcutters;
import svenhjol.charm.charmony.feature.RegisterHolder;

import java.util.function.Supplier;

public final class Registers extends RegisterHolder<Woodcutters> {
    public final Supplier<Block> block;
    public final Supplier<Block.BlockItem> blockItem;
    public final Supplier<MenuType<Menu>> menu;
    public final Supplier<PoiType> poiType;
    public final Supplier<SoundEvent> useSound;

    public Registers(Woodcutters feature) {
        super(feature);
        var registry = feature.registry();

        // Register enum early.

        block = registry.block(Woodcutters.BLOCK_ID,
            key -> new Block(feature, key));

        blockItem = registry.item(Woodcutters.BLOCK_ID,
            properties -> new Block.BlockItem(block, properties));

        poiType = registry.pointOfInterestType(Woodcutters.BLOCK_ID,
            () -> new PoiType(ImmutableSet.copyOf(block.get().getStateDefinition().getPossibleStates()),
                1, 1));


        menu = registry.menuType(Woodcutters.BLOCK_ID,
            () -> new MenuType<>(Menu::new, FeatureFlags.VANILLA_SET));

        useSound = registry.soundEvent("woodcutter_use");
    }
}
