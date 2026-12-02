package svenhjol.charm.mixin.feature.glint_coloring;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.item.DyeColor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import svenhjol.charm.feature.glint_coloring.client.ColoredGlintState;
import svenhjol.charm.feature.glint_coloring.client.Handlers;

@Mixin(ItemStackRenderState.LayerRenderState.class)
public class ItemLayerMixin implements ColoredGlintState {
    @Unique private DyeColor charm$color;

    @Override public DyeColor charm$glintColor() { return charm$color; }
    @Override public void charm$setGlintColor(DyeColor color) { charm$color = color; }

    @WrapMethod(method = "submit")
    private void charm$submitFoil(PoseStack pose, SubmitNodeCollector collector, int light, int overlay, int outline,
                                   Operation<Void> original) {
        var previous = Handlers.activeColor();
        Handlers.setActiveColor(charm$color);
        try {
            original.call(pose, collector, light, overlay, outline);
        } finally {
            Handlers.setActiveColor(previous);
        }
    }
}
