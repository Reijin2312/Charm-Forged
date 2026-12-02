package svenhjol.charm.mixin.feature.totem_of_preserving;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ServerExplosion;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import svenhjol.charm.charmony.Resolve;
import svenhjol.charm.feature.totem_of_preserving.TotemOfPreserving;

@Mixin(ServerExplosion.class)
public class ExplosionMixin {
    @Shadow
    @Final
    private ServerLevel level;

    @Inject(
            method = "interactWithBlocks",
            at = @At("HEAD")
    )
    private void charm$protectInventoryTotems(List<BlockPos> blocks, CallbackInfo ci) {
        var dimension = this.level.dimension().identifier();
        var feature = Resolve.feature(TotemOfPreserving.class);
        if (feature.handlers.protectedPositions.containsKey(dimension)) {
            for (BlockPos pos : feature.handlers.protectedPositions.get(dimension)) {
                if (this.level.getBlockState(pos).getBlock() instanceof net.minecraft.world.level.block.TntBlock) {
                    continue;
                }
                blocks.remove(pos);
            }
        }
    }
}
