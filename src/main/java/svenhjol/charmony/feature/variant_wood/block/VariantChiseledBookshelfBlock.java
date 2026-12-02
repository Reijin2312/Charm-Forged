package svenhjol.charmony.feature.variant_wood.block;

import java.util.function.Supplier;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.block.ChiseledBookShelfBlock;
import net.minecraft.world.level.block.SoundType;
import svenhjol.charmony.base.CharmonyBlockItem;
import svenhjol.charmony.iface.IFuelProvider;
import svenhjol.charmony_api.iface.IVariantMaterial;

public class VariantChiseledBookshelfBlock extends ChiseledBookShelfBlock {
   private final IVariantMaterial material;

   public VariantChiseledBookshelfBlock(IVariantMaterial material) {
      super(material.blockProperties().strength(1.5F).sound(SoundType.CHISELED_BOOKSHELF));
      this.material = material;
   }

   public IVariantMaterial getMaterial() {
      return this.material;
   }

   public static class BlockItem extends CharmonyBlockItem implements IFuelProvider {
      IVariantMaterial material;

      public BlockItem(Supplier<VariantChiseledBookshelfBlock> block) {
         super(block, new Properties());
         this.material = block.get().getMaterial();
      }

      @Override
      public int fuelTime() {
         return this.material.fuelTime();
      }
   }
}
