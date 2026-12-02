package svenhjol.charmony.feature.variant_wood.registry;

import java.util.List;
import java.util.function.Supplier;
import net.minecraft.world.level.block.entity.BlockEntityType;
import svenhjol.charmony.feature.variant_wood.block.VariantChestBlock;
import svenhjol.charmony.feature.variant_wood.entity.VariantChestBlockEntity;
import svenhjol.charmony.iface.ICommonRegistry;
import svenhjol.charmony_api.iface.IVariantMaterial;

public class CustomChest {
   public static Supplier<BlockEntityType<VariantChestBlockEntity>> blockEntity;
   public final Supplier<VariantChestBlock> block;
   public final Supplier<VariantChestBlock.BlockItem> item;
   public final String modId;

   public CustomChest(ICommonRegistry registry, IVariantMaterial material) {
      String id = material.getSerializedName() + "_chest";
      this.modId = registry.getModId();
      this.block = registry.block(id, () -> new VariantChestBlock(material));
      this.item = registry.item(id, () -> new VariantChestBlock.BlockItem(this.block));
      registry.fuel(this.item);
      registry.blockEntityBlocks(blockEntity, List.of(this.block));
   }
}
