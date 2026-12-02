package svenhjol.charm.feature.piglin_pointing;

import net.minecraft.client.renderer.entity.PiglinRenderer;
import net.minecraft.world.entity.monster.piglin.Piglin;
import svenhjol.charm.charmony.annotation.Feature;
import svenhjol.charm.charmony.client.ClientFeature;
import svenhjol.charm.charmony.client.ClientLoader;
import svenhjol.charm.charmony.feature.LinkedFeature;
import svenhjol.charm.feature.piglin_pointing.client.Handlers;

@Feature
public final class PiglinPointingClient extends ClientFeature implements LinkedFeature<PiglinPointing> {
    public final Handlers handlers;

    public PiglinPointingClient(ClientLoader loader) {
        super(loader);

        handlers = new Handlers(this);
    }

    @Override
    public void onEnabled() {
        final var behavior = linked().handlers;
        registry().renderStateModifiers(event -> event.registerEntityModifier(PiglinRenderer.class, (entity, state) -> {
            if (entity instanceof Piglin piglin) {
                state.setRenderData(Handlers.RENDER_STATE, new Handlers.PointingState(piglin.getUUID(), behavior.isPointing(piglin)));
            }
        }));
    }

    @Override
    public Class<PiglinPointing> typeForLinked() {
        return PiglinPointing.class;
    }
}
