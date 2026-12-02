package svenhjol.charm.feature.core.custom_wood.blocks;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.DoorBlock;
import svenhjol.charm.charmony.iface.CustomWoodMaterial;

import java.util.function.Supplier;

public class CustomWoodenDoorBlock extends DoorBlock {
    public CustomWoodenDoorBlock(CustomWoodMaterial material, ResourceKey<Block> key) {
        super(material.blockSetType(), material.blockProperties().setId(key)
            .strength(3.0F)
            .noOcclusion());
    }

    public static class BlockItem extends net.minecraft.world.item.BlockItem {
        public BlockItem(Supplier<CustomWoodenDoorBlock> block, net.minecraft.world.item.Item.Properties properties) {
            super(block.get(), properties.useBlockDescriptionPrefix());
        }
    }
}
