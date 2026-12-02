package svenhjol.charmony_api.event;

import java.util.Optional;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;

public class BlockItemRenderEvent extends CharmEvent<BlockItemRenderEvent.Handler> {
   public static final BlockItemRenderEvent INSTANCE = new BlockItemRenderEvent();

   private BlockItemRenderEvent() {
   }

   public Optional<BlockEntity> invoke(ItemStack itemStack, Block block) {
      for (BlockItemRenderEvent.Handler handler : this.getHandlers()) {
         Optional<BlockEntity> result = handler.run(itemStack, block);
         if (result.isPresent()) {
            return result;
         }
      }

      return Optional.empty();
   }

   @FunctionalInterface
   public interface Handler {
      Optional<BlockEntity> run(ItemStack var1, Block var2);
   }
}
