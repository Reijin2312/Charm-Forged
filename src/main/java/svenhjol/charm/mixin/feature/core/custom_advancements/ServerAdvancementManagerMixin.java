package svenhjol.charm.mixin.feature.core.custom_advancements;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import java.util.stream.Stream;
import net.minecraft.advancements.Advancement;
import net.minecraft.core.Holder;
import net.minecraft.server.ServerAdvancementManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import svenhjol.charm.charmony.Resolve;
import svenhjol.charm.feature.core.custom_advancements.CustomAdvancements;

@Mixin(ServerAdvancementManager.class)
public abstract class ServerAdvancementManagerMixin {
    @ModifyExpressionValue(method = "<init>", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/core/HolderLookup$RegistryLookup;listElements()Ljava/util/stream/Stream;"))
    private Stream<Holder.Reference<Advancement>> charm$filterAdvancements(Stream<Holder.Reference<Advancement>> entries) {
        var handlers = Resolve.feature(CustomAdvancements.class).handlers;
        return entries.filter(entry -> !handlers.shouldRemove(entry.key().identifier()));
    }
}
