package svenhjol.charm.feature.mob_textures.client;

import com.google.common.reflect.TypeToken;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.LivingEntity;
import svenhjol.charm.charmony.event.ClientEntityJoinEvent;
import svenhjol.charm.charmony.feature.RegisterHolder;
import svenhjol.charm.feature.mob_textures.MobTextures;

public final class Registers extends RegisterHolder<MobTextures> {
    public Registers(MobTextures feature) {
        super(feature);
    }

    @Override
    public void onEnabled() {
        var feature = feature();
        feature.registry().renderStateModifiers(event -> event.registerEntityModifier(
            new TypeToken<LivingEntityRenderer<LivingEntity, LivingEntityRenderState, ?>>() {},
            (entity, state) -> state.setRenderData(Renderer.TEXTURE, Renderer.texture(feature, entity))));
        ClientEntityJoinEvent.INSTANCE.handle(feature().handlers::playerJoin);
    }
}
