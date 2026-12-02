package svenhjol.charm.feature.mooblooms.client;

import net.minecraft.client.model.animal.cow.CowModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.CowRenderState;
import net.minecraft.resources.Identifier;
import svenhjol.charm.feature.mooblooms.common.FlowerBlockState;
import svenhjol.charm.feature.mooblooms.common.Moobloom;

public final class EntityRenderer extends MobRenderer<Moobloom, EntityRenderer.MoobloomState, CowModel> {
    public EntityRenderer(EntityRendererProvider.Context context, CowModel model) {
        super(context, model, 0.7f);
        this.addLayer(new FlowerRenderer(this));
    }

    @Override
    public MoobloomState createRenderState() {
        return new MoobloomState();
    }

    @Override
    public void extractRenderState(Moobloom entity, MoobloomState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.texture = entity.getMoobloomTexture();
        state.flower = entity.getMoobloomType().getFlower();
        state.pollinated = entity.isPollinated();
    }

    @Override
    public Identifier getTextureLocation(MoobloomState state) {
        return state.texture;
    }

    static final class MoobloomState extends CowRenderState {
        private Identifier texture;
        FlowerBlockState flower;
        boolean pollinated;
    }
}
