package svenhjol.charmony.feature.custom_wood.registry;

import java.util.function.Supplier;
import svenhjol.charmony.block.CharmonyPlanksBlock;
import svenhjol.charmony.feature.custom_wood.CustomWoodHolder;

public class CustomPlanks {
   public final Supplier<CharmonyPlanksBlock> block;
   public final Supplier<CharmonyPlanksBlock.BlockItem> item;

   public CustomPlanks(CustomWoodHolder holder) {
      String id = holder.getMaterialName() + "_planks";
      this.block = holder.getRegistry().block(id, () -> new CharmonyPlanksBlock(holder.getMaterial()));
      this.item = holder.getRegistry().item(id, () -> new CharmonyPlanksBlock.BlockItem(this.block));
      holder.getRegistry().ignite(this.block);
      holder.addCreativeTabItem("planks", this.item);
   }
}
