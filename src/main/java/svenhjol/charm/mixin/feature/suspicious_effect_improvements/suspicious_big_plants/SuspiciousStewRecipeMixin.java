package svenhjol.charm.mixin.feature.suspicious_effect_improvements.suspicious_big_plants;

import java.util.ArrayList;
import java.util.List;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeMap;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SuspiciousEffectHolder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import svenhjol.charm.Charm;
import svenhjol.charm.charmony.Resolve;
import svenhjol.charm.feature.suspicious_effect_improvements.suspicious_big_plants.SuspiciousBigPlants;

@Mixin(RecipeManager.class)
public class SuspiciousStewRecipeMixin {
    @ModifyExpressionValue(method = "<init>", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/item/crafting/RecipeMap;create(Lnet/minecraft/core/HolderLookup;)Lnet/minecraft/world/item/crafting/RecipeMap;"))
    private RecipeMap charm$addTallPlantRecipes(RecipeMap original) {
        if (!Resolve.feature(SuspiciousBigPlants.class).isEnabled()) {
            return original;
        }
        var recipes = new ArrayList<>(original.values());
        for (var plant : List.of(Blocks.PITCHER_PLANT, Blocks.SUNFLOWER)) {
            if (plant instanceof SuspiciousEffectHolder holder && !holder.getSuspiciousEffects().effects().isEmpty()) {
                var id = Charm.id("suspicious_stew_from_" + net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(plant).getPath());
                var key = ResourceKey.create(Registries.RECIPE, id);
                if (recipes.stream().anyMatch(recipe -> recipe.id().equals(key))) {
                    continue;
                }
                var patch = DataComponentPatch.builder()
                    .set(DataComponents.SUSPICIOUS_STEW_EFFECTS, holder.getSuspiciousEffects()).build();
                var stew = new ItemStackTemplate(Items.SUSPICIOUS_STEW, patch);
                var ingredients = List.of(Ingredient.of(Items.BOWL), Ingredient.of(Items.BROWN_MUSHROOM),
                    Ingredient.of(Items.RED_MUSHROOM), Ingredient.of(plant));
                recipes.add(new RecipeHolder<>(key, new ShapelessRecipe(new net.minecraft.world.item.crafting.Recipe.CommonInfo(true),
                    new net.minecraft.world.item.crafting.CraftingRecipe.CraftingBookInfo(CraftingBookCategory.MISC, "suspicious_stew"),
                    stew, ingredients)));
            }
        }
        return RecipeMap.createClient(recipes);
    }
}
