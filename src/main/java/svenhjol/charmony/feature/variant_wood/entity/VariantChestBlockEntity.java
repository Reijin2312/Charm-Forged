package svenhjol.charmony.feature.variant_wood.entity;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import svenhjol.charmony.feature.variant_wood.iface.IVariantChest;
import svenhjol.charmony.feature.variant_wood.registry.CustomChest;
import svenhjol.charmony_api.iface.IVariantMaterial;

public class VariantChestBlockEntity extends ChestBlockEntity {
   @Nullable
   private IVariantMaterial material = null;

   public VariantChestBlockEntity(BlockPos pos, BlockState state) {
      this(CustomChest.blockEntity.get(), pos, state);
   }

   public VariantChestBlockEntity(BlockEntityType<?> blockEntity, BlockPos pos, BlockState state) {
      super(blockEntity, pos, state);
   }

   @Nullable
   public IVariantMaterial getMaterial() {
      return this.material == null && this.level != null ? ((IVariantChest)this.getBlockState().getBlock()).getMaterial() : this.material;
   }

   public void setMaterial(IVariantMaterial material) {
      this.material = material;
   }
}
