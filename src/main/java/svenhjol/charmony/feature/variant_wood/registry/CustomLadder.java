package svenhjol.charmony.feature.variant_wood.registry;

import java.util.function.Supplier;
import svenhjol.charmony.feature.variant_wood.block.VariantLadderBlock;
import svenhjol.charmony.iface.ICommonRegistry;
import svenhjol.charmony_api.iface.IVariantMaterial;

public class CustomLadder {
   public final Supplier<VariantLadderBlock> block;
   public final Supplier<VariantLadderBlock.BlockItem> item;

   public CustomLadder(ICommonRegistry registry, IVariantMaterial material) {
      String id = material.getSerializedName() + "_ladder";
      this.block = registry.block(id, () -> new VariantLadderBlock(material));
      this.item = registry.item(id, () -> new VariantLadderBlock.BlockItem(this.block));
      registry.fuel(this.item);
   }
}
