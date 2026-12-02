package svenhjol.charmony.feature.custom_wood.registry;

import java.util.function.Supplier;
import svenhjol.charmony.block.CharmonyWoodButtonBlock;
import svenhjol.charmony.feature.custom_wood.CustomWoodHolder;

public class CustomButton {
   public final Supplier<CharmonyWoodButtonBlock> block;
   public final Supplier<CharmonyWoodButtonBlock.BlockItem> item;

   public CustomButton(CustomWoodHolder holder) {
      String id = holder.getMaterialName() + "_button";
      this.block = holder.getRegistry().block(id, () -> new CharmonyWoodButtonBlock(holder.getMaterial()));
      this.item = holder.getRegistry().item(id, () -> new CharmonyWoodButtonBlock.BlockItem(this.block));
      holder.addCreativeTabItem("buttons", this.item);
   }
}
