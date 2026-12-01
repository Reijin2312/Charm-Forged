package svenhjol.charm.charmony.common.mixin.event.anvil_update;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import svenhjol.charm.charmony.Resolve;
import svenhjol.charm.feature.core.Core;

@Mixin(AnvilMenu.class)
public abstract class AnvilMenuMixin {
    @WrapOperation(
        method = "onTake",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/Container;setItem(ILnet/minecraft/world/item/ItemStack;)V")
    )
    private void charm$takeOneItem(Container inputSlots, int slot, ItemStack replacement, Operation<Void> original) {
        if (Resolve.feature(Core.class).customOnTakeBehavior() && replacement.isEmpty()) {
            var stack = inputSlots.getItem(slot);
            stack.shrink(1);
            replacement = stack;
        }
        original.call(inputSlots, slot, replacement);
    }
}
