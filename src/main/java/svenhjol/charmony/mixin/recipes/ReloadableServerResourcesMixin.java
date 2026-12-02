package svenhjol.charmony.mixin.recipes;

import net.minecraft.commands.Commands.CommandSelection;
import net.minecraft.core.RegistryAccess.Frozen;
import net.minecraft.server.ReloadableServerResources;
import net.minecraft.world.flag.FeatureFlagSet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import svenhjol.charmony.feature.recipes.Recipes;

@Mixin(ReloadableServerResources.class)
public class ReloadableServerResourcesMixin {
   @Inject(method = "<init>", at = @At("RETURN"))
   private void hookInit(Frozen frozen, FeatureFlagSet featureFlagSet, CommandSelection commandSelection, int i, CallbackInfo ci) {
      ReloadableServerResources manager = (ReloadableServerResources)(Object)this;
      Recipes.managerHolder = manager.getRecipeManager();
   }
}
