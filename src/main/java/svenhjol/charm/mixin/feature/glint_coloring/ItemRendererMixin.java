package svenhjol.charm.mixin.feature.glint_coloring;

import java.util.List;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.feature.ItemFeatureRenderer;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.world.item.ItemDisplayContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import svenhjol.charm.feature.glint_coloring.client.ColoredGlintState;
import svenhjol.charm.feature.glint_coloring.client.Handlers;

@Mixin(ItemFeatureRenderer.class)
public class ItemRendererMixin {
    @WrapOperation(method = "render", at = @At(value = "INVOKE", ordinal = 0,
        target = "Lnet/minecraft/client/renderer/entity/ItemRenderer;renderItem(Lnet/minecraft/world/item/ItemDisplayContext;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II[ILjava/util/List;Lnet/minecraft/client/renderer/rendertype/RenderType;Lnet/minecraft/client/renderer/item/ItemStackRenderState$FoilType;)V"))
    private void charm$renderColoredFoil(ItemDisplayContext display, PoseStack pose, MultiBufferSource buffers,
                                        int light, int overlay, int[] tints, List<BakedQuad> quads, RenderType layer,
                                        ItemStackRenderState.FoilType foil, Operation<Void> original,
                                        @Local SubmitNodeStorage.ItemSubmit submission) {
        var previous = Handlers.activeColor();
        var color = ((ColoredGlintState)(Object)submission).charm$glintColor();
        Handlers.setActiveColor(color);
        try {
            original.call(display, pose, buffers, light, overlay, tints, quads, layer, foil);
        } finally {
            Handlers.setActiveColor(previous);
        }
    }
}
