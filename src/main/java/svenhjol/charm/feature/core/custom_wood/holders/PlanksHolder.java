package svenhjol.charm.feature.core.custom_wood.holders;

import svenhjol.charm.feature.core.custom_wood.blocks.CustomPlanksBlock;
import svenhjol.charm.feature.core.custom_wood.common.CustomType;
import svenhjol.charm.feature.core.custom_wood.common.CustomWoodHolder;

import java.util.function.Supplier;

public class PlanksHolder {
    public final Supplier<CustomPlanksBlock> block;
    public final Supplier<CustomPlanksBlock.BlockItem> item;

    public PlanksHolder(CustomWoodHolder holder) {
        var id = holder.getMaterialName() + "_planks";
        block = holder.ownerRegistry().block(id, key -> new CustomPlanksBlock(holder.getMaterial(), key));
        item = holder.ownerRegistry().item(id, properties -> new CustomPlanksBlock.BlockItem(block, properties));

        holder.ownerRegistry().ignite(block); // Planks can set on fire.
        holder.addItemToCreativeTab(item, CustomType.PLANKS);
    }
}
