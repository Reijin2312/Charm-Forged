package svenhjol.charm.feature.core.custom_wood.blocks;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import svenhjol.charm.charmony.iface.CustomMaterial;
import svenhjol.charm.charmony.iface.FuelProvider;
import svenhjol.charm.charmony.iface.IgniteProvider;

import java.util.function.Supplier;

public class CustomBookshelfBlock extends Block implements IgniteProvider {
    private final CustomMaterial material;

    public CustomBookshelfBlock(CustomMaterial material, ResourceKey<Block> key) {
        super(Properties.ofFullCopy(Blocks.BOOKSHELF).setId(key));
        this.material = material;
    }

    public CustomMaterial getMaterial() {
        return material;
    }

    @Override
    public int igniteChance() {
        return material.igniteChance();
    }

    @Override
    public int burnChance() {
        return material.burnChance();
    }

    public static class BlockItem extends net.minecraft.world.item.BlockItem implements FuelProvider {
        private final CustomMaterial material;

        public BlockItem(Supplier<CustomBookshelfBlock> block, net.minecraft.world.item.Item.Properties properties) {
            super(block.get(), properties.useBlockDescriptionPrefix());
            this.material = block.get().getMaterial();
        }

        @Override
        public int fuelTime() {
            return material.fuelTime();
        }
    }
}
