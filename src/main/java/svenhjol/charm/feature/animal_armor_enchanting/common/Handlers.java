package svenhjol.charm.feature.animal_armor_enchanting.common;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import svenhjol.charm.charmony.feature.FeatureHolder;
import svenhjol.charm.feature.animal_armor_enchanting.AnimalArmorEnchanting;

public final class Handlers extends FeatureHolder<AnimalArmorEnchanting> {
    public Handlers(AnimalArmorEnchanting feature) {
        super(feature);
    }

    /**
     * Called by mixin.
     * Check if the itemstack can be enchanted with the given enchantment.
     * The itemstack should always be checked to see if it's horse armor.
     */
    public boolean isValidHorseEnchantment(ItemStack stack, Enchantment enchantment) {
        return isArmorFor(stack, EntityTypes.HORSE)
            && feature().registers.horseArmorEnchantments.contains(enchantment);
    }

    private boolean isArmorFor(ItemStack stack, EntityType<?> type) {
        var armor = stack.get(DataComponents.EQUIPPABLE);
        return armor != null && armor.slot() == EquipmentSlot.BODY && armor.canBeEquippedBy(type.builtInRegistryHolder());
    }

    /**
     * Called by mixin.
     * Check if the itemstack can be enchanted with the given enchantment.
     * The itemstack should always be checked to see if it's wolf armor.
     */
    public boolean isValidWolfEnchantment(ItemStack stack, Enchantment enchantment) {
        return isArmorFor(stack, EntityTypes.WOLF)
            && feature().registers.wolfArmorEnchantments.contains(enchantment);
    }
}
