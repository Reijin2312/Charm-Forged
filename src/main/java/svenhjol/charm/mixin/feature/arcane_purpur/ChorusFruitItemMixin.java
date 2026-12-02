package svenhjol.charm.mixin.feature.arcane_purpur;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.consume_effects.TeleportRandomlyConsumeEffect;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import svenhjol.charm.feature.arcane_purpur.ArcanePurpur;
import svenhjol.charm.charmony.Resolve;

@Mixin(TeleportRandomlyConsumeEffect.class)
public class ChorusFruitItemMixin {
    @Inject(
        method = "apply",
        at = @At("HEAD"),
        cancellable = true
    )
    private void hookChorusTeleport(Level world, ItemStack stack, LivingEntity entity, CallbackInfoReturnable<Boolean> cir) {
        if (stack.is(Items.CHORUS_FRUIT) && Resolve.feature(ArcanePurpur.class).handlers.tryChorusTeleport(entity, stack)) {
            cir.setReturnValue(true);
        }
    }
}
