package svenhjol.charm.mixin.feature.glint_coloring;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.renderer.RenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import svenhjol.charm.charmony.Resolve;
import svenhjol.charm.feature.glint_coloring.GlintColoringClient;

@Mixin(RenderType.class)
public class RenderTypeMixin {

    @ModifyReturnValue(
            method = "armorEntityGlint",
            at = @At("RETURN")
    )
    private static RenderType hookGetArmorEntityGlint(RenderType original) {
        var layer = Resolve.tryFeature(GlintColoringClient.class).map(feature -> feature.handlers.getArmorEntityGlintRenderLayer()).orElse(null);
        return layer != null ? layer : original;
    }

    @ModifyReturnValue(
            method = "entityGlint",
            at = @At("RETURN")
    )
    private static RenderType hookGetEntityGlint(RenderType original) {
        var layer = Resolve.tryFeature(GlintColoringClient.class).map(feature -> feature.handlers.getEntityGlintRenderLayer()).orElse(null);
        return layer != null ? layer : original;
    }

    @ModifyReturnValue(
            method = "entityGlintDirect",
            at = @At("RETURN")
    )
    private static RenderType hookGetEntityGlintDirect(RenderType original) {
        var layer = Resolve.tryFeature(GlintColoringClient.class).map(feature -> feature.handlers.getDirectEntityGlintRenderLayer()).orElse(null);
        return layer != null ? layer : original;
    }

    @ModifyReturnValue(
            method = "glint",
            at = @At("RETURN")
    )
    private static RenderType hookGetGlint(RenderType original) {
        var layer = Resolve.tryFeature(GlintColoringClient.class).map(feature -> feature.handlers.getGlintRenderLayer()).orElse(null);
        return layer != null ? layer : original;
    }

}
