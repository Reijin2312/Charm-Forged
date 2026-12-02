package svenhjol.charmony_api.iface;

import java.util.List;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;

public interface IHoverSortableItemProvider {
   List<ItemLike> getHoverSortableItems();

   default List<TagKey<Block>> getHoverSortableBlockTags() {
      return List.of();
   }

   default List<TagKey<Item>> getHoverSortableItemTags() {
      return List.of();
   }
}
