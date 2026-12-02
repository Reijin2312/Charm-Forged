package svenhjol.charmony.helper;

import net.minecraft.world.item.ItemStack;

public class TooltipHelper {
   protected static ThreadLocal<ItemStack> tooltipItemStackHolder = new ThreadLocal<>();

   public static ItemStack getTooltipItemStack() {
      ItemStack current = tooltipItemStackHolder.get();
      return current == null ? ItemStack.EMPTY : current;
   }

   public static void setTooltipItemStack(ItemStack stack) {
      tooltipItemStackHolder.set(stack);
   }

   public static void clearTooltipItemStack() {
      tooltipItemStackHolder.set(ItemStack.EMPTY);
   }
}
