package svenhjol.charmony.mixin.recipes;

import java.util.Optional;
import net.minecraft.client.ClientRecipeBook;
import net.minecraft.client.RecipeBookCategories;
import net.minecraft.world.item.crafting.Recipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import svenhjol.charmony.feature.recipes.RecipesClient;

@Mixin(ClientRecipeBook.class)
public class ClientRecipeBookMixin {
   @Inject(method = "getCategory", at = @At("HEAD"), cancellable = true)
   private static void hookGetCategory(Recipe<?> recipeHolder, CallbackInfoReturnable<RecipeBookCategories> cir) {
      Optional<RecipeBookCategories> opt = RecipesClient.getCustomRecipeCategory(recipeHolder);
      opt.ifPresent(cir::setReturnValue);
   }
}
