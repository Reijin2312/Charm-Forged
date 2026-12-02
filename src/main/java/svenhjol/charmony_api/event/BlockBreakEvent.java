package svenhjol.charmony_api.event;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class BlockBreakEvent extends CharmEvent<BlockBreakEvent.Handler> {
   public static final BlockBreakEvent INSTANCE = new BlockBreakEvent();

   public boolean invoke(Level level, BlockPos pos, BlockState state, @Nullable Player player) {
      for (BlockBreakEvent.Handler handler : INSTANCE.getHandlers()) {
         boolean result = handler.run(level, pos, state, player);
         if (!result) {
            return false;
         }
      }

      return true;
   }

   @FunctionalInterface
   public interface Handler {
      boolean run(Level var1, BlockPos var2, BlockState var3, @Nullable Player var4);
   }
}
