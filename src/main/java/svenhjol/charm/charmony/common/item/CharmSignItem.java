package svenhjol.charm.charmony.common.item;

import net.minecraft.world.item.SignItem;
import net.minecraft.world.level.block.SignBlock;
import net.minecraft.world.level.block.WallSignBlock;

public class CharmSignItem extends SignItem {
    public CharmSignItem(SignBlock standing, WallSignBlock wall, Properties properties) {
        super(standing, wall, properties.stacksTo(16).useBlockDescriptionPrefix());
    }
}
