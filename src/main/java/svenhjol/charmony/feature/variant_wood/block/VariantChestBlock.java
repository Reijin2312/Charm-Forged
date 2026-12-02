package svenhjol.charmony.feature.variant_wood.block;

import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import svenhjol.charmony.base.CharmonyBlockItem;
import svenhjol.charmony.feature.variant_wood.entity.VariantChestBlockEntity;
import svenhjol.charmony.feature.variant_wood.iface.IVariantChest;
import svenhjol.charmony.feature.variant_wood.registry.CustomChest;
import svenhjol.charmony.iface.IFuelProvider;
import svenhjol.charmony_api.iface.IVariantMaterial;

public class VariantChestBlock extends ChestBlock implements IVariantChest {
   private final IVariantMaterial material;

   public VariantChestBlock(IVariantMaterial material) {
      super(Properties.copy(Blocks.CHEST), () -> CustomChest.blockEntity.get());
      this.material = material;
   }

   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new VariantChestBlockEntity(pos, state);
   }

   @Override
   public IVariantMaterial getMaterial() {
      return this.material;
   }

   public static class BlockItem extends CharmonyBlockItem implements IFuelProvider {
      private final IVariantMaterial material;

      public BlockItem(Supplier<VariantChestBlock> block) {
         super(block, new net.minecraft.world.item.Item.Properties());
         this.material = block.get().getMaterial();
      }

      @Override
      public int fuelTime() {
         return this.material.fuelTime();
      }
   }
}
