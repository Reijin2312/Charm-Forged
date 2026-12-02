package svenhjol.charm.feature.endermite_powder.client;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.NoopRenderer;
import svenhjol.charm.feature.endermite_powder.common.Entity;

final class EntityRenderer extends NoopRenderer<Entity> {
    EntityRenderer(EntityRendererProvider.Context context) {
        super(context);
    }
}
