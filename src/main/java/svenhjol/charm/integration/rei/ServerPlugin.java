package svenhjol.charm.integration.rei;

import me.shedaniel.rei.api.common.display.DisplaySerializerRegistry;
import me.shedaniel.rei.api.common.plugins.REICommonPlugin;
import me.shedaniel.rei.api.common.registry.display.ServerDisplayRegistry;
import svenhjol.charm.Charm;
import svenhjol.charm.feature.firing.common.FiringRecipe;
import svenhjol.charm.feature.woodcutting.common.WoodcuttingRecipe;

@me.shedaniel.rei.forge.REIPluginCommon
public final class ServerPlugin implements REICommonPlugin {
    @Override
    public void registerDisplaySerializer(DisplaySerializerRegistry registry) {
        registry.register(Charm.id("plugins/woodcutting"), WoodcuttingDisplay.SERIALIZER);
        registry.register(Charm.id("plugins/firing"), FiringDisplay.SERIALIZER);
    }

    @Override
    public void registerDisplays(ServerDisplayRegistry registry) {
        registry.beginRecipeFiller(WoodcuttingRecipe.class).fill(WoodcuttingDisplay::new);
        registry.beginRecipeFiller(FiringRecipe.class).fill(FiringDisplay::new);
    }
}
