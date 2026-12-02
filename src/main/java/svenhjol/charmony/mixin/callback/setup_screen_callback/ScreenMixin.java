package svenhjol.charmony.mixin.callback.setup_screen_callback;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import svenhjol.charmony.client.ClientEvents;

@Mixin(Screen.class)
public abstract class ScreenMixin {
   @Inject(method = "init(Lnet/minecraft/client/Minecraft;II)V", at = @At("RETURN"))
   private void hookConstructor(Minecraft client, int width, int height, CallbackInfo ci) {
      ClientEvents.handleSetupScreen((Screen)(Object)this);
   }
}
