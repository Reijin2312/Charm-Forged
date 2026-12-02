package svenhjol.charm.mixin.feature.glint_coloring;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import svenhjol.charm.charmony.Resolve;
import svenhjol.charm.feature.glint_coloring.GlintColoringClient;
import svenhjol.charm.feature.glint_coloring.client.Handlers;

@Mixin(ItemModelResolver.class)
public class ItemModelResolverMixin {
    @WrapMethod(method = "appendItemLayers")
    private void charm$resolveFoil(ItemStackRenderState state, ItemStack stack, ItemDisplayContext display,
                                   Level level, ItemOwner owner, int seed, Operation<Void> original) {
        var previous = Handlers.activeColor();
        var color = Resolve.tryFeature(GlintColoringClient.class).map(feature -> feature.handlers.colorFor(stack)).orElse(null);
        if (color != null) {
            state.appendModelIdentityElement(color);
        }
        Handlers.setActiveColor(color);
        try {
            original.call(state, stack, display, level, owner, seed);
        } finally {
            Handlers.setActiveColor(previous);
        }
    }
}
