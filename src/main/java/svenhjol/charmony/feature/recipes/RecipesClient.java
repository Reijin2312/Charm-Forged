package svenhjol.charmony.feature.recipes;

import java.util.Map;
import java.util.Optional;
import net.minecraft.client.RecipeBookCategories;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;
import svenhjol.charmony.client.ClientFeature;
import svenhjol.charmony.client.ClientRegistry;
import svenhjol.charmony.common.CommonFeature;

public class RecipesClient extends ClientFeature {
   @Override
   public Class<? extends CommonFeature> commonFeature() {
      return Recipes.class;
   }

   public static Optional<RecipeBookCategories> getCustomRecipeCategory(Recipe<?> recipeHolder) {
      Map<RecipeType<?>, RecipeBookCategories> getMainCategory = ClientRegistry.getRecipeBookMainCategory();
      RecipeType<?> recipeType = recipeHolder.getType();
      return getMainCategory.containsKey(recipeType) ? Optional.of(getMainCategory.get(recipeType)) : Optional.empty();
   }
}
