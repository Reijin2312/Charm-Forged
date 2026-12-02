package svenhjol.charmony.mixin.callback.render_tooltip_callback;

import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import svenhjol.charmony.client.ClientEvents;
import svenhjol.charmony.helper.TooltipHelper;

@Mixin(GuiGraphics.class)
public class GuiGraphicsMixin {
   @Inject(method = "renderTooltipInternal", at = @At("HEAD"))
   private void hookRenderOrderedTooltip(
      Font font, List<ClientTooltipComponent> lines, int x, int y, ClientTooltipPositioner clientTooltipPositioner, CallbackInfo ci
   ) {
      ItemStack itemStack = TooltipHelper.getTooltipItemStack();
      ClientEvents.handleRenderTooltip((GuiGraphics)(Object)this, itemStack, lines, x, y);
      TooltipHelper.clearTooltipItemStack();
   }
}
