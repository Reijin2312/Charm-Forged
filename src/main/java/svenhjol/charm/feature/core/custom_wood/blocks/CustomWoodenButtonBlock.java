package svenhjol.charm.feature.core.custom_wood.blocks;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.ButtonBlock;
import svenhjol.charm.charmony.iface.CustomWoodMaterial;

import java.util.function.Supplier;

public class CustomWoodenButtonBlock extends ButtonBlock {
    public CustomWoodenButtonBlock(CustomWoodMaterial material, ResourceKey<Block> key) {
        super(material.blockSetType(),
            30,
            material.blockProperties().setId(key)
                .strength(0.5F));
    }

    public static class BlockItem extends net.minecraft.world.item.BlockItem {
        public BlockItem(Supplier<CustomWoodenButtonBlock> block, net.minecraft.world.item.Item.Properties properties) {
            super(block.get(), properties.useBlockDescriptionPrefix());
        }
    }
}
