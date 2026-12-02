package svenhjol.charmony.mixin.recipes;

import java.util.List;
import java.util.Map;
import net.minecraft.client.RecipeBookCategories;
import net.minecraft.world.inventory.RecipeBookType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import svenhjol.charmony.client.ClientRegistry;

@Mixin(RecipeBookCategories.class)
public class RecipeBookLookupMixin {
   @Inject(method = "getCategories", at = @At("HEAD"), cancellable = true)
   private static void hookGetCategories(RecipeBookType recipeBookType, CallbackInfoReturnable<List<RecipeBookCategories>> cir) {
      Map<RecipeBookType, List<RecipeBookCategories>> byType = ClientRegistry.getRecipeBookCategoryByType();
      if (byType.containsKey(recipeBookType)) {
         cir.setReturnValue(byType.get(recipeBookType));
      }
   }
}
