package svenhjol.charmony.feature.variant_wood.registry;

import java.util.function.Supplier;
import svenhjol.charmony.feature.variant_wood.block.VariantBookshelfBlock;
import svenhjol.charmony.iface.ICommonRegistry;
import svenhjol.charmony_api.iface.IVariantMaterial;

public class CustomBookshelf {
   public final Supplier<VariantBookshelfBlock> block;
   public final Supplier<VariantBookshelfBlock.BlockItem> item;

   public CustomBookshelf(ICommonRegistry registry, IVariantMaterial material) {
      String id = material.getSerializedName() + "_bookshelf";
      this.block = registry.block(id, () -> new VariantBookshelfBlock(material));
      this.item = registry.item(id, () -> new VariantBookshelfBlock.BlockItem(this.block));
      registry.ignite(this.block);
      registry.fuel(this.item);
   }
}
