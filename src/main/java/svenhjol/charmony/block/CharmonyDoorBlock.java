package svenhjol.charmony.block;

import java.util.function.Supplier;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.block.DoorBlock;
import svenhjol.charmony.base.CharmonyBlockItem;
import svenhjol.charmony_api.iface.IVariantWoodMaterial;

public class CharmonyDoorBlock extends DoorBlock {
   public CharmonyDoorBlock(IVariantWoodMaterial material) {
      super(material.blockProperties().strength(3.0F).noOcclusion(), material.getBlockSetType());
   }

   public static class BlockItem extends CharmonyBlockItem {
      public BlockItem(Supplier<CharmonyDoorBlock> block) {
         super(block, new Properties());
      }
   }
}
