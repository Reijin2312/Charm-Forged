package svenhjol.charm.feature.core.custom_wood.holders;

import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.BlockEntityTypes;
import svenhjol.charm.feature.core.custom_wood.blocks.CustomChiseledBookshelfBlock;
import svenhjol.charm.feature.core.custom_wood.common.CustomType;
import svenhjol.charm.feature.core.custom_wood.common.CustomWoodHolder;

import java.util.List;
import java.util.function.Supplier;

public class ChiseledBookshelfHolder {
    public final Supplier<CustomChiseledBookshelfBlock> block;
    public final Supplier<CustomChiseledBookshelfBlock.BlockItem> item;

    public ChiseledBookshelfHolder(CustomWoodHolder holder) {
        var registry = holder.ownerRegistry();
        var material = holder.getMaterial();
        var id = "chiseled_" + holder.getMaterialName() + "_bookshelf";

        block = registry.block(id, key -> new CustomChiseledBookshelfBlock(material, key));
        item = registry.item(id, properties -> new CustomChiseledBookshelfBlock.BlockItem(block, properties));

        // Can be used as furnace fuel.
        registry.fuel(item);

        // Associate blocks with block entity dynamically.
        registry.blockEntityBlocks(() -> BlockEntityTypes.CHISELED_BOOKSHELF, List.of(block));

        // Add to creative menu.
        holder.addItemToCreativeTab(item, CustomType.CHISELED_BOOKSHELF);
    }
}
