package svenhjol.charmony.mixin.callback.render_tooltip_callback;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import svenhjol.charmony.helper.TooltipHelper;

@Mixin(Screen.class)
public class ScreenMixin {
   @Inject(method = "getTooltipFromItem", at = @At("HEAD"))
   private static void hookGetTooltipFromItem(Minecraft minecraft, ItemStack stack, CallbackInfoReturnable<List<Component>> cir) {
      TooltipHelper.setTooltipItemStack(stack);
   }
}
