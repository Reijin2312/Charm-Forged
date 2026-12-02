package svenhjol.charm.mixin.feature.piglin_pointing;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.monster.piglin.Piglin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import svenhjol.charm.charmony.Resolve;
import svenhjol.charm.feature.piglin_pointing.PiglinPointing;

@Mixin(Piglin.class)
public class PiglinBrainMixin {
    @ModifyReturnValue(method = "makeBrain", at = @At("RETURN"))
    private Brain<Piglin> charm$registerPointingMemory(Brain<Piglin> brain) {
        var feature = Resolve.feature(PiglinPointing.class);
        if (feature.isEnabled()) {
            brain.registerMemory(feature.registers.pointingAtTarget.get());
        }
        return brain;
    }
}
