package svenhjol.charm.mixin.feature.glint_coloring;

import net.minecraft.client.renderer.feature.ItemFeatureRenderer;
import net.minecraft.world.item.DyeColor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import svenhjol.charm.feature.glint_coloring.client.ColoredGlintState;
import svenhjol.charm.feature.glint_coloring.client.Handlers;

@Mixin(ItemFeatureRenderer.Submit.class)
public class ItemSubmitMixin implements ColoredGlintState {
    @Unique private DyeColor charm$color;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void charm$rememberFoil(CallbackInfo ci) {
        charm$color = Handlers.activeColor();
    }

    @Override public DyeColor charm$glintColor() { return charm$color; }
    @Override public void charm$setGlintColor(DyeColor color) { charm$color = color; }
}
