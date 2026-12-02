package svenhjol.charmony.block;

import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.state.properties.WoodType;
import svenhjol.charmony_api.iface.IVariantWoodMaterial;

public class CharmonyStandingSignBlock extends StandingSignBlock {
   protected final IVariantWoodMaterial variantMaterial;

   public CharmonyStandingSignBlock(IVariantWoodMaterial material, WoodType type) {
      super(material.blockProperties().strength(1.0F).noCollission(), type);
      this.variantMaterial = material;
   }
}
