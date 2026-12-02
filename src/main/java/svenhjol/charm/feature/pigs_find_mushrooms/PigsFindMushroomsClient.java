package svenhjol.charm.feature.pigs_find_mushrooms;

import net.minecraft.client.renderer.entity.PigRenderer;
import net.minecraft.util.context.ContextKey;
import org.joml.Vector2f;
import svenhjol.charm.Charm;
import svenhjol.charm.charmony.annotation.Feature;
import svenhjol.charm.charmony.client.ClientFeature;
import svenhjol.charm.charmony.client.ClientLoader;
import svenhjol.charm.charmony.feature.LinkedFeature;

@Feature
public final class PigsFindMushroomsClient extends ClientFeature implements LinkedFeature<PigsFindMushrooms> {
    public static final ContextKey<Vector2f> MUSHROOM_ANIMATION = new ContextKey<>(Charm.id("pig_mushroom_animation"));

    public PigsFindMushroomsClient(ClientLoader loader) {
        super(loader);
    }

    @Override
    public Class<PigsFindMushrooms> typeForLinked() {
        return PigsFindMushrooms.class;
    }

    @Override
    public void onEnabled() {
        var handlers = linked().handlers;
        registry().renderStateModifiers(event -> event.registerEntityModifier(PigRenderer.class, (pig, state) -> {
            var partialTick = state.ageInTicks - pig.tickCount;
            var position = handlers.getHeadEatPositionScale(pig, partialTick);
            if (position > 0) {
                state.setRenderData(MUSHROOM_ANIMATION, new Vector2f(position, handlers.getHeadEatAngleScale(pig, partialTick)));
            }
        }));
    }
}
