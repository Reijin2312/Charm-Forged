package svenhjol.charm.charmony.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.sound.PlaySoundSourceEvent;
import net.neoforged.neoforge.client.event.sound.PlayStreamingSourceEvent;
import net.neoforged.neoforge.client.event.sound.SoundEvent.SoundSourceEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import svenhjol.charm.charmony.Charmony;
import svenhjol.charm.charmony.Log;
import svenhjol.charm.charmony.event.*;

import java.util.List;

public final class ClientEvents {
    private static final Log LOGGER = new Log(Charmony.ID, "ClientEvents");
    private static boolean initialized = false;

    private final ClientRegistry registry;

    public ClientEvents(ClientLoader loader) {
        this.registry = loader.registry();

        // Spin up a dedicated listener for key presses.
        NeoForge.EVENT_BUS.addListener(this::keyTick);

        // Ensures global events are set up.
        runOnce();
    }

    public static void runOnce() {
        if (initialized) return;

        var bus = NeoForge.EVENT_BUS;
        bus.addListener(ClientEvents::joinLevel);
        bus.addListener(ClientEvents::leaveLevel);
        bus.addListener(ClientEvents::onTick);
        bus.addListener(ClientEvents::onHudRender);
        bus.addListener((PlaySoundSourceEvent event) -> onSoundPlayed(event));
        bus.addListener((PlayStreamingSourceEvent event) -> onSoundPlayed(event));
        LOGGER.debug("Called runOnce");
        initialized = true;
    }

    private static boolean started;

    private static void joinLevel(EntityJoinLevelEvent event) {
        if (event.getLevel() instanceof ClientLevel level) {
            ClientEntityJoinEvent.INSTANCE.invoke(event.getEntity(), level);
        }
    }

    private static void leaveLevel(EntityLeaveLevelEvent event) {
        if (event.getLevel() instanceof ClientLevel level) {
            ClientEntityLeaveEvent.INSTANCE.invoke(event.getEntity(), level);
        }
    }

    private static void onTick(net.neoforged.neoforge.client.event.ClientTickEvent.Post event) {
        var client = Minecraft.getInstance();
        if (!started) {
            started = true;
            ClientStartEvent.INSTANCE.invoke(client);
        }
        ClientTickEvent.INSTANCE.getHandlers().forEach(handler -> handler.run(client));
    }

    private void keyTick(net.neoforged.neoforge.client.event.ClientTickEvent.Post event) {
        handleKeyPresses(Minecraft.getInstance());
    }

    private static void onHudRender(RenderGuiEvent.Post event) {
        handleHudRender(event.getGuiGraphics(), event.getPartialTick());
    }

    private static void handleHudRender(GuiGraphicsExtractor guiGraphics, DeltaTracker tickDelta) {
        HudRenderEvent.INSTANCE.getHandlers().forEach(
            handler -> handler.run(guiGraphics, tickDelta));
    }

    private static void onSoundPlayed(SoundSourceEvent event) {
        Minecraft.getInstance().execute(() -> SoundPlayEvent.INSTANCE.invoke(event.getEngine(), event.getSound()));
    }

    public static InteractionResult handleRenderHeldItem(float tickDelta, float pitch, InteractionHand hand, float swingProgress, ItemStack stack, float equipProgress, PoseStack poseStack, SubmitNodeCollector bufferSource, int light) {
        for (var handler : HeldItemRenderEvent.INSTANCE.getHandlers()) {
            var result = handler.run(tickDelta, pitch, hand, swingProgress, stack, equipProgress, poseStack, bufferSource, light);
            if (result != InteractionResult.PASS) {
                return result;
            }
        }
        return InteractionResult.PASS;
    }

    public static void handleRenderScreen(AbstractContainerScreen<?> container, GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
        ScreenRenderEvent.INSTANCE.getHandlers().forEach(
            handler -> handler.run(container, guiGraphics, mouseX, mouseY));
    }

    public static void handleSetupScreen(Screen screen) {
        ScreenSetupEvent.INSTANCE.getHandlers().forEach(
            handler -> handler.run(screen));
    }

    public static void handleRenderTooltip(GuiGraphicsExtractor guiGraphics, ItemStack itemStack, List<ClientTooltipComponent> lines, int x, int y) {
        TooltipRenderEvent.INSTANCE.invoke(guiGraphics, lines, x, y, itemStack);
    }

    private void handleKeyPresses(Minecraft client) {
        var handlers = KeyPressEvent.INSTANCE.getHandlers();
        var keyMappings = registry.keyMappings();

        for (var id : keyMappings.keySet()) {
            var mapping = keyMappings.get(id);
            while (mapping.consumeClick()) {
                handlers.forEach(handler -> handler.run(id));
            }
        }
    }
}
