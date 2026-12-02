package svenhjol.charm.charmony.common.block;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.WallSignBlock;
import net.minecraft.world.level.block.state.properties.WoodType;
import svenhjol.charm.charmony.iface.CustomMaterial;

@SuppressWarnings("unused")
public class CharmWallSignBlock extends WallSignBlock {
    public <B extends Block> CharmWallSignBlock(CustomMaterial material, B drops, WoodType woodType, ResourceKey<Block> key) {
        super(woodType, material.blockProperties().setId(key)
            .strength(1.0f)
            .noCollision()
            .overrideLootTable(drops.getLootTable()));
    }
}
