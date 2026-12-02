package svenhjol.charm.feature.core.custom_wood.blocks;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import svenhjol.charm.charmony.iface.CustomMaterial;
import svenhjol.charm.charmony.iface.IgniteProvider;

import java.util.function.Supplier;

public class CustomLogBlock extends RotatedPillarBlock implements IgniteProvider {
    protected final CustomMaterial material;

    public CustomLogBlock(CustomMaterial material, ResourceKey<Block> key) {
        super(material.blockProperties().setId(key)
            .strength(2.0F));

        this.material = material;
    }

    @Override
    public int igniteChance() {
        return material.isFlammable() ? 5 : 0;
    }

    @Override
    public int burnChance() {
        return material.isFlammable() ? 5 : 0;
    }

    public static class BlockItem extends net.minecraft.world.item.BlockItem {
        public <T extends Block> BlockItem(Supplier<T> block, net.minecraft.world.item.Item.Properties properties) {
            super(block.get(), properties.useBlockDescriptionPrefix());
        }
    }
}
