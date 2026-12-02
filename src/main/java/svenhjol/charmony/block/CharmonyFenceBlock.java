package svenhjol.charmony.block;

import java.util.function.Supplier;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FenceBlock;
import svenhjol.charmony.base.CharmonyBlockItem;
import svenhjol.charmony.iface.IIgniteProvider;
import svenhjol.charmony_api.iface.IVariantMaterial;

public class CharmonyFenceBlock extends FenceBlock implements IIgniteProvider {
   protected final IVariantMaterial variantMaterial;

   public CharmonyFenceBlock(IVariantMaterial material) {
      super(material.blockProperties().strength(2.0F, 3.0F));
      this.variantMaterial = material;
   }

   @Override
   public int igniteChance() {
      return this.variantMaterial.isFlammable() ? 5 : 0;
   }

   @Override
   public int burnChance() {
      return this.variantMaterial.isFlammable() ? 20 : 0;
   }

   public static class BlockItem extends CharmonyBlockItem {
      public <T extends Block> BlockItem(Supplier<T> block) {
         super(block, new Properties());
      }
   }
}
