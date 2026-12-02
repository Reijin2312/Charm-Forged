package svenhjol.charm.feature.core.custom_wood.holders;

import svenhjol.charm.feature.core.custom_wood.blocks.CustomWoodenPressurePlateBlock;
import svenhjol.charm.feature.core.custom_wood.common.CustomType;
import svenhjol.charm.feature.core.custom_wood.common.CustomWoodHolder;

import java.util.function.Supplier;

public class PressurePlateHolder {
    public final Supplier<CustomWoodenPressurePlateBlock> block;
    public final Supplier<CustomWoodenPressurePlateBlock.BlockItem> item;

    public PressurePlateHolder(CustomWoodHolder holder) {
        var id = holder.getMaterialName() + "_pressure_plate";

        block = holder.ownerRegistry().block(id, key -> new CustomWoodenPressurePlateBlock(holder.getMaterial(), key));
        item = holder.ownerRegistry().item(id, properties -> new CustomWoodenPressurePlateBlock.BlockItem(block, properties));

        holder.addItemToCreativeTab(item, CustomType.PRESSURE_PLATE);
    }
}
