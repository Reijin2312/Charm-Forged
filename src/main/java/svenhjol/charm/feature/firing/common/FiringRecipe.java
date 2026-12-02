package svenhjol.charm.feature.firing.common;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import svenhjol.charm.charmony.Resolve;
import svenhjol.charm.feature.firing.Firing;
import svenhjol.charm.feature.kilns.Kilns;

public class FiringRecipe extends AbstractCookingRecipe {
    private static final Firing FIRING = Resolve.feature(Firing.class);

    static final RecipeSerializer<FiringRecipe> SERIALIZER = new RecipeSerializer<>(
        cookingMapCodec(FiringRecipe::new, 100), cookingStreamCodec(FiringRecipe::new));

    public FiringRecipe(Recipe.CommonInfo commonInfo, CookingBookInfo bookInfo, Ingredient input,
                        ItemStackTemplate output, float experience, int cookTime) {
        super(commonInfo, bookInfo, input, output, experience, cookTime);
    }

    @Override
    public RecipeType<FiringRecipe> getType() {
        return FIRING.registers.recipeType.get();
    }

    @Override
    public RecipeSerializer<FiringRecipe> getSerializer() {
        return FIRING.registers.recipeSerializer.get();
    }

    @Override
    public RecipeBookCategory recipeBookCategory() {
        return FIRING.registers.recipeBookCategory.get();
    }

    @Override
    protected Item furnaceIcon() {
        return Resolve.feature(Kilns.class).registers.blockItem.get();
    }
}
