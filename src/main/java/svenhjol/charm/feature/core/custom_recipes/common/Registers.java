package svenhjol.charm.feature.core.custom_recipes.common;

import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import svenhjol.charm.feature.core.custom_recipes.CustomRecipes;
import svenhjol.charm.charmony.feature.RegisterHolder;

public final class Registers extends RegisterHolder<CustomRecipes> {
    public Registers(CustomRecipes feature) {
        super(feature);

        NeoForge.EVENT_BUS.addListener(this::registerRecipeSorter);
    }

    private void registerRecipeSorter(AddReloadListenerEvent event) {
        event.addListener(new RecipeSorter());
    }
}
