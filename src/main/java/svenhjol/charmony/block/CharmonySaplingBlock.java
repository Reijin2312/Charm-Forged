package svenhjol.charmony.block;

import java.util.function.Supplier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.grower.AbstractTreeGrower;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import svenhjol.charmony.base.CharmonyBlockItem;
import svenhjol.charmony_api.iface.IVariantMaterial;

public class CharmonySaplingBlock extends SaplingBlock {
   protected final IVariantMaterial variantMaterial;

   public CharmonySaplingBlock(IVariantMaterial material, AbstractTreeGrower generator) {
      super(generator, Properties.of().noCollission().randomTicks().instabreak().sound(SoundType.GRASS));
      this.variantMaterial = material;
   }

   public static class BlockItem extends CharmonyBlockItem {
      public <T extends Block> BlockItem(Supplier<T> block) {
         super(block, new net.minecraft.world.item.Item.Properties());
      }
   }
}
