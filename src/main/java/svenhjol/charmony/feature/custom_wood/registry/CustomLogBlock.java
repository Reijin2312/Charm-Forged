package svenhjol.charmony.feature.custom_wood.registry;

import java.util.function.Supplier;
import svenhjol.charmony.block.CharmonyLogBlock;
import svenhjol.charmony.feature.custom_wood.CustomWoodHolder;
import svenhjol.charmony.iface.ICommonRegistry;
import svenhjol.charmony_api.iface.IVariantWoodMaterial;

public class CustomLogBlock {
   public final Supplier<CharmonyLogBlock> block;
   public final Supplier<CharmonyLogBlock.BlockItem> item;
   public final Supplier<CharmonyLogBlock> strippedBlock;
   public final Supplier<CharmonyLogBlock.BlockItem> strippedItem;

   public CustomLogBlock(CustomWoodHolder holder) {
      IVariantWoodMaterial material = holder.getMaterial();
      ICommonRegistry registry = holder.getRegistry();
      String id = holder.getMaterialName() + "_log";
      String strippedId = "stripped_" + holder.getMaterialName() + "_log";
      this.block = registry.block(id, () -> new CharmonyLogBlock(material));
      this.item = registry.item(id, () -> new CharmonyLogBlock.BlockItem(this.block));
      this.strippedBlock = registry.block(strippedId, () -> new CharmonyLogBlock(material));
      this.strippedItem = registry.item(strippedId, () -> new CharmonyLogBlock.BlockItem(this.strippedBlock));
      registry.ignite(this.block);
      registry.ignite(this.strippedBlock);
      registry.strippable(this.block, this.strippedBlock);
      holder.addCreativeTabItem("logs", this.item);
      holder.addCreativeTabItem("stripped_logs", this.strippedItem);
   }
}
