package svenhjol.charmony.mixin.callback.render_screen_callback;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import svenhjol.charmony.client.ClientEvents;

@Mixin(AbstractContainerScreen.class)
public class AbstractContainerScreenMixin {
   @Inject(
      method = "render",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;renderLabels(Lnet/minecraft/client/gui/GuiGraphics;II)V"
      )
   )
   private void hookRender(GuiGraphics guiGraphics, int mouseX, int mouseY, float delta, CallbackInfo ci) {
      ClientEvents.handleRenderScreen((AbstractContainerScreen<?>)(Object)this, guiGraphics, mouseX, mouseY);
   }
}
