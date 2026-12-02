package svenhjol.charmony.mixin.variant_pistons;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.piston.PistonHeadBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import svenhjol.charmony.feature.variant_pistons.VariantPistons;

@Mixin(PistonHeadBlock.class)
public class PistonHeadBlockMixin {
   @Redirect(
      method = {"isFittingBase", "canSurvive"},
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/world/level/block/Block;)Z")
   )
   private boolean redirectBlockStateChecks(BlockState state, Block block) {
      return VariantPistons.alsoCheckTags(state, block);
   }
}
