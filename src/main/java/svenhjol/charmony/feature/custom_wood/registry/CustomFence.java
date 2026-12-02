package svenhjol.charmony.feature.custom_wood.registry;

import java.util.function.Supplier;
import svenhjol.charmony.block.CharmonyFenceBlock;
import svenhjol.charmony.feature.custom_wood.CustomWoodHolder;

public class CustomFence {
   public final Supplier<CharmonyFenceBlock> block;
   public final Supplier<CharmonyFenceBlock.BlockItem> item;

   public CustomFence(CustomWoodHolder holder) {
      String id = holder.getMaterialName() + "_fence";
      this.block = holder.getRegistry().block(id, () -> new CharmonyFenceBlock(holder.getMaterial()));
      this.item = holder.getRegistry().item(id, () -> new CharmonyFenceBlock.BlockItem(this.block));
      holder.getRegistry().ignite(this.block);
      holder.addCreativeTabItem("fences", this.item);
   }
}
