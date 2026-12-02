package svenhjol.charm.feature.core.custom_wood.blocks;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.TrapDoorBlock;
import svenhjol.charm.charmony.iface.CustomMaterial;
import svenhjol.charm.charmony.iface.CustomWoodMaterial;
import svenhjol.charm.charmony.iface.IgniteProvider;

import java.util.function.Supplier;

public class CustomWoodenTrapdoorBlock extends TrapDoorBlock implements IgniteProvider {
    protected final CustomMaterial material;

    public CustomWoodenTrapdoorBlock(CustomWoodMaterial material, ResourceKey<Block> key) {
        super(material.blockSetType(), material.blockProperties().setId(key)
            .noOcclusion()
            .strength(3.0F)
            .isValidSpawn((state, world, pos, type) -> false));

        this.material = material;
    }

    @Override
    public int igniteChance() {
        return material.isFlammable() ? 5 : 0;
    }

    @Override
    public int burnChance() {
        return material.isFlammable() ? 20 : 0;
    }

    public static class BlockItem extends net.minecraft.world.item.BlockItem {
        public <T extends Block> BlockItem(Supplier<T> block, net.minecraft.world.item.Item.Properties properties) {
            super(block.get(), properties.useBlockDescriptionPrefix());
        }
    }
}
