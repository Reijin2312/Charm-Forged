package svenhjol.charm.feature.coral_squids.client;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.util.Mth;
import net.minecraft.client.renderer.entity.state.SquidRenderState;
import net.minecraft.resources.Identifier;
import svenhjol.charm.feature.coral_squids.common.CoralSquid;

public final class EntityRenderer extends MobRenderer<CoralSquid, SquidRenderState, Model> {
    public EntityRenderer(EntityRendererProvider.Context context, Model model) {
        super(context, model, 0.7F);
    }

    @Override
    public SquidRenderState createRenderState() {
        return new CoralSquidState();
    }

    @Override
    public void extractRenderState(CoralSquid squid, SquidRenderState state, float partialTick) {
        super.extractRenderState(squid, state, partialTick);
        state.xBodyRot = Mth.lerp(partialTick, squid.xBodyRot0, squid.xBodyRot);
        state.zBodyRot = Mth.lerp(partialTick, squid.zBodyRot0, squid.zBodyRot);
        state.tentacleAngle = Mth.lerp(partialTick, squid.oldTentacleAngle, squid.tentacleAngle);
        ((CoralSquidState) state).texture = squid.getVariant().getTexture();
    }

    @Override
    public Identifier getTextureLocation(SquidRenderState state) {
        return ((CoralSquidState) state).texture;
    }

    @Override
    protected void setupRotations(SquidRenderState state, PoseStack pose, float rotation, float scale) {
        pose.translate(0.0, 0.25, 0.0);
        pose.mulPose(new org.joml.Matrix4f().rotation(Axis.YP.rotationDegrees(180.0F - rotation)));
        pose.mulPose(new org.joml.Matrix4f().rotation(Axis.XP.rotationDegrees(state.xBodyRot)));
        pose.mulPose(new org.joml.Matrix4f().rotation(Axis.YP.rotationDegrees(state.zBodyRot)));
        pose.translate(0.0, -0.6, 0.0);
    }

    private static final class CoralSquidState extends SquidRenderState {
        private Identifier texture;
    }
}
