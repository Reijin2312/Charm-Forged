package svenhjol.charmony.client;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundEngine;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import svenhjol.charmony.iface.IClientMod;
import svenhjol.charmony.iface.IClientRegistry;
import svenhjol.charmony.iface.IEvents;
import svenhjol.charmony_api.event.ClientEntityJoinEvent;
import svenhjol.charmony_api.event.ClientEntityLeaveEvent;
import svenhjol.charmony_api.event.ClientStartEvent;
import svenhjol.charmony_api.event.ClientTickEvent;
import svenhjol.charmony_api.event.HeldItemRenderEvent;
import svenhjol.charmony_api.event.HudRenderEvent;
import svenhjol.charmony_api.event.KeyPressEvent;
import svenhjol.charmony_api.event.ScreenRenderEvent;
import svenhjol.charmony_api.event.ScreenSetupEvent;
import svenhjol.charmony_api.event.SoundPlayEvent;
import svenhjol.charmony_api.event.TooltipRenderEvent;
import svenhjol.charmony_api.event.KeyPressEvent.Handler;

public class ClientEvents implements IEvents {
   private final IClientRegistry registry;

   public ClientEvents(IClientMod mod) {
      this.registry = mod.registry();
      MinecraftForge.EVENT_BUS.addListener((TickEvent.ClientTickEvent event) -> {
         if (event.phase == TickEvent.Phase.END) {
            handleKeyPresses(Minecraft.getInstance());
         }
      });
   }

   public static void register(IEventBus gameBus) {
      gameBus.addListener((TickEvent.ClientTickEvent event) -> {
         if (event.phase == TickEvent.Phase.END) {
            handleClientTick(Minecraft.getInstance());
         }
      });
      gameBus.addListener((EntityJoinLevelEvent event) -> {
         if (event.getLevel() instanceof ClientLevel level) {
            ClientEntityJoinEvent.INSTANCE.invoke(event.getEntity(), level);
         }
      });
      gameBus.addListener((EntityLeaveLevelEvent event) -> {
         if (event.getLevel() instanceof ClientLevel level) {
            ClientEntityLeaveEvent.INSTANCE.invoke(event.getEntity(), level);
         }
      });
      gameBus.addListener((RenderGuiEvent.Post event) ->
         handleHudRender(event.getGuiGraphics(), event.getPartialTick()));
   }

   public static void handleRenderTooltip(GuiGraphics guiGraphics, ItemStack itemStack, List<ClientTooltipComponent> lines, int x, int y) {
      TooltipRenderEvent.INSTANCE.invoke(guiGraphics, lines, x, y, itemStack);
   }

   public static void handlePlaySound(SoundEngine soundEngine, SoundInstance soundInstance) {
      SoundPlayEvent.INSTANCE.invoke(soundEngine, soundInstance);
   }

   public static void handleClientStarted(Minecraft client) {
      ClientStartEvent.INSTANCE.invoke(client);
   }

   public static InteractionResult handleRenderHeldItem(
      float tickDelta,
      float pitch,
      InteractionHand hand,
      float swingProgress,
      ItemStack stack,
      float equipProgress,
      PoseStack poseStack,
      MultiBufferSource bufferSource,
      int light
   ) {
      for (svenhjol.charmony_api.event.HeldItemRenderEvent.Handler handler : HeldItemRenderEvent.INSTANCE.getHandlers()) {
         InteractionResult result = handler.run(tickDelta, pitch, hand, swingProgress, stack, equipProgress, poseStack, bufferSource, light);
         if (result != InteractionResult.PASS) {
            return result;
         }
      }

      return InteractionResult.PASS;
   }

   private static void handleHudRender(GuiGraphics guiGraphics, float tickDelta) {
      HudRenderEvent.INSTANCE.getHandlers().forEach(handler -> handler.run(guiGraphics, tickDelta));
   }

   public static void handleRenderScreen(AbstractContainerScreen<?> container, GuiGraphics guiGraphics, int mouseX, int mouseY) {
      ScreenRenderEvent.INSTANCE.getHandlers().forEach(handler -> handler.run(container, guiGraphics, mouseX, mouseY));
   }

   public static void handleSetupScreen(Screen screen) {
      ScreenSetupEvent.INSTANCE.getHandlers().forEach(handler -> handler.run(screen));
   }

   private static void handleClientTick(Minecraft client) {
      ClientTickEvent.INSTANCE.getHandlers().forEach(handler -> handler.run(client));
   }

   private void handleKeyPresses(Minecraft client) {
      List<Handler> handlers = KeyPressEvent.INSTANCE.getHandlers();
      if (this.registry instanceof ClientRegistry clientRegistry) {
         for (String id : clientRegistry.getKeyMappings().keySet()) {
            KeyMapping mapping = clientRegistry.getKeyMappings().get(id);

            while (mapping.consumeClick()) {
               handlers.forEach(handler -> handler.run(id));
            }
         }
      }
   }
}
