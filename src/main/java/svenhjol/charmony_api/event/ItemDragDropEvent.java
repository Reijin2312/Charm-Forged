package svenhjol.charmony_api.event;

import javax.annotation.Nullable;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class ItemDragDropEvent extends CharmEvent<ItemDragDropEvent.Handler> {
   public static final ItemDragDropEvent INSTANCE = new ItemDragDropEvent();

   private ItemDragDropEvent() {
   }

   public InteractionResult invoke(
      ItemDragDropEvent.StackType stackType,
      ItemStack source,
      ItemStack dest,
      Slot slot,
      ClickAction clickAction,
      Player player,
      @Nullable SlotAccess slotAccess
   ) {
      for (ItemDragDropEvent.Handler handler : this.getHandlers()) {
         InteractionResult result = handler.run(stackType, source, dest, slot, clickAction, player, slotAccess);
         if (result != InteractionResult.PASS) {
            return result;
         }
      }

      return InteractionResult.PASS;
   }

   @FunctionalInterface
   public interface Handler {
      InteractionResult run(
         ItemDragDropEvent.StackType var1, ItemStack var2, ItemStack var3, Slot var4, ClickAction var5, Player var6, @Nullable SlotAccess var7
      );
   }

   public static enum StackType {
      STACKED_ON_OTHER,
      STACKED_ON_SELF;
   }
}
