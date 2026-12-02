package svenhjol.charmony.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.WallSignBlock;
import net.minecraft.world.level.block.state.properties.WoodType;
import svenhjol.charmony_api.iface.IVariantMaterial;

public class CharmonyWallSignBlock extends WallSignBlock {
   public <B extends Block> CharmonyWallSignBlock(IVariantMaterial material, B drops, WoodType type) {
      super(material.blockProperties().strength(1.0F).noCollission().dropsLike(drops), type);
   }
}
