package svenhjol.charmony.feature.custom_wood.registry;

import java.util.function.Supplier;
import svenhjol.charmony.block.CharmonyFenceGateBlock;
import svenhjol.charmony.feature.custom_wood.CustomWoodHolder;

public class CustomGate {
   public final Supplier<CharmonyFenceGateBlock> block;
   public final Supplier<CharmonyFenceGateBlock.BlockItem> item;

   public CustomGate(CustomWoodHolder holder) {
      String id = holder.getMaterialName() + "_fence_gate";
      this.block = holder.getRegistry().block(id, () -> new CharmonyFenceGateBlock(holder.getMaterial()));
      this.item = holder.getRegistry().item(id, () -> new CharmonyFenceGateBlock.BlockItem(this.block));
      holder.getRegistry().ignite(this.block);
      holder.addCreativeTabItem("gates", this.item);
   }
}
