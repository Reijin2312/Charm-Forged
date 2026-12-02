package svenhjol.charmony.recipe;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;
import svenhjol.charmony.base.Mods;
import svenhjol.charmony.feature.recipes.Recipes;

public class SortingRecipeManager extends SimpleJsonResourceReloadListener {
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().setLenient().disableHtmlEscaping().excludeFieldsWithoutExposeAnnotation().create();

   public SortingRecipeManager() {
      super(GSON, "charmony_sorting_recipe_manager");
   }

   protected void apply(Map<ResourceLocation, JsonElement> object, ResourceManager resourceManager, ProfilerFiller profilerFiller) {
      if (Recipes.managerHolder != null) {
         Mods.common("charmony").log().debug(this.getClass(), "Holding recipe manager reference: " + Recipes.managerHolder.toString());
         Map<RecipeType<?>, Map<ResourceLocation, Recipe<?>>> recipes = Recipes.managerHolder.recipes;
         if (!recipes.isEmpty()) {
            Recipes.managerHolder.recipes = Recipes.sortAndFilter(recipes);
         }
      }
   }

}
