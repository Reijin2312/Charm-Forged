package svenhjol.charm.feature.core.custom_wood.blocks;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import svenhjol.charm.charmony.iface.CustomMaterial;
import svenhjol.charm.charmony.iface.FuelProvider;

import java.util.function.Supplier;

public class CustomChiseledBookshelfBlock extends net.minecraft.world.level.block.ChiseledBookShelfBlock {
    private final CustomMaterial material;

    public CustomChiseledBookshelfBlock(CustomMaterial material, ResourceKey<Block> key) {
        super(material.blockProperties().setId(key)
            .strength(1.5F)
            .sound(SoundType.CHISELED_BOOKSHELF));

        this.material = material;
    }

    public CustomMaterial getMaterial() {
        return material;
    }

    public static class BlockItem extends net.minecraft.world.item.BlockItem implements FuelProvider {
        CustomMaterial material;

        public BlockItem(Supplier<CustomChiseledBookshelfBlock> block, net.minecraft.world.item.Item.Properties properties) {
            super(block.get(), properties.useBlockDescriptionPrefix());
            this.material = block.get().getMaterial();
        }

        @Override
        public int fuelTime() {
            return material.fuelTime();
        }
    }
}
