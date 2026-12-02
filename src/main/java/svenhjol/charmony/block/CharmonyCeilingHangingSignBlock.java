package svenhjol.charmony.block;

import net.minecraft.world.level.block.CeilingHangingSignBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.properties.WoodType;
import svenhjol.charmony_api.iface.IVariantWoodMaterial;

public class CharmonyCeilingHangingSignBlock extends CeilingHangingSignBlock {
   protected final IVariantWoodMaterial variantMaterial;

   public CharmonyCeilingHangingSignBlock(IVariantWoodMaterial material, WoodType woodType) {
      super(material.blockProperties().strength(1.0F).noCollission().sound(SoundType.HANGING_SIGN), woodType);
      this.variantMaterial = material;
   }
}
