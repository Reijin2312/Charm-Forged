package svenhjol.charm.mixin.feature.animal_armor_enchanting;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.animal.equine.Horse;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import svenhjol.charm.feature.animal_armor_enchanting.AnimalArmorEnchanting;
import svenhjol.charm.charmony.Resolve;

@SuppressWarnings("UnreachableCode")
@Mixin(LivingEntity.class)
public abstract class MobMixin {

    /**
     * This is used to trigger the advancement.
     */
    @Inject(
        method = "setItemSlot(Lnet/minecraft/world/entity/EquipmentSlot;Lnet/minecraft/world/item/ItemStack;Z)V",
        at = @At("TAIL")
    )
    private void hookSetArmor(EquipmentSlot slot, ItemStack stack, boolean insideTransaction, CallbackInfo ci) {
        var entity = (LivingEntity)(Object)this;
        if (slot == EquipmentSlot.BODY && (entity instanceof Wolf || entity instanceof Horse)
            && entity.level() instanceof ServerLevel serverLevel && stack.isEnchanted()) {
            Resolve.feature(AnimalArmorEnchanting.class).advancements.addedEnchantmentToArmor(serverLevel, entity.blockPosition());
        }
    }
}