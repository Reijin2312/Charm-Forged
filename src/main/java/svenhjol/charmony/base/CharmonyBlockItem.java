package svenhjol.charmony.base;

import java.util.function.Supplier;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.block.Block;

public abstract class CharmonyBlockItem extends BlockItem {
   public <T extends Block> CharmonyBlockItem(Supplier<T> block, Properties properties) {
      super(block.get(), properties);
   }
}
