package svenhjol.charmony.base;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class CharmonyContainerMenu extends AbstractContainerMenu {
   protected final Container container;

   protected CharmonyContainerMenu(MenuType<?> type, int id, Inventory playerInventory, Container container) {
      super(type, id);
      this.container = container;
      container.startOpen(playerInventory.player);
   }

   public void removed(Player player) {
      super.removed(player);
      this.container.stopOpen(player);
   }

   public boolean stillValid(Player player) {
      return this.container.stillValid(player);
   }

   public ItemStack quickMoveStack(Player player, int index) {
      ItemStack stack = ItemStack.EMPTY;
      Slot slot = (Slot)this.slots.get(index);
      if (slot != null && slot.hasItem()) {
         ItemStack stackInSlot = slot.getItem();
         stack = stackInSlot.copy();
         if (index < this.container.getContainerSize()) {
            if (!this.moveItemStackTo(stackInSlot, this.container.getContainerSize(), this.slots.size(), true)) {
               return ItemStack.EMPTY;
            }
         } else if (!this.moveItemStackTo(stackInSlot, 0, this.container.getContainerSize(), false)) {
            return ItemStack.EMPTY;
         }

         if (stackInSlot.isEmpty()) {
            slot.set(ItemStack.EMPTY);
         } else {
            slot.setChanged();
         }
      }

      return stack;
   }
}
