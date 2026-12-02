package svenhjol.charm.feature.mooblooms.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.animal.cow.CowModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.FlowerBedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import svenhjol.charm.feature.mooblooms.common.FlowerBlockState;
import svenhjol.charm.feature.mooblooms.client.EntityRenderer.MoobloomState;

public class FlowerRenderer extends RenderLayer<MoobloomState, CowModel> {
    public FlowerRenderer(RenderLayerParent<MoobloomState, CowModel> context) {
        super(context);
    }

    /**
     * Copypasta from MushroomCowMushroomLayer with adjustments to scale and another flower added.
     */
    @Override
    public void submit(PoseStack pose, SubmitNodeCollector collector, int light, MoobloomState entity,
                       float headYaw, float headPitch) {
        if (!entity.isBaby && !entity.isInvisible) {
            var coords = LivingEntityRenderer.getOverlayCoords(entity, 0.0f);
            var flower = entity.flower;
            var state = flower.getBlockState();

            if (flower.equals(FlowerBlockState.PINK_PETALS)) {
                renderCherryBlossomMoobloom(pose, state, collector, light, coords, entity);
                return;
            } else if (flower.equals(FlowerBlockState.SUNFLOWER)) {
                state = state.setValue(DoublePlantBlock.HALF, DoubleBlockHalf.UPPER);
            }

            renderDefaultMoobloom(pose, state, collector, light, coords, entity);
        }
    }

    public void renderDefaultMoobloom(PoseStack pose, BlockState state, SubmitNodeCollector collector, int light, int coords, MoobloomState entity) {
        pose.pushPose();
        pose.translate(0.2d, -0.35d, 0.5d);
        pose.mulPose(Axis.YP.rotationDegrees(-48.0f));
        pose.scale(-0.75f, -0.75f, 0.75f);
        pose.translate(-0.5d, -0.65d, -0.5d);
        collector.submitBlock(pose, state, light, coords, entity.outlineColor);
        pose.popPose();

        pose.pushPose();
        pose.translate(0.2d, -0.35d, 0.5d);
        pose.mulPose(Axis.YP.rotationDegrees(42.0f));
        pose.translate(0.4d, 0.0d, -0.6d);
        pose.mulPose(Axis.YP.rotationDegrees(-48.0f));
        pose.scale(-0.75f, -0.75f, 0.75f);
        pose.translate(-0.5d, -0.65d, -0.5d);
        collector.submitBlock(pose, state, light, coords, entity.outlineColor);
        pose.popPose();

        pose.pushPose();
        pose.translate(0.2d, -0.35d, 0.5d);
        pose.mulPose(Axis.YP.rotationDegrees(42.0f));
        pose.translate(-0.05, 0.0d, -0.4d);
        pose.mulPose(Axis.YP.rotationDegrees(-48.0f));
        pose.scale(-0.75f, -0.75f, 0.75f);
        pose.translate(-0.5d, -0.65d, -0.5d);
        collector.submitBlock(pose, state, light, coords, entity.outlineColor);
        pose.popPose();

        if (entity.pollinated) {
            pose.pushPose();
            (this.getParentModel()).getHead().translateAndRotate(pose);
            pose.translate(0.0d, -0.7d, -0.2d);
            pose.mulPose(Axis.YP.rotationDegrees(-78.0f));
            pose.scale(-0.75f, -0.75f, 0.75f);
            pose.translate(-0.5d, -0.65d, -0.5d);
            collector.submitBlock(pose, state, light, coords, entity.outlineColor);
            pose.popPose();
        }
    }

    public void renderCherryBlossomMoobloom(PoseStack pose, BlockState state, SubmitNodeCollector collector, int light, int coords, MoobloomState entity) {
        var x = -0.25d;
        var y = -0.15d;
        var z = -0.25d;

        if (entity.pollinated) {
            state = state.setValue(FlowerBedBlock.AMOUNT, 4);
            x = -0.48d;
            z = -0.48d;
        }

        pose.pushPose();
        pose.translate(0d, 0d, 0d);
        pose.mulPose(Axis.YP.rotationDegrees(-48.0f));
        pose.scale(-0.75f, -0.75f, 0.75f);
        pose.translate(x, y, z);
        collector.submitBlock(pose, state, light, coords, entity.outlineColor);
        pose.popPose();
    }
}
