package svenhjol.charm.mixin.feature.core.custom_recipes;

import net.minecraft.resources.ResourceKey;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeMap;
import net.minecraft.world.item.crafting.RecipePropertySet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import svenhjol.charm.charmony.Resolve;
import svenhjol.charm.feature.core.custom_recipes.CustomRecipes;
import svenhjol.charm.feature.firing.Firing;
import svenhjol.charm.feature.firing.common.Registers;

import java.util.HashMap;
import java.util.Map;

@Mixin(RecipeManager.class)
public abstract class RecipeManagerMixin {
    @Shadow
    private Map<ResourceKey<RecipePropertySet>, RecipePropertySet> propertySets;

    @Shadow
    private RecipeMap recipes;

    @Inject(method = "finalizeRecipeLoading", at = @At("TAIL"))
    private void charm$addKilnInputs(FeatureFlagSet enabledFeatures, CallbackInfo callback) {
        var kilnType = Resolve.feature(Firing.class).registers.recipeType.get();
        var ingredients = recipes.byType(kilnType).stream()
            .map(holder -> holder.value().input())
            .filter(ingredient -> ingredient.items().allMatch(item -> item.value().isEnabled(enabledFeatures)))
            .toList();
        var sets = new HashMap<>(propertySets);
        sets.put(Registers.INPUTS, RecipePropertySet.create(ingredients));
        propertySets = Map.copyOf(sets);
    }

    @Inject(method = "prepare(Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/util/profiling/ProfilerFiller;)Lnet/minecraft/world/item/crafting/RecipeMap;",
        at = @At("RETURN"), cancellable = true)
    private void charm$prepareRecipes(ResourceManager resources, ProfilerFiller profiler, CallbackInfoReturnable<RecipeMap> callback) {
        callback.setReturnValue(Resolve.feature(CustomRecipes.class).handlers.prepareRecipes(callback.getReturnValue()));
    }
}
