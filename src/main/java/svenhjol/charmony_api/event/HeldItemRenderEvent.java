package svenhjol.charmony_api.event;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;

public class HeldItemRenderEvent extends CharmEvent<HeldItemRenderEvent.Handler> {
   public static final HeldItemRenderEvent INSTANCE = new HeldItemRenderEvent();

   private HeldItemRenderEvent() {
   }

   @FunctionalInterface
   public interface Handler {
      InteractionResult run(
         float var1, float var2, InteractionHand var3, float var4, ItemStack var5, float var6, PoseStack var7, MultiBufferSource var8, int var9
      );
   }
}
