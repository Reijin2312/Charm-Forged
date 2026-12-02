package svenhjol.charmony.mixin.event.item_tooltip_image;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import svenhjol.charmony_api.event.TooltipItemHoverEvent;

@Mixin(ItemStack.class)
public class ItemStackMixin {
   @Inject(method = "getTooltipLines", at = @At("RETURN"))
   private void hookGetTooltipImage(@Nullable Player player, TooltipFlag tooltipFlag, CallbackInfoReturnable<List<Component>> cir) {
      TooltipItemHoverEvent.INSTANCE.invoke((ItemStack)(Object)this, (List)cir.getReturnValue(), tooltipFlag);
   }
}
