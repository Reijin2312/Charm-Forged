package svenhjol.charmony_api.event;

import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public class ItemHoverSortEvent extends CharmEvent<ItemHoverSortEvent.Handler> {
   public static final ItemHoverSortEvent INSTANCE = new ItemHoverSortEvent();

   private ItemHoverSortEvent() {
   }

   public void invoke(ServerPlayer player, ItemStack stack, ItemHoverSortEvent.SortDirection direction) {
      for (ItemHoverSortEvent.Handler handler : this.getHandlers()) {
         handler.run(player, stack, direction);
      }
   }

   public static void sortByScrollDirection(List<ItemStack> contents, ItemHoverSortEvent.SortDirection direction) {
      if (!contents.isEmpty()) {
         switch (direction) {
            case UP:
               ItemStack last = contents.remove(contents.size() - 1);
               contents.add(0, last);
               break;
            case DOWN:
               ItemStack first = contents.remove(0);
               contents.add(first);
         }
      }
   }

   @FunctionalInterface
   public interface Handler {
      void run(ServerPlayer var1, ItemStack var2, ItemHoverSortEvent.SortDirection var3);
   }

   public static enum SortDirection {
      UP,
      DOWN;
   }
}
