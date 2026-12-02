package svenhjol.charm.mixin.feature.spyglass_scope_hiding;

import net.minecraft.client.gui.Hud;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Hud.class)
public class GuiMixin {
    @Inject(
        method = "extractSpyglassOverlay",
        at = @At("HEAD"),
        cancellable = true
    )
    private void hookRenderCameraOverlays(GuiGraphicsExtractor guiGraphics, float f, CallbackInfo ci) {
        ci.cancel();
    }
}
