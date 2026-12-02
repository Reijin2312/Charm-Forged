package svenhjol.charm.neoforge;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.minecraft.world.InteractionResult;
import svenhjol.charm.charmony.client.ClientEvents;
import net.neoforged.neoforge.client.event.RegisterRenderBuffersEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import svenhjol.charm.charmony.Resolve;
import svenhjol.charm.feature.glint_coloring.GlintColoringClient;
import svenhjol.charm.Charm;
import svenhjol.charm.CharmClient;
import svenhjol.charm.charmony.client.ClientLoader;
import svenhjol.charm.charmony.client.screen.settings.FeaturesScreen;

@Mod(value = Charm.ID, dist = Dist.CLIENT)
public final class CharmClientMod {
    private final IEventBus modBus;
    private ClientLoader loader;

    public CharmClientMod(IEventBus modBus, ModContainer container) {
        this.modBus = modBus;
        modBus.addListener(this::registerBlockColors);
        modBus.addListener(this::registerRenderBuffers);
        modBus.addListener(this::setup);
        NeoForge.EVENT_BUS.addListener(this::renderHand);
        container.registerExtensionPoint(IConfigScreenFactory.class, (owner, parent) -> new FeaturesScreen(Charm.ID, parent));
    }

    private void registerBlockColors(RegisterColorHandlersEvent.BlockTintSources event) {
        loader = ClientLoader.create(Charm.ID, modBus);
        loader.prepare(CharmClient.features());
        loader.registry().registerBlockColors(event);
    }

    private void registerRenderBuffers(RegisterRenderBuffersEvent event) {
        if (Resolve.isEnabled(GlintColoringClient.class)) {
            Resolve.feature(GlintColoringClient.class).handlers.registerBuffers(event::registerRenderBuffer);
        }
    }

    private void renderHand(RenderHandEvent event) {
        var result = ClientEvents.handleRenderHeldItem(event.getPartialTick(), event.getInterpolatedPitch(), event.getHand(),
            event.getSwingProgress(), event.getItemStack(), event.getEquipProgress(), event.getPoseStack(),
            event.getSubmitNodeCollector(), event.getPackedLight());
        if (result != InteractionResult.PASS) {
            event.setCanceled(true);
        }
    }

    private void setup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            loader.finishRegistration();
            loader.run();
        });
    }
}
