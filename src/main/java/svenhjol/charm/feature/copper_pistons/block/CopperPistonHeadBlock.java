package svenhjol.charm.feature.copper_pistons.block;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.piston.PistonHeadBlock;

public class CopperPistonHeadBlock extends PistonHeadBlock {
    public CopperPistonHeadBlock(ResourceKey<Block> key) {
        super(Properties.ofFullCopy(Blocks.PISTON_HEAD).setId(key));
    }
}
