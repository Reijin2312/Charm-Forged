package svenhjol.charmony.feature.variant_wood.block;

import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.stats.Stat;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import svenhjol.charmony.base.CharmonyBlockItem;
import svenhjol.charmony.feature.variant_wood.entity.VariantTrappedChestBlockEntity;
import svenhjol.charmony.feature.variant_wood.iface.IVariantChest;
import svenhjol.charmony.feature.variant_wood.registry.CustomTrappedChest;
import svenhjol.charmony.iface.IFuelProvider;
import svenhjol.charmony_api.iface.IVariantMaterial;

public class VariantTrappedChestBlock extends ChestBlock implements IVariantChest {
   private final IVariantMaterial material;

   public VariantTrappedChestBlock(IVariantMaterial material) {
      super(Properties.copy(Blocks.TRAPPED_CHEST), () -> CustomTrappedChest.blockEntity.get());
      this.material = material;
   }

   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new VariantTrappedChestBlockEntity(pos, state);
   }

   @Override
   public IVariantMaterial getMaterial() {
      return this.material;
   }

   protected Stat<ResourceLocation> getOpenChestStat() {
      return Stats.CUSTOM.get(Stats.TRIGGER_TRAPPED_CHEST);
   }

   public boolean isSignalSource(BlockState blockState) {
      return true;
   }

   public int getSignal(BlockState blockState, BlockGetter blockGetter, BlockPos blockPos, Direction direction) {
      return Mth.clamp(VariantTrappedChestBlockEntity.getOpenCount(blockGetter, blockPos), 0, 15);
   }

   public int getDirectSignal(BlockState blockState, BlockGetter blockGetter, BlockPos blockPos, Direction direction) {
      return direction == Direction.UP ? blockState.getSignal(blockGetter, blockPos, direction) : 0;
   }

   public static class BlockItem extends CharmonyBlockItem implements IFuelProvider {
      private final IVariantMaterial material;

      public BlockItem(Supplier<VariantTrappedChestBlock> block) {
         super(block, new net.minecraft.world.item.Item.Properties());
         this.material = block.get().getMaterial();
      }

      @Override
      public int fuelTime() {
         return this.material.fuelTime();
      }
   }
}
