package svenhjol.charm.feature.piglin_pointing.client;

import net.minecraft.client.model.monster.piglin.PiglinModel;
import net.minecraft.util.Mth;
import net.minecraft.util.context.ContextKey;
import svenhjol.charm.Charm;
import svenhjol.charm.charmony.feature.FeatureHolder;
import svenhjol.charm.feature.piglin_pointing.PiglinPointingClient;

import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

public final class Handlers extends FeatureHolder<PiglinPointingClient> {
    public static final ContextKey<PointingState> RENDER_STATE = new ContextKey<>(Charm.id("piglin_pointing"));
    public static final Map<UUID, Float> POINT_ANIMATION = new WeakHashMap<>();

    public Handlers(PiglinPointingClient feature) {
        super(feature);
    }

    public void animate(PiglinModel model, PointingState state, float ageInTicks) {
        var uuid = state.id();

        if (state.pointing()) {
            POINT_ANIMATION.putIfAbsent(uuid, 3f);

            var current = POINT_ANIMATION.get(uuid);
            if (current < 0) {
                if (current > -1.45f) {
                    // Do arm lifting animation.
                    POINT_ANIMATION.put(uuid, current - 0.037f);
                    model.leftArm.xRot = current;
                } else {
                    // Hold the arm at a fixed height.
                    model.leftArm.xRot = -1.45f;

                    // Move the arm back and forth a little
                    float n = ageInTicks / 100.0f;
                    model.leftArm.z = Mth.sin(n * 30.0f) * 0.2f;
                }
            } else {
                // Some time before doing the lifting animation.
                POINT_ANIMATION.put(uuid, current - 0.035f);
            }

        } else if (POINT_ANIMATION.containsKey(uuid)) {

            var current = POINT_ANIMATION.get(uuid);
            if (current < 0f) {
                // Do arm dropping animation a bit faster than raising.
                POINT_ANIMATION.put(uuid, current + 0.063f);
                model.leftArm.xRot = current;
            } else {
                // Animation is finished, remove entity tracking.
                POINT_ANIMATION.remove(uuid);
            }
        }
    }

    public record PointingState(UUID id, boolean pointing) {}
}
