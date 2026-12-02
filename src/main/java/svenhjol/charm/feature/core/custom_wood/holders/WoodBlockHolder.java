package svenhjol.charm.feature.core.custom_wood.holders;

import svenhjol.charm.feature.core.custom_wood.blocks.CustomLogBlock;
import svenhjol.charm.feature.core.custom_wood.common.CustomType;
import svenhjol.charm.feature.core.custom_wood.common.CustomWoodHolder;

import java.util.function.Supplier;

public class WoodBlockHolder {
    public final Supplier<CustomLogBlock> block;
    public final Supplier<CustomLogBlock.BlockItem> item;
    public final Supplier<CustomLogBlock> strippedBlock;
    public final Supplier<CustomLogBlock.BlockItem> strippedItem;

    public WoodBlockHolder(CustomWoodHolder holder) {
        var material = holder.getMaterial();
        var registry = holder.ownerRegistry();

        var woodId = holder.getMaterialName() + "_wood";
        var strippedWoodId = "stripped_" + holder.getMaterialName() + "_wood";

        block = registry.block(woodId, key -> new CustomLogBlock(material, key));
        item = registry.item(woodId, properties -> new CustomLogBlock.BlockItem(block, properties));
        strippedBlock = registry.block(strippedWoodId, key -> new CustomLogBlock(material, key));
        strippedItem = registry.item(strippedWoodId, properties -> new CustomLogBlock.BlockItem(strippedBlock, properties));

        // Wood can set on fire.
        registry.ignite(block);
        registry.ignite(strippedBlock);

        // Wood can be stripped.
        registry.strippable(block, strippedBlock);

        holder.addItemToCreativeTab(item, CustomType.WOOD);
        holder.addItemToCreativeTab(strippedItem, CustomType.STRIPPED_WOOD);
    }
}
