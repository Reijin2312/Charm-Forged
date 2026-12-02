package svenhjol.charm.feature.core.custom_wood.holders;

import svenhjol.charm.feature.core.custom_wood.blocks.CustomWoodenTrapdoorBlock;
import svenhjol.charm.feature.core.custom_wood.common.CustomType;
import svenhjol.charm.feature.core.custom_wood.common.CustomWoodHolder;

import java.util.function.Supplier;

public class TrapdoorHolder {
    public final Supplier<CustomWoodenTrapdoorBlock> block;
    public final Supplier<CustomWoodenTrapdoorBlock.BlockItem> item;

    public TrapdoorHolder(CustomWoodHolder holder) {
        var id = holder.getMaterialName() + "_trapdoor";
        block = holder.ownerRegistry().block(id, key -> new CustomWoodenTrapdoorBlock(holder.getMaterial(), key));
        item = holder.ownerRegistry().item(id, properties -> new CustomWoodenTrapdoorBlock.BlockItem(block, properties));

        holder.addItemToCreativeTab(item, CustomType.TRAPDOOR);
    }
}
