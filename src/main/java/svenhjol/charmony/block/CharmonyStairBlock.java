package svenhjol.charmony.block;

import java.util.function.Supplier;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import svenhjol.charmony.base.CharmonyBlockItem;
import svenhjol.charmony.iface.IIgniteProvider;
import svenhjol.charmony_api.iface.IVariantMaterial;

public class CharmonyStairBlock extends StairBlock implements IIgniteProvider {
   protected final IVariantMaterial variantMaterial;

   public CharmonyStairBlock(IVariantMaterial material, BlockState state) {
      super(state, material.blockProperties());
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
