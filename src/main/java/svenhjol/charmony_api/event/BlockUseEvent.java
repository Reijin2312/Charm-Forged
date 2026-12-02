package svenhjol.charmony_api.event;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;

public class BlockUseEvent extends CharmEvent<BlockUseEvent.Handler> {
   public static final BlockUseEvent INSTANCE = new BlockUseEvent();

   private BlockUseEvent() {
   }

   public InteractionResult invoke(Player player, Level level, InteractionHand hand, BlockHitResult hitResult) {
      for (BlockUseEvent.Handler handler : this.getHandlers()) {
         InteractionResult result = handler.run(player, level, hand, hitResult);
         if (result != InteractionResult.PASS) {
            return result;
         }
      }

      return InteractionResult.PASS;
   }

   @FunctionalInterface
   public interface Handler {
      InteractionResult run(Player var1, Level var2, InteractionHand var3, BlockHitResult var4);
   }
}
