package svenhjol.charm.neoforge;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;
import svenhjol.charm.Charm;
import svenhjol.charm.charmony.common.CommonLoader;
import svenhjol.charm.charmony.network.CharmPayloads;

@Mod(Charm.ID)
public final class CharmMod {
    private final CommonLoader loader;

    public CharmMod(IEventBus modBus) {
        loader = CommonLoader.create(Charm.ID, modBus);
        loader.prepare(Charm.features());
        modBus.addListener(this::setup);
        modBus.addListener(this::registerBiomeModifier);
        modBus.addListener(CharmPayloads::register);
    }

    private void setup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            loader.finishRegistration();
            loader.run();
        });
    }

    private void registerBiomeModifier(RegisterEvent event) {
        event.register(NeoForgeRegistries.Keys.BIOME_MODIFIER_SERIALIZERS,
            Charm.id("worldgen"), () -> CharmBiomeModifier.CODEC);
    }
}
