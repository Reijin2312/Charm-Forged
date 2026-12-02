package svenhjol.charmony.mixin.event.anvil_update;

import java.util.Optional;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.ItemCombinerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;
import svenhjol.charmony_api.event.AnvilUpdateEvent;
import svenhjol.charmony_api.event.AnvilUpdateEvent.AnvilRecipe;

@Mixin(AnvilMenu.class)
public abstract class AnvilMenuMixin extends ItemCombinerMenu {
   @Shadow
   @Final
   private DataSlot cost;
   @Shadow
   private int repairItemCountCost;

   public AnvilMenuMixin(@Nullable MenuType<?> menuType, int i, Inventory inventory, ContainerLevelAccess access) {
      super(menuType, i, inventory, access);
   }

   @Inject(
      method = "createResult",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;isEmpty()Z", ordinal = 2, shift = Shift.BEFORE),
      cancellable = true,
      locals = LocalCapture.CAPTURE_FAILHARD
   )
   private void hookCreateResult(CallbackInfo ci, ItemStack input, int i, int baseCost, int k, ItemStack itemStack2, ItemStack material) {
      Optional<AnvilRecipe> result = AnvilUpdateEvent.INSTANCE.invoke(this.player, input, material, baseCost);
      if (result.isPresent()) {
         AnvilRecipe recipe = result.get();
         this.resultSlots.setItem(0, recipe.output);
         this.cost.set(recipe.experienceCost);
         this.repairItemCountCost = recipe.materialCost;
         ci.cancel();
      }
   }
}
