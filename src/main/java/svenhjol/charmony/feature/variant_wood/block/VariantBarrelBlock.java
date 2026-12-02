package svenhjol.charmony.feature.variant_wood.block;

import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import svenhjol.charmony.base.CharmonyBlockItem;
import svenhjol.charmony.iface.IFuelProvider;
import svenhjol.charmony_api.iface.IVariantMaterial;

public class VariantBarrelBlock extends BarrelBlock {
   private final IVariantMaterial material;

   public VariantBarrelBlock(IVariantMaterial material) {
      super(Properties.copy(Blocks.BARREL));
      this.material = material;
      this.registerDefaultState((BlockState)((BlockState)((BlockState)this.getStateDefinition().any()).setValue(FACING, Direction.NORTH)).setValue(OPEN, false));
   }

   @Nullable
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new BarrelBlockEntity(pos, state);
   }

   public IVariantMaterial getMaterial() {
      return this.material;
   }

   public static class BlockItem extends CharmonyBlockItem implements IFuelProvider {
      private final IVariantMaterial material;

      public BlockItem(Supplier<VariantBarrelBlock> block) {
         super(block, new net.minecraft.world.item.Item.Properties());
         this.material = block.get().getMaterial();
      }

      @Override
      public int fuelTime() {
         return this.material.fuelTime();
      }
   }
}
