package svenhjol.charm.forge;

import net.minecraft.client.Minecraft;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import svenhjol.charm.Charm;
import svenhjol.charm.CharmClient;
import svenhjol.charmony.CharmonyClient;
import svenhjol.charmony.base.Mods;
import svenhjol.charmony.client.ClientEvents;
import svenhjol.charmony.client.ClientMod;
import svenhjol.charmony.client.ClientRegistry;

public final class ClientInitializer {
    private boolean started;

    public ClientInitializer() {
        var library = (ClientMod) Mods.client("charmony", CharmonyClient::new);
        library.loader().init(library.features());
        var charm = (ClientMod) Mods.client(Charm.ID, CharmClient::new);
        charm.loader().init(charm.features());

        ClientEvents.register(MinecraftForge.EVENT_BUS);
        MinecraftForge.EVENT_BUS.addListener(this::onFirstTick);
        FMLJavaModLoadingContext.get().getModEventBus().addListener((FMLClientSetupEvent event) -> event.enqueueWork(() -> {
            library.loader().run();
            charm.loader().run();
            ((ClientRegistry) library.registry()).finishRegistration();
            ((ClientRegistry) charm.registry()).finishRegistration();
        }));
    }

    private void onFirstTick(TickEvent.ClientTickEvent event) {
        if (!started && event.phase == TickEvent.Phase.END) {
            started = true;
            ClientEvents.handleClientStarted(Minecraft.getInstance());
        }
    }
}
