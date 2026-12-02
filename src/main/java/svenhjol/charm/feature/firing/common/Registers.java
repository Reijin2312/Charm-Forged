package svenhjol.charm.feature.firing.common;

import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipePropertySet;
import net.minecraft.resources.ResourceKey;
import svenhjol.charm.Charm;
import svenhjol.charm.feature.firing.Firing;
import svenhjol.charm.charmony.feature.RegisterHolder;

import java.util.function.Supplier;

public final class Registers extends RegisterHolder<Firing> {
    public static final String RECIPE_ID = "firing";

    public static final ResourceKey<RecipePropertySet> INPUTS = ResourceKey.create(RecipePropertySet.TYPE_KEY, Charm.id("firing_input"));
    public final Supplier<RecipeBookCategory> recipeBookCategory;
    public final Supplier<RecipeType<FiringRecipe>> recipeType;
    public final Supplier<AbstractCookingRecipe.Serializer<FiringRecipe>> recipeSerializer;

    public Registers(Firing feature) {
        super(feature);

        recipeBookCategory = feature.registry().recipeBookCategory(RECIPE_ID);
        recipeType = feature.registry().recipeType(RECIPE_ID);
        recipeSerializer = feature.registry().recipeSerializer(RECIPE_ID,
            () -> new AbstractCookingRecipe.Serializer<>(FiringRecipe::new, 100));
    }
}
