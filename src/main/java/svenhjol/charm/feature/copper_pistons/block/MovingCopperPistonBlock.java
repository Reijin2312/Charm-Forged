package svenhjol.charm.feature.copper_pistons.block;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.piston.MovingPistonBlock;

public class MovingCopperPistonBlock extends MovingPistonBlock {
    public MovingCopperPistonBlock(ResourceKey<Block> key) {
        super(Properties.ofFullCopy(Blocks.MOVING_PISTON).setId(key));
    }
}
