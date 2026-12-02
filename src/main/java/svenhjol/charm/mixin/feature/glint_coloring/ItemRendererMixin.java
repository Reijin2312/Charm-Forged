package svenhjol.charm.mixin.feature.glint_coloring;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.renderer.feature.ItemFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import svenhjol.charm.charmony.Resolve;
import svenhjol.charm.feature.glint_coloring.GlintColoringClient;
import svenhjol.charm.feature.glint_coloring.client.ColoredGlintState;

@Mixin(ItemFeatureRenderer.class)
public class ItemRendererMixin {
    @ModifyExpressionValue(method = "prepareMainSubmit", at = {
        @At(value = "INVOKE", target = "Lnet/minecraft/client/resources/model/geometry/BakedQuad$MaterialInfo;itemGlintRenderType()Lnet/minecraft/client/renderer/rendertype/RenderType;"),
        @At(value = "INVOKE", target = "Lnet/minecraft/client/resources/model/geometry/BakedQuad$MaterialInfo;itemGlintSpecialRenderType()Lnet/minecraft/client/renderer/rendertype/RenderType;")
    })
    private RenderType charm$tintFoil(RenderType original, @Local(argsOnly = true) ItemFeatureRenderer.Submit submit) {
        var color = ((ColoredGlintState)(Object)submit).charm$glintColor();
        return Resolve.tryFeature(GlintColoringClient.class)
            .map(feature -> feature.handlers.tintedGlint(original, color)).orElse(original);
    }
}
