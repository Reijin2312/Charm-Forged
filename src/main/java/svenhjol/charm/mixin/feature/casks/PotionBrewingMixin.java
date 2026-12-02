package svenhjol.charm.mixin.feature.casks;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.BrewingRecipe;
import net.minecraft.world.item.crafting.BrewingInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import svenhjol.charm.charmony.Resolve;
import svenhjol.charm.feature.casks.Casks;

@Mixin(BrewingRecipe.class)
public class PotionBrewingMixin {

    @ModifyReturnValue(
            method = "assemble(Lnet/minecraft/world/item/crafting/BrewingInput;)Lnet/minecraft/world/item/ItemStack;",
            at = @At("RETURN")
    )
    private ItemStack hookMix(ItemStack original,
                              @Local(argsOnly = true) BrewingInput input
    ) {
        var opt = Resolve.feature(Casks.class).handlers.restoreCustomPotionEffects(input.input(), original);
        return opt.orElse(original);
    }
}
