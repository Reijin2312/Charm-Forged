package svenhjol.charm.mixin.feature.glint_coloring;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import svenhjol.charm.feature.glint_coloring.client.ColoredGlintState;
import svenhjol.charm.feature.glint_coloring.client.Handlers;

@Mixin(ItemStackRenderState.class)
public class ItemStackRenderStateMixin {
    @ModifyReturnValue(method = "newLayer", at = @At("RETURN"))
    private ItemStackRenderState.LayerRenderState charm$setLayerColor(ItemStackRenderState.LayerRenderState layer) {
        ((ColoredGlintState)(Object)layer).charm$setGlintColor(Handlers.activeColor());
        return layer;
    }
}
