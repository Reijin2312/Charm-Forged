package svenhjol.charm.feature.core.custom_wood.blocks;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.PressurePlateBlock;
import svenhjol.charm.charmony.iface.CustomMaterial;
import svenhjol.charm.charmony.iface.CustomWoodMaterial;

import java.util.function.Supplier;

public class CustomWoodenPressurePlateBlock extends PressurePlateBlock {
    protected final CustomMaterial material;

    public CustomWoodenPressurePlateBlock(CustomWoodMaterial material, ResourceKey<Block> key) {
        super(material.blockSetType(), material.blockProperties().setId(key)
            .strength(0.5F)
            .noCollision());

        this.material = material;
    }

    public static class BlockItem extends net.minecraft.world.item.BlockItem {
        public <T extends Block> BlockItem(Supplier<T> block, net.minecraft.world.item.Item.Properties properties) {
            super(block.get(), properties.useBlockDescriptionPrefix());
        }
    }
}
