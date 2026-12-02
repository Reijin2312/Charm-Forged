package svenhjol.charm.feature.core.custom_wood.blocks;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.grower.TreeGrower;
import svenhjol.charm.charmony.iface.CustomMaterial;

import java.util.function.Supplier;

public class CustomSaplingBlock extends SaplingBlock {
    protected final CustomMaterial material;

    public CustomSaplingBlock(CustomMaterial material, TreeGrower generator, ResourceKey<Block> key) {
        super(generator, Properties.of().setId(key)
            .noCollision()
            .randomTicks()
            .instabreak()
            .sound(SoundType.GRASS));

        this.material = material;
    }

    public static class BlockItem extends net.minecraft.world.item.BlockItem {
        public <T extends Block> BlockItem(Supplier<T> block, net.minecraft.world.item.Item.Properties properties) {
            super(block.get(), properties.useBlockDescriptionPrefix());
        }
    }
}
