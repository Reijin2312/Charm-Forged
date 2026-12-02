package svenhjol.charmony.block;

import java.util.function.Supplier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import svenhjol.charmony.base.CharmonyBlockItem;
import svenhjol.charmony.iface.IIgniteProvider;
import svenhjol.charmony_api.iface.IVariantMaterial;

public class CharmonyLeavesBlock extends LeavesBlock implements IIgniteProvider {
   protected final IVariantMaterial variantMaterial;

   public CharmonyLeavesBlock(IVariantMaterial material) {
      super(
         Properties.of()
            .strength(0.2F)
            .randomTicks()
            .sound(SoundType.GRASS)
            .noOcclusion()
            .isValidSpawn((state, world, pos, type) -> false)
            .isSuffocating((state, world, pos) -> false)
            .isViewBlocking((state, world, pos) -> false)
      );
      this.variantMaterial = material;
   }

   @Override
   public int igniteChance() {
      return this.variantMaterial.isFlammable() ? 30 : 0;
   }

   @Override
   public int burnChance() {
      return this.variantMaterial.isFlammable() ? 60 : 0;
   }

   public static class BlockItem extends CharmonyBlockItem {
      public <T extends Block> BlockItem(Supplier<T> block) {
         super(block, new net.minecraft.world.item.Item.Properties());
      }
   }
}
