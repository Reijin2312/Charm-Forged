package svenhjol.charm.charmony.common.block;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.WallHangingSignBlock;
import net.minecraft.world.level.block.state.properties.WoodType;
import svenhjol.charm.charmony.iface.CustomWoodMaterial;

@SuppressWarnings("unused")
public class CharmWallHangingSignBlock extends WallHangingSignBlock {
    public <B extends Block> CharmWallHangingSignBlock(CustomWoodMaterial material, B drops, WoodType woodType, ResourceKey<Block> key) {
        super(woodType, material.blockProperties().setId(key)
            .strength(1.0f)
            .noCollision()
            .ignitedByLava()
            .overrideLootTable(drops.getLootTable()));
    }
}
