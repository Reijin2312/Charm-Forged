package svenhjol.charm.feature.core.custom_wood.blocks;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.state.properties.WoodType;
import svenhjol.charm.charmony.iface.CustomWoodMaterial;

public class CustomStandingSignBlock extends StandingSignBlock {
    protected final CustomWoodMaterial material;

    public CustomStandingSignBlock(CustomWoodMaterial material, WoodType woodType, ResourceKey<Block> key) {
        super(woodType, material.blockProperties().setId(key).strength(1.0f).noCollision());

        this.material = material;
    }
}
