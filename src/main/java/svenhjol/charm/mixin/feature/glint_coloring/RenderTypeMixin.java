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
    @ModifyReturnValue(method = {"trimmedArmorGlint", "armorCutoutNoCullGlint"}, at = @At("RETURN"))
    private static RenderType charm$armorGlint(RenderType original) {
        return Resolve.tryFeature(GlintColoringClient.class)
            .map(feature -> feature.handlers.tintedGlint(original,
                svenhjol.charm.feature.glint_coloring.client.Handlers.activeColor())).orElse(original);
    }
}
