package svenhjol.charmony.feature.custom_wood.registry;

import java.util.function.Supplier;
import svenhjol.charmony.block.CharmonyLeavesBlock;
import svenhjol.charmony.feature.custom_wood.CustomWoodHolder;

public class CustomLeaves {
   public final Supplier<CharmonyLeavesBlock> block;
   public final Supplier<CharmonyLeavesBlock.BlockItem> item;

   public CustomLeaves(CustomWoodHolder holder) {
      String id = holder.getMaterialName() + "_leaves";
      this.block = holder.getRegistry().block(id, () -> new CharmonyLeavesBlock(holder.getMaterial()));
      this.item = holder.getRegistry().item(id, () -> new CharmonyLeavesBlock.BlockItem(this.block));
      holder.getRegistry().ignite(this.block);
      holder.addCreativeTabItem("leaves", this.item);
   }
}
