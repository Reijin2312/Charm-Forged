package svenhjol.charmony.feature.variant_wood.block;

import java.util.function.Supplier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import svenhjol.charmony.base.CharmonyBlockItem;
import svenhjol.charmony.iface.IFuelProvider;
import svenhjol.charmony.iface.IIgniteProvider;
import svenhjol.charmony_api.iface.IVariantMaterial;

public class VariantBookshelfBlock extends Block implements IIgniteProvider {
   private final IVariantMaterial material;

   public VariantBookshelfBlock(IVariantMaterial material) {
      super(Properties.copy(Blocks.BOOKSHELF));
      this.material = material;
   }

   public IVariantMaterial getMaterial() {
      return this.material;
   }

   @Override
   public int igniteChance() {
      return this.material.igniteChance();
   }

   @Override
   public int burnChance() {
      return this.material.burnChance();
   }

   public static class BlockItem extends CharmonyBlockItem implements IFuelProvider {
      private final IVariantMaterial material;

      public BlockItem(Supplier<VariantBookshelfBlock> block) {
         super(block, new net.minecraft.world.item.Item.Properties());
         this.material = block.get().getMaterial();
      }

      @Override
      public int fuelTime() {
         return this.material.fuelTime();
      }
   }
}
