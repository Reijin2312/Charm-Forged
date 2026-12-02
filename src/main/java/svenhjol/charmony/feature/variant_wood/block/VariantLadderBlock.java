package svenhjol.charmony.feature.variant_wood.block;

import java.util.function.Supplier;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import svenhjol.charmony.base.CharmonyBlockItem;
import svenhjol.charmony.iface.IFuelProvider;
import svenhjol.charmony_api.iface.IVariantMaterial;

public class VariantLadderBlock extends LadderBlock {
   private final IVariantMaterial material;

   public VariantLadderBlock(IVariantMaterial material) {
      super(Properties.copy(Blocks.LADDER));
      this.material = material;
   }

   public IVariantMaterial getMaterial() {
      return this.material;
   }

   public static class BlockItem extends CharmonyBlockItem implements IFuelProvider {
      private final IVariantMaterial material;

      public BlockItem(Supplier<VariantLadderBlock> block) {
         super(block, new net.minecraft.world.item.Item.Properties());
         this.material = block.get().getMaterial();
      }

      @Override
      public int fuelTime() {
         return this.material.fuelTime();
      }
   }
}
