package svenhjol.charmony.feature.custom_wood.registry;

import java.util.function.Supplier;
import svenhjol.charmony.block.CharmonySlabBlock;
import svenhjol.charmony.feature.custom_wood.CustomWoodHolder;

public class CustomSlab {
   public final Supplier<CharmonySlabBlock> block;
   public final Supplier<CharmonySlabBlock.BlockItem> item;

   public CustomSlab(CustomWoodHolder holder) {
      String id = holder.getMaterialName() + "_slab";
      this.block = holder.getRegistry().block(id, () -> new CharmonySlabBlock(holder.getMaterial()));
      this.item = holder.getRegistry().item(id, () -> new CharmonySlabBlock.BlockItem(this.block));
      holder.getRegistry().ignite(this.block);
      holder.addCreativeTabItem("slabs", this.item);
   }
}
