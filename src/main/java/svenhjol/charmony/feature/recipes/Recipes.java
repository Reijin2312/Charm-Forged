package svenhjol.charmony.feature.recipes;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import svenhjol.charmony.base.Mods;
import svenhjol.charmony.common.CommonFeature;
import svenhjol.charmony.helper.ApiHelper;
import svenhjol.charmony.helper.ResourceLocationHelper;
import svenhjol.charmony.iface.ILog;
import svenhjol.charmony_api.iface.IConditionalRecipe;
import svenhjol.charmony_api.iface.IConditionalRecipeProvider;

public class Recipes extends CommonFeature {
   public static RecipeManager managerHolder;
   static final List<String> FUZZY_REMOVE = new ArrayList<>();
   static final List<String> EXACT_REMOVE = new ArrayList<>();
   static final List<IConditionalRecipe> CONDITIONS = new ArrayList<>();

   @Override
   public String description() {
      return "Filter recipes when Charmony-mod features or settings are disabled.\nDisabling this feature will cause unexpected behavior and potentially unachievable recipes.";
   }

   @Override
   public void runWhenEnabled() {
      ApiHelper.consume(IConditionalRecipeProvider.class, provider -> CONDITIONS.addAll(provider.getRecipeConditions()));
   }

   public static void handlePackReload(String reason) {
      Mods.common("charmony").log().debug(Recipes.class, "Reloading Charmony custom recipe filtering: " + reason);
      EXACT_REMOVE.clear();
      FUZZY_REMOVE.clear();

      for (IConditionalRecipe condition : CONDITIONS) {
         if (!condition.test()) {
            condition.recipes().forEach(remove -> {
               if (!remove.contains("*") && remove.contains(":")) {
                  EXACT_REMOVE.add(remove);
               } else {
                  FUZZY_REMOVE.add(remove);
               }
            });
         }
      }
   }

   public static Map<RecipeType<?>, Map<ResourceLocation, Recipe<?>>> sortAndFilter(Map<RecipeType<?>, Map<ResourceLocation, Recipe<?>>> byType) {
      ILog log = Mods.common("charmony").log();
      log.debug(Recipes.class, "Preparing to sort and filter recipes.");
      Map<RecipeType<?>, Map<ResourceLocation, Recipe<?>>> out = new LinkedHashMap<>();

      for (RecipeType<?> type : byType.keySet()) {
         Map<ResourceLocation, Recipe<?>> recipes = byType.get(type);
         log.debug(Recipes.class, "Recipe type " + type.toString() + " contains " + recipes.size() + " recipes.");
         Stream<Entry<ResourceLocation, Recipe<?>>> charmony = recipes.entrySet().stream().filter(r -> Mods.hasCommon(r.getKey().getNamespace()));
         Stream<Entry<ResourceLocation, Recipe<?>>> normal = recipes.entrySet().stream().filter(r -> !Mods.hasCommon(r.getKey().getNamespace()));
         charmony = charmony.filter(r -> !shouldRemove(r.getKey())).sorted(Comparator.comparing(r -> r.getKey().getPath()));
         Map<ResourceLocation, Recipe<?>> merged = new LinkedHashMap<>();
         Map<ResourceLocation, Recipe<?>> charmonyRecipes = charmony.collect(Collectors.toMap(Entry::getKey, Entry::getValue));
         Map<ResourceLocation, Recipe<?>> normalRecipes = normal.collect(Collectors.toMap(Entry::getKey, Entry::getValue));
         merged.putAll(charmonyRecipes);
         merged.putAll(normalRecipes);
         out.put(type, merged);
         log.debug(Recipes.class, "Recipe type " + type + " reassembled with " + merged.size() + " recipes");
      }

      return out;
   }

   public static boolean shouldRemove(ResourceLocation id) {
      return ResourceLocationHelper.isDisabledCharmonyFeature(id) || ResourceLocationHelper.match(id, EXACT_REMOVE, FUZZY_REMOVE);
   }
}
