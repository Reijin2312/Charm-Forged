package svenhjol.charmony.feature.variant_wood.registry;

import java.util.List;
import java.util.function.Supplier;
import net.minecraft.world.level.block.entity.BlockEntityType;
import svenhjol.charmony.feature.variant_wood.block.VariantTrappedChestBlock;
import svenhjol.charmony.feature.variant_wood.entity.VariantTrappedChestBlockEntity;
import svenhjol.charmony.iface.ICommonRegistry;
import svenhjol.charmony_api.iface.IVariantMaterial;

public class CustomTrappedChest {
   public static Supplier<BlockEntityType<VariantTrappedChestBlockEntity>> blockEntity;
   public final Supplier<VariantTrappedChestBlock> block;
   public final Supplier<VariantTrappedChestBlock.BlockItem> item;

   public CustomTrappedChest(ICommonRegistry registry, IVariantMaterial material) {
      String id = "trapped_" + material.getSerializedName() + "_chest";
      this.block = registry.block(id, () -> new VariantTrappedChestBlock(material));
      this.item = registry.item(id, () -> new VariantTrappedChestBlock.BlockItem(this.block));
      registry.fuel(this.item);
      registry.blockEntityBlocks(blockEntity, List.of(this.block));
   }
}
