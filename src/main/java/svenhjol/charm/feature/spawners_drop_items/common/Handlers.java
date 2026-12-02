package svenhjol.charm.feature.spawners_drop_items.common;

import net.minecraft.core.BlockPos;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import svenhjol.charm.charmony.feature.FeatureHolder;
import svenhjol.charm.feature.spawners_drop_items.SpawnersDropItems;

import javax.annotation.Nullable;

public final class Handlers extends FeatureHolder<SpawnersDropItems> {
    public Handlers(SpawnersDropItems feature) {
        super(feature);
    }

    @SuppressWarnings("SameReturnValue")
    public boolean blockBreak(Level level, BlockPos pos, BlockState state, @Nullable Player player) {
        if (level.isClientSide()) return true;
        if (feature().onlyPeaceful() && level.getDifficulty() != Difficulty.PEACEFUL) return true;

        if (state.getBlock() == Blocks.SPAWNER && level.getBlockEntity(pos) instanceof SpawnerBlockEntity spawner) {
            var baseSpawner = spawner.getSpawner();
            var entity = baseSpawner.getOrCreateDisplayEntity(level, pos);
            if (entity == null) return true;

            var type = entity.getType();
            for (var dropType : feature().registers.dropTypes.rowKeySet()) {
                if (!type.builtInRegistryHolder().is(dropType)) continue;

                feature().registers.dropTypes.row(dropType).forEach((item, amount) -> {
                    for (int remaining = amount; remaining > 0;) {
                        var stack = new ItemStack(item);
                        stack.setCount(Math.min(remaining, stack.getMaxStackSize()));
                        var offset = Vec3.atCenterOf(pos).offsetRandom(level.getRandom(), 0.7f);
                        level.addFreshEntity(new ItemEntity(level, offset.x(), offset.y(), offset.z(), stack));
                        remaining -= stack.getCount();
                    }
                });
            }
        }

        return true;
    }

}
