package svenhjol.charm.charmony.common.item;

import net.minecraft.world.item.StandingAndWallBlockItem;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.SignBlock;
import net.minecraft.world.level.block.WallSignBlock;

public class CharmSignItem extends StandingAndWallBlockItem {
    public CharmSignItem(SignBlock standing, WallSignBlock wall, Properties properties) {
        super(standing, wall, Direction.DOWN, properties.stacksTo(16).useBlockDescriptionPrefix());
    }
}
