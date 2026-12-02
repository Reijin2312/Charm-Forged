package svenhjol.charm.feature.path_converting.common;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import svenhjol.charm.charmony.feature.FeatureHolder;
import svenhjol.charm.feature.path_converting.PathConverting;

public final class Handlers extends FeatureHolder<PathConverting> {
    public Handlers(PathConverting feature) {
        super(feature);
    }

    public InteractionResult useBlock(Player player, Level level, InteractionHand hand, BlockHitResult hitResult) {
        var pos = hitResult.getBlockPos();
        var stack = player.getItemInHand(hand);
        var state = level.getBlockState(pos);
        var success = false;

        if (feature().pathToDirt() && stack.is(net.minecraft.tags.ItemTags.HOES) && state.is(Blocks.DIRT_PATH)) {
            player.swingAndResetAttackStrength(hand, net.minecraft.world.item.component.SwingAnimation.DEFAULT, false);

            if (!level.isClientSide()) {
                level.setBlock(pos, Blocks.DIRT.defaultBlockState(), 11);
                level.playSound(null, pos, feature().registers.pathToDirtSound.get(), SoundSource.BLOCKS, 1.0f, 1.0f);
            }
            success = true;


        } else if (feature().dirtToPath() && stack.is(net.minecraft.tags.ItemTags.SHOVELS) && state.is(Blocks.DIRT)) {
            player.swingAndResetAttackStrength(hand, net.minecraft.world.item.component.SwingAnimation.DEFAULT, false);

            if (!level.isClientSide()) {
                level.setBlock(pos, Blocks.DIRT_PATH.defaultBlockState(), 11);
                level.playSound(null, pos, feature().registers.dirtToPathSound.get(), SoundSource.BLOCKS, 1.0f, 1.0f);
            }
            success = true;
        }

        if (success) {
            if (!player.getAbilities().instabuild) {
                stack.hurtAndBreak(1, player, (hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND));
            }
            return (level.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.CONSUME);
        }

        return InteractionResult.PASS;
    }
}
