package svenhjol.charmony.feature.custom_wood.registry;

import java.util.function.Supplier;
import svenhjol.charmony.block.CharmonyPressurePlateBlock;
import svenhjol.charmony.feature.custom_wood.CustomWoodHolder;

public class CustomPressurePlate {
   public final Supplier<CharmonyPressurePlateBlock> block;
   public final Supplier<CharmonyPressurePlateBlock.BlockItem> item;

   public CustomPressurePlate(CustomWoodHolder holder) {
      String id = holder.getMaterialName() + "_pressure_plate";
      this.block = holder.getRegistry().block(id, () -> new CharmonyPressurePlateBlock(holder.getMaterial()));
      this.item = holder.getRegistry().item(id, () -> new CharmonyPressurePlateBlock.BlockItem(this.block));
      holder.addCreativeTabItem("pressure_plates", this.item);
   }
}
