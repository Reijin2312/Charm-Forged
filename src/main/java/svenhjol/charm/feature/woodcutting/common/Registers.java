package svenhjol.charm.feature.woodcutting.common;

import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeMap;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.minecraft.world.item.crafting.RecipeType;
import svenhjol.charm.feature.woodcutting.Woodcutting;
import svenhjol.charm.charmony.feature.RegisterHolder;

import java.util.function.Supplier;

public final class Registers extends RegisterHolder<Woodcutting> {
    public static final String RECIPE_ID = "woodcutting";

    public final Supplier<RecipeBookCategory> recipeBookCategory;
    private RecipeMap clientRecipes = RecipeMap.EMPTY;
    public final Supplier<RecipeType<WoodcuttingRecipe>> recipeType;
    public final Supplier<RecipeSerializer<WoodcuttingRecipe>> recipeSerializer;

    public Registers(Woodcutting feature) {
        super(feature);
        var registry = feature.registry();

        recipeBookCategory = registry.recipeBookCategory(RECIPE_ID);
        recipeType = registry.recipeType(RECIPE_ID);
        recipeSerializer = registry.recipeSerializer(RECIPE_ID,
            () -> WoodcuttingRecipe.SERIALIZER);
        NeoForge.EVENT_BUS.addListener((OnDatapackSyncEvent event) -> event.sendRecipes(recipeType.get()));
    }

    public RecipeMap clientRecipes() {
        return clientRecipes;
    }

    public void setClientRecipes(RecipeMap recipes) {
        clientRecipes = recipes;
    }
}
