package svenhjol.charm.mixin.feature.deepslate_dungeons;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.MonsterRoomFeature;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import svenhjol.charm.charmony.Resolve;
import svenhjol.charm.feature.deepslate_dungeons.DeepslateDungeons;

import java.util.function.Predicate;

@Mixin(MonsterRoomFeature.class)
public abstract class MonsterRoomFeatureMixin {
    @WrapOperation(method = "place", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/level/levelgen/feature/MonsterRoomFeature;safeSetBlock(Lnet/minecraft/world/level/WorldGenLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Ljava/util/function/Predicate;)V"))
    private void charm$replaceDungeonBlock(MonsterRoomFeature feature, WorldGenLevel level, BlockPos pos,
            BlockState state, Predicate<BlockState> predicate, Operation<Void> original) {
        var replacement = Resolve.feature(DeepslateDungeons.class).handlers.changeBlockState(level, pos, state);
        original.call(feature, level, pos, replacement, predicate);
    }
}
