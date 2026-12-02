package svenhjol.charm.mixin.feature.piglin_pointing;

import net.minecraft.client.model.monster.piglin.PiglinModel;
import net.minecraft.client.renderer.entity.state.PiglinRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import svenhjol.charm.charmony.Resolve;
import svenhjol.charm.feature.piglin_pointing.PiglinPointingClient;
import svenhjol.charm.feature.piglin_pointing.client.Handlers;

@Mixin(PiglinModel.class)
public class PiglinModelMixin {
    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/PiglinRenderState;)V", at = @At("TAIL"))
    private void charm$animatePointing(PiglinRenderState state, CallbackInfo ci) {
        var pointing = state.getRenderData(Handlers.RENDER_STATE);
        if (pointing != null) {
            Resolve.feature(PiglinPointingClient.class).handlers.animate((PiglinModel)(Object)this, pointing, state.ageInTicks);
        }
    }
}
