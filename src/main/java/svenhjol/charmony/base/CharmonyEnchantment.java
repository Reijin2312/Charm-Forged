package svenhjol.charmony.base;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;
import net.minecraft.world.item.enchantment.Enchantment.Rarity;
import svenhjol.charmony.common.CommonFeature;

public abstract class CharmonyEnchantment extends Enchantment {
   protected final CommonFeature feature;

   public CharmonyEnchantment(CommonFeature feature, Rarity rarity, EnchantmentCategory category, EquipmentSlot[] equipmentSlots) {
      super(rarity, category, equipmentSlots);
      this.feature = feature;
   }

   public boolean canEnchant(ItemStack itemStack) {
      return this.feature.isEnabled() && super.canEnchant(itemStack);
   }

   public boolean isTradeable() {
      return this.feature.isEnabled() && super.isTradeable();
   }

   public boolean isDiscoverable() {
      return this.feature.isEnabled() && super.isDiscoverable();
   }
}
