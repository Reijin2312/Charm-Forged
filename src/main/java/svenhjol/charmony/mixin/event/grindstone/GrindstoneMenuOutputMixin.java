package svenhjol.charmony.mixin.event.grindstone;

import net.minecraft.world.Container;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import svenhjol.charmony_api.event.GrindstoneEvents;
import svenhjol.charmony_api.event.GrindstoneEvents.GrindstoneMenuInstance;

@Mixin(targets = "net/minecraft/world/inventory/GrindstoneMenu$4")
public class GrindstoneMenuOutputMixin extends Slot {
   public GrindstoneMenuOutputMixin(Container container, int slot, int x, int y) {
      super(container, slot, x, y);
   }

   public boolean mayPickup(Player player) {
      GrindstoneMenuInstance instance = GrindstoneEvents.instance(player);
      if (instance == null) {
         return super.mayPickup(player);
      } else {
         InteractionResult result = GrindstoneEvents.CAN_TAKE.invoke(instance, player);
         if (result == InteractionResult.SUCCESS) {
            return true;
         } else {
            return result == InteractionResult.FAIL ? false : super.mayPickup(player);
         }
      }
   }

   @Inject(method = "onTake(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/ItemStack;)V", at = @At("HEAD"), cancellable = true)
   private void hookOnTake(Player player, ItemStack stack, CallbackInfo ci) {
      GrindstoneMenuInstance instance = GrindstoneEvents.instance(player);
      if (instance != null && GrindstoneEvents.ON_TAKE.invoke(instance, player, stack)) {
         ci.cancel();
      }
   }
}
