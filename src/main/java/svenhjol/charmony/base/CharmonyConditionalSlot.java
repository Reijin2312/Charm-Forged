package svenhjol.charmony.base;

import java.util.function.Predicate;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class CharmonyConditionalSlot extends Slot {
   private final Predicate<ItemStack> condition;

   public CharmonyConditionalSlot(Predicate<ItemStack> condition, Container container, int index, int xPosition, int yPosition) {
      super(container, index, xPosition, yPosition);
      this.condition = condition;
   }

   public boolean mayPlace(ItemStack stack) {
      return this.condition.test(stack);
   }
}
