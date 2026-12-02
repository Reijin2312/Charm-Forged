package svenhjol.charmony.feature.variant_wood.registry;

import java.util.List;
import java.util.function.Supplier;
import net.minecraft.world.level.block.entity.BlockEntityType;
import svenhjol.charmony.feature.variant_wood.block.VariantChiseledBookshelfBlock;
import svenhjol.charmony.iface.ICommonRegistry;
import svenhjol.charmony_api.iface.IVariantMaterial;

public class CustomChiseledBookshelf {
   public final Supplier<VariantChiseledBookshelfBlock> block;
   public final Supplier<VariantChiseledBookshelfBlock.BlockItem> item;

   public CustomChiseledBookshelf(ICommonRegistry registry, IVariantMaterial material) {
      String id = "chiseled_" + material.getSerializedName() + "_bookshelf";
      this.block = registry.block(id, () -> new VariantChiseledBookshelfBlock(material));
      this.item = registry.item(id, () -> new VariantChiseledBookshelfBlock.BlockItem(this.block));
      registry.fuel(this.item);
      registry.blockEntityBlocks(() -> BlockEntityType.CHISELED_BOOKSHELF, List.of(this.block));
   }
}
