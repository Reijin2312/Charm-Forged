package svenhjol.charm.feature.totem_of_preserving.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import svenhjol.charm.feature.totem_of_preserving.common.Item;
import svenhjol.charm.feature.totem_of_preserving.TotemOfPreserving;
import svenhjol.charm.feature.totem_of_preserving.common.BlockEntity;
import svenhjol.charm.charmony.feature.FeatureResolver;

public class BlockEntityRenderer implements
    net.minecraft.client.renderer.blockentity.BlockEntityRenderer<BlockEntity, BlockEntityRenderer.State>,
    FeatureResolver<TotemOfPreserving> {

    private ItemStack stack;
    private final ItemModelResolver itemModels;

    public BlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        this.itemModels = context.itemModelResolver();
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(BlockEntity entity, State state, float tickDelta, Vec3 camera,
                                   ModelFeatureRenderer.@Nullable CrumblingOverlay crumblingOverlay) {
        BlockEntityRenderState.extractBase(entity, state, crumblingOverlay);
        if (stack == null) {
            stack = new ItemStack(feature().registers.item.get());
            Item.setGlint(stack);
        }
        var level = entity.getLevel();
        var gameTime = level == null ? 0L : level.getGameTime();
        state.rotation = ((gameTime % 480) + tickDelta) * 0.75f;
        itemModels.updateForTopItem(state.item, stack, ItemDisplayContext.FIXED, level, null, entity.getBlockPos().hashCode());
    }

    @Override
    public void submit(State state, PoseStack poses, SubmitNodeCollector collector, CameraRenderState camera) {
        poses.pushPose();
        poses.translate(0.5f, 0.5f, 0.5f);
        poses.scale(0.5f, 0.5f, 0.5f);
        poses.mulPose(new org.joml.Matrix4f().rotation(Axis.YP.rotationDegrees(state.rotation)));
        state.item.submit(poses, collector, 0xF000F0, OverlayTexture.NO_OVERLAY, 0);
        poses.popPose();
    }

    @Override
    public Class<TotemOfPreserving> typeForFeature() {
        return TotemOfPreserving.class;
    }

    public static final class State extends BlockEntityRenderState {
        private final ItemStackRenderState item = new ItemStackRenderState();
        private float rotation;
    }
}
