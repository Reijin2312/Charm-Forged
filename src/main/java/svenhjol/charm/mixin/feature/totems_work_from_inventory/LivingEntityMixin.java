package svenhjol.charm.mixin.feature.totems_work_from_inventory;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import svenhjol.charm.charmony.Resolve;
import svenhjol.charm.feature.totems_work_from_inventory.TotemsWorkFromInventory;

@Mixin(LivingEntity.class)
public class LivingEntityMixin {
    /**
     * Defer to {@link svenhjol.charm.feature.totems_work_from_inventory.common.Handlers#tryUsingTotemOfUndying}
     * when checking if the entity is holding a totem.
     * If the check passes (the entity has one in inventory) then return true.
     */
    @Redirect(
        method = "checkTotemDeathProtection",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;getItemInHand(Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/item/ItemStack;"
        )
    )
    private ItemStack hookCheckTotemDeathProtection(LivingEntity livingEntity, InteractionHand hand) {
        var held = livingEntity.getItemInHand(hand);
        if (held.is(net.minecraft.world.item.Items.TOTEM_OF_UNDYING) || hand != InteractionHand.OFF_HAND) {
            return held;
        }
        return Resolve.feature(TotemsWorkFromInventory.class).handlers.tryUsingTotemOfUndying(livingEntity);
    }
}
