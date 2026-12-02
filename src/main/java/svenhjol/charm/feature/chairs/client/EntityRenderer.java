package svenhjol.charm.feature.chairs.client;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.NoopRenderer;
import svenhjol.charm.feature.chairs.common.Chair;

final class EntityRenderer extends NoopRenderer<Chair> {
    EntityRenderer(EntityRendererProvider.Context context) {
        super(context);
    }
}
