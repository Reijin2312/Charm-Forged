package svenhjol.charm.mixin.feature.glint_coloring;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import svenhjol.charm.charmony.Resolve;
import svenhjol.charm.feature.glint_coloring.GlintColoringClient;

@Mixin(RenderTypes.class)
public class RenderTypeMixin {
    @ModifyReturnValue(method = "glint", at = @At("RETURN"))
    private static RenderType charm$itemGlint(RenderType original) {
        return Resolve.tryFeature(GlintColoringClient.class).map(feature -> feature.handlers.itemGlint(original)).orElse(original);
    }

    @ModifyReturnValue(method = "glintTranslucent", at = @At("RETURN"))
    private static RenderType charm$translucentGlint(RenderType original) {
        return Resolve.tryFeature(GlintColoringClient.class).map(feature -> feature.handlers.translucentGlint(original)).orElse(original);
    }

    @ModifyReturnValue(method = "entityGlint", at = @At("RETURN"))
    private static RenderType charm$entityGlint(RenderType original) {
        return Resolve.tryFeature(GlintColoringClient.class).map(feature -> feature.handlers.entityGlint(original)).orElse(original);
    }

    @ModifyReturnValue(method = "armorEntityGlint", at = @At("RETURN"))
    private static RenderType charm$armorGlint(RenderType original) {
        return Resolve.tryFeature(GlintColoringClient.class).map(feature -> feature.handlers.armorGlint(original)).orElse(original);
    }
}
