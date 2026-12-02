package svenhjol.charmony.feature.custom_wood.registry;

import java.util.function.Supplier;
import svenhjol.charmony.block.CharmonyLogBlock;
import svenhjol.charmony.feature.custom_wood.CustomWoodHolder;
import svenhjol.charmony.iface.ICommonRegistry;
import svenhjol.charmony_api.iface.IVariantWoodMaterial;

public class CustomWoodBlock {
   public final Supplier<CharmonyLogBlock> block;
   public final Supplier<CharmonyLogBlock.BlockItem> item;
   public final Supplier<CharmonyLogBlock> strippedBlock;
   public final Supplier<CharmonyLogBlock.BlockItem> strippedItem;

   public CustomWoodBlock(CustomWoodHolder holder) {
      IVariantWoodMaterial material = holder.getMaterial();
      ICommonRegistry registry = holder.getRegistry();
      String woodId = holder.getMaterialName() + "_wood";
      String strippedWoodId = "stripped_" + holder.getMaterialName() + "_wood";
      this.block = registry.block(woodId, () -> new CharmonyLogBlock(material));
      this.item = registry.item(woodId, () -> new CharmonyLogBlock.BlockItem(this.block));
      this.strippedBlock = registry.block(strippedWoodId, () -> new CharmonyLogBlock(material));
      this.strippedItem = registry.item(strippedWoodId, () -> new CharmonyLogBlock.BlockItem(this.strippedBlock));
      registry.ignite(this.block);
      registry.ignite(this.strippedBlock);
      registry.strippable(this.block, this.strippedBlock);
      holder.addCreativeTabItem("woods", this.item);
      holder.addCreativeTabItem("stripped_wood", this.strippedItem);
   }
}
