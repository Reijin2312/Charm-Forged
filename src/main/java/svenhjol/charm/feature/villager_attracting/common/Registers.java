package svenhjol.charm.feature.villager_attracting.common;

import svenhjol.charm.charmony.event.EntityJoinEvent;
import svenhjol.charm.charmony.event.PlayerTickEvent;
import svenhjol.charm.charmony.feature.RegisterHolder;
import svenhjol.charm.feature.villager_attracting.VillagerAttracting;

public final class Registers extends RegisterHolder<VillagerAttracting> {
    public Registers(VillagerAttracting feature) {
        super(feature);
        feature.registry().entityAttribute(() -> net.minecraft.world.entity.EntityTypes.VILLAGER,
            () -> net.minecraft.world.entity.ai.attributes.Attributes.TEMPT_RANGE);
    }

    @Override
    public void onEnabled() {
        EntityJoinEvent.INSTANCE.handle(feature().handlers::entityJoin);
        PlayerTickEvent.INSTANCE.handle(feature().handlers::playerTick);
    }
}
