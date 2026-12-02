package svenhjol.charmony.block;

import java.util.function.Supplier;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.block.ButtonBlock;
import svenhjol.charmony.base.CharmonyBlockItem;
import svenhjol.charmony_api.iface.IVariantWoodMaterial;

public class CharmonyWoodButtonBlock extends ButtonBlock {
   public CharmonyWoodButtonBlock(IVariantWoodMaterial material) {
      super(material.blockProperties().strength(0.5F), material.getBlockSetType(), 30, true);
   }

   public static class BlockItem extends CharmonyBlockItem {
      public BlockItem(Supplier<CharmonyWoodButtonBlock> block) {
         super(block, new Properties());
      }
   }
}
