package svenhjol.charm.feature.smooth_glowstone.common;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Blocks;

public class Block extends net.minecraft.world.level.block.Block {
    public Block(ResourceKey<net.minecraft.world.level.block.Block> key) {
        super(Properties.ofFullCopy(Blocks.GLOWSTONE).setId(key));
    }

    public static class BlockItem extends net.minecraft.world.item.BlockItem {
        public BlockItem(Block block, net.minecraft.world.item.Item.Properties properties) {
            super(block, properties.useBlockDescriptionPrefix());
        }
    }
}
