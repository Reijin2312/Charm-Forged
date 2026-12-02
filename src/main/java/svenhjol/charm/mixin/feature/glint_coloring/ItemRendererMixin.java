package svenhjol.charm.mixin.feature.glint_coloring;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.renderer.feature.ItemFeatureRenderer;
import org.spongepowered.asm.mixin.Mixin;
import svenhjol.charm.feature.glint_coloring.client.ColoredGlintState;
import svenhjol.charm.feature.glint_coloring.client.Handlers;

@Mixin(ItemFeatureRenderer.class)
public class ItemRendererMixin {
    @WrapMethod(method = "prepareFoilSubmit")
    private void charm$renderColoredFoil(ItemFeatureRenderer.Submit submission, Operation<Void> original) {
        var previousColor = Handlers.activeColor();
        Handlers.setActiveColor(((ColoredGlintState)(Object) submission).charm$glintColor());
        try {
            original.call(submission);
        } finally {
            Handlers.setActiveColor(previousColor);
        }
    }
}
