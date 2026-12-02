package svenhjol.charm.feature.core.custom_wood.blocks;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CeilingHangingSignBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.properties.WoodType;
import svenhjol.charm.charmony.iface.CustomWoodMaterial;

public class CustomCeilingHangingSignBlock extends CeilingHangingSignBlock {
    protected final CustomWoodMaterial material;
    public CustomCeilingHangingSignBlock(CustomWoodMaterial material, WoodType woodType, ResourceKey<Block> key) {
        super(woodType, material.blockProperties().setId(key).strength(1.0F).noCollision().sound(SoundType.HANGING_SIGN));
        this.material = material;
    }
}
