package svenhjol.charm.feature.core.custom_wood.holders;

import svenhjol.charm.feature.core.custom_wood.blocks.CustomBookshelfBlock;
import svenhjol.charm.feature.core.custom_wood.common.CustomType;
import svenhjol.charm.feature.core.custom_wood.common.CustomWoodHolder;

import java.util.function.Supplier;

public class BookshelfHolder {
    public final Supplier<CustomBookshelfBlock> block;
    public final Supplier<CustomBookshelfBlock.BlockItem> item;

    public BookshelfHolder(CustomWoodHolder holder) {
        var registry = holder.ownerRegistry();
        var material = holder.getMaterial();
        var id = holder.getMaterialName() + "_bookshelf";

        block = registry.block(id, key -> new CustomBookshelfBlock(material, key));
        item = registry.item(id, properties -> new CustomBookshelfBlock.BlockItem(block, properties));

        // Bookshelves can set on fire.
        registry.ignite(block);

        // Bookshelves can be used as furnace fuel.
        registry.fuel(item);

        // Add to creative menu.
        holder.addItemToCreativeTab(item, CustomType.BOOKSHELF);
    }
}
