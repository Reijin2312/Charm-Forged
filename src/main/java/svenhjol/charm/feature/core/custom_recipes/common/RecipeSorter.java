package svenhjol.charm.feature.core.custom_recipes.common;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import svenhjol.charm.feature.core.custom_recipes.CustomRecipes;
import svenhjol.charm.charmony.feature.FeatureResolver;

import java.util.Map;

public final class RecipeSorter extends SimpleJsonResourceReloadListener implements FeatureResolver<CustomRecipes> {
    private static final Gson GSON = (new GsonBuilder())
        .setPrettyPrinting()
        .setLenient()
        .disableHtmlEscaping()
        .excludeFieldsWithoutExposeAnnotation()
        .create();

    public RecipeSorter() {
        super(GSON, "charm_recipe_manager");
    }
    
    @Override
    protected void apply(Map<ResourceLocation, JsonElement> object, ResourceManager resourceManager, ProfilerFiller profilerFiller) {
        var manager = feature().handlers.managerHolder;

        if (manager != null) {
            feature().log().debug("Holding recipe manager reference: " + manager);
            var byName = manager.byName;
            var byType = manager.byType;

            if (!byName.isEmpty()) {
                manager.byName = feature().handlers.sortAndFilterByName(byName);
            }
            
            if (!byType.isEmpty()) {
                manager.byType = feature().handlers.sortAndFilterByType(byType);
            }
        }
    }

    @Override
    public Class<CustomRecipes> typeForFeature() {
        return CustomRecipes.class;
    }
}
