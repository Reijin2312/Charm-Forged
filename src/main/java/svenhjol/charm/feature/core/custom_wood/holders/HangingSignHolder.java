package svenhjol.charm.feature.core.custom_wood.holders;

import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.BlockEntityTypes;
import svenhjol.charm.feature.core.custom_wood.blocks.CustomCeilingHangingSignBlock;
import svenhjol.charm.charmony.common.block.CharmWallHangingSignBlock;
import svenhjol.charm.feature.core.custom_wood.common.CustomType;
import svenhjol.charm.feature.core.custom_wood.common.CustomWoodHolder;
import svenhjol.charm.charmony.common.item.CharmHangingSignItem;

import java.util.List;
import java.util.function.Supplier;

public class HangingSignHolder {
    public final Supplier<CustomCeilingHangingSignBlock> hangingBlock;
    public final Supplier<CharmWallHangingSignBlock> wallBlock;
    public final Supplier<CharmHangingSignItem> item;

    public HangingSignHolder(CustomWoodHolder holder) {
        var registry = holder.ownerRegistry();
        var material = holder.getMaterial();
        var woodType = holder.woodType();

        var hangingId = holder.getMaterialName() + "_hanging_sign";
        var wallId = holder.getMaterialName() + "_wall_hanging_sign";

        hangingBlock = registry.block(hangingId, key -> new CustomCeilingHangingSignBlock(material, woodType, key));
        wallBlock = registry.wallHangingSignBlock(wallId, material, hangingBlock, woodType);
        item = registry.item(hangingId, properties -> new CharmHangingSignItem(hangingBlock.get(), wallBlock.get(), properties));

        // This is needed so we can set the correct blocks to hanging signs later on in the registration.

        // Associate with the hanging sign block entity.
        registry.blockEntityBlocks(() -> BlockEntityTypes.HANGING_SIGN, List.of(hangingBlock, wallBlock));

        holder.addItemToCreativeTab(item, CustomType.HANGING_SIGN);
    }
}
