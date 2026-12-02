package svenhjol.charm.charmony.client.mixin.event.render_screen_callback;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import svenhjol.charm.charmony.client.ClientEvents;

@Mixin(AbstractContainerScreen.class)
public class AbstractContainerScreenMixin {
    /**
     * Fires the {@link RenderScreenCallback} event.
     * This is called on every vanilla drawForeground tick and allows custom gui rendering.
     */
    @Inject(
        method = "extractContents",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;extractLabels(Lnet/minecraft/client/gui/GuiGraphicsExtractor;II)V"
        )
    )
    private void hookRender(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        ClientEvents.handleRenderScreen((AbstractContainerScreen<?>)(Object)this, guiGraphics, mouseX, mouseY);
    }
}
