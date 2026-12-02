package svenhjol.charmony.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.WallHangingSignBlock;
import net.minecraft.world.level.block.state.properties.WoodType;
import svenhjol.charmony_api.iface.IVariantWoodMaterial;

public class CharmonyWallHangingSignBlock extends WallHangingSignBlock {
   public <B extends Block> CharmonyWallHangingSignBlock(IVariantWoodMaterial material, B drops, WoodType type) {
      super(material.blockProperties().strength(1.0F).noCollission().ignitedByLava().dropsLike(drops), type);
   }
}
