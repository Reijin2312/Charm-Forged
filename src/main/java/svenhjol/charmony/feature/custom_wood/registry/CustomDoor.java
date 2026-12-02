package svenhjol.charmony.feature.custom_wood.registry;

import java.util.function.Supplier;
import svenhjol.charmony.block.CharmonyDoorBlock;
import svenhjol.charmony.feature.custom_wood.CustomWoodHolder;

public class CustomDoor {
   public final Supplier<CharmonyDoorBlock> block;
   public final Supplier<CharmonyDoorBlock.BlockItem> item;

   public CustomDoor(CustomWoodHolder holder) {
      String id = holder.getMaterialName() + "_door";
      this.block = holder.getRegistry().block(id, () -> new CharmonyDoorBlock(holder.getMaterial()));
      this.item = holder.getRegistry().item(id, () -> new CharmonyDoorBlock.BlockItem(this.block));
      holder.addCreativeTabItem("doors", this.item);
   }
}
