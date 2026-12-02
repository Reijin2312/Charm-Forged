package svenhjol.charm.mixin.feature.repair_cost_unlimited;

import net.minecraft.world.inventory.AnvilMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(AnvilMenu.class)
public class AnvilMenuMixin {
    // The first two comparisons handle stacked input and rename-only costs.
    @ModifyConstant(method = "createResultInternal", constant = @Constant(intValue = 40, ordinal = 2))
    private int charm$removeRepairCap(int vanillaLimit) {
        return Integer.MAX_VALUE;
    }
}
