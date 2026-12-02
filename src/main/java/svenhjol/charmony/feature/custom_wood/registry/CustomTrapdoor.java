package svenhjol.charmony.feature.custom_wood.registry;

import java.util.function.Supplier;
import svenhjol.charmony.block.CharmonyTrapdoorBlock;
import svenhjol.charmony.feature.custom_wood.CustomWoodHolder;

public class CustomTrapdoor {
   public final Supplier<CharmonyTrapdoorBlock> block;
   public final Supplier<CharmonyTrapdoorBlock.BlockItem> item;

   public CustomTrapdoor(CustomWoodHolder holder) {
      String id = holder.getMaterialName() + "_trapdoor";
      this.block = holder.getRegistry().block(id, () -> new CharmonyTrapdoorBlock(holder.getMaterial()));
      this.item = holder.getRegistry().item(id, () -> new CharmonyTrapdoorBlock.BlockItem(this.block));
      holder.addCreativeTabItem("trapdoors", this.item);
   }
}
