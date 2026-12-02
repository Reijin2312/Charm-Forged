package svenhjol.charmony.block;

import java.util.function.Supplier;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.PressurePlateBlock;
import net.minecraft.world.level.block.PressurePlateBlock.Sensitivity;
import svenhjol.charmony.base.CharmonyBlockItem;
import svenhjol.charmony_api.iface.IVariantMaterial;
import svenhjol.charmony_api.iface.IVariantWoodMaterial;

public class CharmonyPressurePlateBlock extends PressurePlateBlock {
   protected final IVariantMaterial variantMaterial;

   public CharmonyPressurePlateBlock(IVariantWoodMaterial material) {
      super(Sensitivity.EVERYTHING, material.blockProperties().strength(0.5F).noCollission(), material.getBlockSetType());
      this.variantMaterial = material;
   }

   public static class BlockItem extends CharmonyBlockItem {
      public <T extends Block> BlockItem(Supplier<T> block) {
         super(block, new Properties());
      }
   }
}
