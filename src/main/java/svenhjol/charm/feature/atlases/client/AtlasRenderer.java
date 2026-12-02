package svenhjol.charm.feature.atlases.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MapRenderer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.MapRenderState;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import svenhjol.charm.Charm;
import svenhjol.charm.charmony.helper.MapHelper;
import svenhjol.charm.feature.atlases.common.AtlasInventory;

@SuppressWarnings("unused")
public class AtlasRenderer {
    private static final RenderType ATLAS_BACKGROUND = RenderTypes.text(Charm.id("textures/map/atlas.png"));

    private final MapRenderer mapItemRenderer;
    private final EntityRenderDispatcher renderManager;

    public AtlasRenderer() {
        var minecraft = Minecraft.getInstance();
        mapItemRenderer = minecraft.getMapRenderer();
        renderManager = minecraft.getEntityRenderDispatcher();
    }

    public void renderAtlas(PoseStack pose, SubmitNodeCollector buffers, int light, InteractionHand hand, float equip, float swing, ItemStack stack) {
        var minecraft = Minecraft.getInstance();
        var level = minecraft.level;
        var player = minecraft.player;
        if (player == null) return;

        var inventory = AtlasInventory.get(level, stack);

        pose.pushPose(); // Needed so that parent renderer isn't affect by what we do here.

        var handSide = hand == InteractionHand.MAIN_HAND ? player.getMainArm() : player.getMainArm().getOpposite();

        // copypasta from renderMapFirstPersonSide
        float e = handSide == HumanoidArm.RIGHT ? 1.0F : -1.0F;
        pose.translate(e * 0.125F, -0.125D, 0.0D);

        // render player arm
        if (!player.isInvisible()) {
            pose.pushPose();
            pose.mulPose(new org.joml.Matrix4f().rotation(Axis.ZP.rotationDegrees(e * 10.0F)));
            renderArm(player, pose, buffers, light, swing, equip, handSide);
            pose.popPose();
        }

        // transform page based on the hand it is held and render it
        pose.pushPose();
        transformPageForHand(pose, swing, equip, handSide);

        var mapId = inventory.getActiveMapId(level);
        MapItemSavedData mapState = inventory.getActiveMap(level);
        renderAtlasMap(mapId, mapState, pose, buffers, light);
        pose.popPose();

        pose.popPose(); // close
    }

    /**
     * Some copypasta from renderArmWithItem.
     * @see net.minecraft.client.renderer.ItemInHandRenderer renderPlayerArm
     */
    public void renderArm(LocalPlayer player, PoseStack pose, SubmitNodeCollector buffers, int light, float swing, float equip, HumanoidArm side) {
        var flag = side != HumanoidArm.LEFT;
        float f = flag ? 1.0F : -1.0F;
        float f1 = Mth.sqrt(swing);
        float f2 = -0.3F * Mth.sin(f1 * (float)Math.PI);
        float f3 = 0.4F * Mth.sin(f1 * ((float)Math.PI * 2F));
        float f4 = -0.4F * Mth.sin(swing * (float)Math.PI);
        pose.translate(f * (f2 + 0.64000005F), f3 + -0.6F + equip * -0.6F, f4 + -0.71999997F);
        pose.mulPose(new org.joml.Matrix4f().rotation(Axis.YP.rotationDegrees(f * 45.0F)));
        float f5 = Mth.sin(swing * swing * (float)Math.PI);
        float f6 = Mth.sin(f1 * (float)Math.PI);
        pose.mulPose(new org.joml.Matrix4f().rotation(Axis.YP.rotationDegrees(f * f6 * 70.0F)));
        pose.mulPose(new org.joml.Matrix4f().rotation(Axis.ZP.rotationDegrees(f * f5 * -20.0F)));
        pose.translate(f * -1.0F, 3.6F, 3.5D);
        pose.mulPose(new org.joml.Matrix4f().rotation(Axis.ZP.rotationDegrees(f * 120.0F)));
        pose.mulPose(new org.joml.Matrix4f().rotation(Axis.XP.rotationDegrees(200.0F)));
        pose.mulPose(new org.joml.Matrix4f().rotation(Axis.YP.rotationDegrees(f * -135.0F)));
        pose.translate(f * 5.6F, 0.0D, 0.0D);
        var playerRenderer = (AvatarRenderer<?>) renderManager.getRenderer(player);
        var skin = player.getSkin().body().texturePath();
        if (flag) {
            playerRenderer.renderRightHand(pose, buffers, light, skin, player.isModelPartShown(PlayerModelPart.RIGHT_SLEEVE));
        } else {
            playerRenderer.renderLeftHand(pose, buffers, light, skin, player.isModelPartShown(PlayerModelPart.LEFT_SLEEVE));
        }
    }

    public void transformPageForHand(PoseStack poseStack, float swing, float equip, HumanoidArm handSide) {
        float e = handSide == HumanoidArm.RIGHT ? 1.0F : -1.0F;
        poseStack.translate((e * 0.51F), (-0.08F + equip * -1.2F), -0.75D);
        float f1 = Mth.sqrt(swing);
        float f2 = Mth.sin(f1 * (float) Math.PI);
        float f3 = -0.5F * f2;
        float f4 = 0.4F * Mth.sin(f1 * ((float) Math.PI * 2F));
        float f5 = -0.3F * Mth.sin(swing * (float) Math.PI);
        poseStack.translate((e * f3), (f4 - 0.3F * f2), f5);
        poseStack.mulPose(new org.joml.Matrix4f().rotation(Axis.XP.rotationDegrees(f2 * -45.0F)));
        poseStack.mulPose(new org.joml.Matrix4f().rotation(Axis.YP.rotationDegrees(e * f2 * -30.0F)));
    }

    public void renderAtlasMap(MapId mapId, MapItemSavedData mapData, PoseStack pose, SubmitNodeCollector buffers, int light) {
        this.renderBackground(ATLAS_BACKGROUND, pose, buffers, light);

        if (mapData != null) {
            pose.pushPose();
            var state = new MapRenderState();
            mapItemRenderer.extractRenderState(mapId, mapData, state);
            mapItemRenderer.render(state, pose, buffers, false, light);
            pose.popPose();
        }
    }

    @SuppressWarnings("SameParameterValue")
    private void renderBackground(RenderType background, PoseStack pose, SubmitNodeCollector buffers, int light) {
        pose.mulPose(new org.joml.Matrix4f().rotation(Axis.YP.rotationDegrees(180.0F)));
        pose.mulPose(new org.joml.Matrix4f().rotation(Axis.ZP.rotationDegrees(180.0F)));
        pose.scale(0.38F, 0.38F, 0.38F);
        pose.translate(-0.5D, -0.5D, 0.0D);
        pose.scale(0.0078125F, 0.0078125F, 0.0078125F);
        buffers.submitCustomGeometry(pose, background, (transform, vertices) -> MapHelper.drawBackgroundVertex(transform, light, vertices));
    }
}
