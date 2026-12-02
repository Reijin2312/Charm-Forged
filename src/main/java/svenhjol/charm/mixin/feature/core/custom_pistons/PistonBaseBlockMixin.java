package svenhjol.charm.mixin.feature.core.custom_pistons;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import svenhjol.charm.charmony.Resolve;
import svenhjol.charm.feature.core.custom_pistons.CustomPistons;

@Mixin(PistonBaseBlock.class)
public class PistonBaseBlockMixin {

    @WrapOperation(
            method = {"checkIfExtend", "triggerEvent", "moveBlocks"},
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/state/BlockState;is(Ljava/lang/Object;)Z"
            )
    )
    private boolean redirectBlockStateChecks(BlockState instance, Object block, Operation<Boolean> original) {
        if (block instanceof Block target && Resolve.feature(CustomPistons.class).handlers.alsoCheckTags(instance, target)) {
            return true;
        }
        return original.call(instance, block);
    }

    @WrapOperation(
            method = {"isPushable"},
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/state/BlockState;is(Ljava/lang/Object;)Z"
            )
    )
    private static boolean redirectStaticBlockStateChecks(BlockState instance, Object block, Operation<Boolean> original) {
        if (block instanceof Block target && Resolve.feature(CustomPistons.class).handlers.alsoCheckTags(instance, target)) {
            return true;
        }
        return original.call(instance, block);
    }
}
