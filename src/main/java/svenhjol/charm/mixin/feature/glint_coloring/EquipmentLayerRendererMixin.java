package svenhjol.charm.mixin.feature.glint_coloring;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.EquipmentLayerRenderer;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.EquipmentAsset;
import org.spongepowered.asm.mixin.Mixin;
import svenhjol.charm.charmony.Resolve;
import svenhjol.charm.feature.glint_coloring.GlintColoringClient;
import svenhjol.charm.feature.glint_coloring.client.Handlers;

@Mixin(EquipmentLayerRenderer.class)
public class EquipmentLayerRendererMixin {
    @WrapMethod(method = "renderLayers(Lnet/minecraft/client/resources/model/EquipmentClientInfo$LayerType;Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lnet/minecraft/world/item/ItemStack;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/resources/Identifier;II)V")
    private <S> void charm$withEquipmentGlint(EquipmentClientInfo.LayerType type, ResourceKey<EquipmentAsset> asset,
            Model<? super S> model, S state, ItemStack stack, PoseStack pose, SubmitNodeCollector collector,
            int light, Identifier playerTexture, int outline, int order, Operation<Void> original) {
        var previousColor = Handlers.activeColor();
        Handlers.setActiveColor(Resolve.tryFeature(GlintColoringClient.class)
            .map(feature -> feature.handlers.colorFor(stack)).orElse(null));
        try {
            original.call(type, asset, model, state, stack, pose, collector, light, playerTexture, outline, order);
        } finally {
            Handlers.setActiveColor(previousColor);
        }
    }
}
