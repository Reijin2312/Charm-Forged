package svenhjol.charm.feature.core.custom_recipes.common;

import net.minecraft.world.item.crafting.RecipeMap;
import svenhjol.charm.charmony.Resolve;
import svenhjol.charm.charmony.common.helper.CommonFeatureHelper;
import svenhjol.charm.charmony.enums.Side;
import svenhjol.charm.charmony.feature.FeatureHolder;
import svenhjol.charm.charmony.helper.ResourceLocationHelper;
import svenhjol.charm.feature.core.custom_recipes.CustomRecipes;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class Handlers extends FeatureHolder<CustomRecipes> {
    public Handlers(CustomRecipes feature) {
        super(feature);
    }

    public RecipeMap prepareRecipes(RecipeMap recipes) {
        List<String> fuzzyRemove = new ArrayList<>();
        List<String> exactRemove = new ArrayList<>();

        for (var condition : feature().providers.conditions) {
            if (condition.test()) continue;
            for (var pattern : condition.recipes()) {
                if (pattern.contains("*") || !pattern.contains(":")) {
                    fuzzyRemove.add(pattern);
                } else {
                    exactRemove.add(pattern);
                }
            }
        }

        // Retain Charm's precedence among recipes with the same NeoForge priority.
        var enabled = recipes.values().stream()
            .filter(holder -> {
                var id = holder.id().identifier();
                return !CommonFeatureHelper.isDisabledCharmonyFeature(id)
                    && !ResourceLocationHelper.match(id, exactRemove, fuzzyRemove);
            })
            .sorted(Comparator.comparing(holder ->
                !Resolve.hasLoader(Side.COMMON, holder.id().identifier().getNamespace())))
            .toList();

        return RecipeMap.createClient(enabled);
    }
}
