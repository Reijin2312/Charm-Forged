package svenhjol.charmony.feature.variant_pistons;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import svenhjol.charmony.CharmonyTags;
import svenhjol.charmony.base.Mods;
import svenhjol.charmony.common.CommonFeature;
import svenhjol.charmony.iface.ILog;

public class VariantPistons extends CommonFeature {
   @Override
   public boolean canBeDisabled() {
      return false;
   }

   public static boolean alsoCheckTags(BlockState state, Block block) {
      BlockState defaultState = block.defaultBlockState();
      boolean found = false;
      if (defaultState.is(Blocks.MOVING_PISTON)) {
         debug("found in moving_pistons tag: " + block);
         found = state.is(CharmonyTags.MOVING_PISTONS);
      }

      if (defaultState.is(Blocks.PISTON)) {
         debug("found in pistons tag: " + block);
         found = state.is(CharmonyTags.PISTONS);
      }

      if (defaultState.is(Blocks.STICKY_PISTON)) {
         debug("found in sticky_pistons tag: " + block);
         found = state.is(CharmonyTags.STICKY_PISTONS);
      }

      if (defaultState.is(Blocks.PISTON_HEAD)) {
         debug("found in piston_heads tag: " + block);
         found = state.is(CharmonyTags.PISTON_HEADS);
      }

      return found ? true : state.is(block);
   }

   public static void debug(String message) {
      ILog log = Mods.common("charmony").log();
      log.debug(VariantPistons.class, message);
   }
}
