package svenhjol.charm.feature.core.custom_wood.holders;

import svenhjol.charm.feature.core.custom_wood.blocks.CustomGateBlock;
import svenhjol.charm.feature.core.custom_wood.common.CustomType;
import svenhjol.charm.feature.core.custom_wood.common.CustomWoodHolder;

import java.util.function.Supplier;

public class GateHolder {
    public final Supplier<CustomGateBlock> block;
    public final Supplier<CustomGateBlock.BlockItem> item;

    public GateHolder(CustomWoodHolder holder) {
        var id = holder.getMaterialName() + "_fence_gate";
        block = holder.ownerRegistry().block(id, key -> new CustomGateBlock(holder.getMaterial(), key));
        item = holder.ownerRegistry().item(id, properties -> new CustomGateBlock.BlockItem(block, properties));

        holder.ownerRegistry().ignite(block); // Gates can set on fire.
        holder.addItemToCreativeTab(item, CustomType.GATE);
    }
}
