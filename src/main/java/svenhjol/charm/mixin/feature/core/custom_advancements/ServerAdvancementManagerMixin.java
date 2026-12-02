package svenhjol.charm.mixin.feature.core.custom_advancements;

import net.minecraft.advancements.Advancement;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.ServerAdvancementManager;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import org.spongepowered.asm.mixin.Mixin;
import svenhjol.charm.charmony.Resolve;
import svenhjol.charm.feature.core.custom_advancements.CustomAdvancements;

import java.util.HashMap;
import java.util.Map;

@Mixin(ServerAdvancementManager.class)
public abstract class ServerAdvancementManagerMixin extends SimpleJsonResourceReloadListener<Advancement> {
    public ServerAdvancementManagerMixin(HolderLookup.Provider registries) {
        super(registries, Advancement.CODEC, Registries.ADVANCEMENT);
    }

    @Override
    protected Map<Identifier, Advancement> prepare(ResourceManager resourceManager, ProfilerFiller profilerFiller) {
        var handlers = Resolve.feature(CustomAdvancements.class).handlers;
        var map = super.prepare(resourceManager, profilerFiller);
        var copy = new HashMap<>(map);
        map.forEach((key, val) -> {
            if (handlers.shouldRemove(key)) {
                copy.remove(key);
            }
        });
        return copy;
    }
}
